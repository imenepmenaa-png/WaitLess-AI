package com.mines.waitless;

import com.jayway.jsonpath.JsonPath;
import com.mines.waitless.entity.*;
import com.mines.waitless.kafka.NotificationConsumer;
import com.mines.waitless.kafka.NotificationProducer;
import com.mines.waitless.repository.*;
import com.mines.waitless.security.JwtService;
import jakarta.persistence.EntityManager;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"app.admin.email=", "app.admin.password="})
@Transactional
class QueueIntegrationTest {

    @Autowired WebApplicationContext context;
    @Autowired NotificationConsumer consumer;
    @MockitoBean NotificationProducer producer;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired OrganisationRepository organisations;
    @Autowired ServiceRepository services;
    @Autowired GuichetRepository guichets;
    @Autowired JwtService jwtService;
    @Autowired EntityManager em;

    private MockMvc mvc;
    private Citoyen client;
    private Citoyen other;
    private AgentGuichet agent1;
    private AgentGuichet agent2;
    private Guichet counter1;
    private Guichet counter2;
    private Organisation organisation;
    private String serviceId;

    @BeforeEach
    void setUp() {
        SynchronousNotifications.brancher(producer, consumer);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        client = user(new Citoyen());
        other = user(new Citoyen());
        agent1 = user(new AgentGuichet());
        agent2 = user(new AgentGuichet());
        organisation = new Organisation();
        organisation.setNom("Org test");
        organisations.save(organisation);

        com.mines.waitless.entity.Service service = new com.mines.waitless.entity.Service();
        serviceId = UUID.randomUUID().toString();
        service.setIdService(serviceId);
        service.setNomService("Etat civil");
        service.setDureeMoyenneMinutes(5);
        service.setOrganisation(organisation);
        services.save(service);

        // Seul le guichet 1 traite le service : le guichet 2 ne reçoit que des transferts
        counter1 = counter("G1", agent1);
        counter1.getServices().add(service);
        counter2 = counter("G2", agent2);
    }

    private <T extends Utilisateur> T user(T user) {
        user.setNomComplet("Test");
        user.setEmail(UUID.randomUUID() + "@example.test");
        user.setMotDePasse("x");
        return utilisateurs.save(user);
    }

    private Guichet counter(String numero, AgentGuichet agent) {
        Guichet guichet = new Guichet();
        guichet.setNumero(numero);
        guichet.setStatut(GuichetStatus.OPEN);
        guichet.setAgent(agent);
        guichet.setOrganisation(organisation);
        return guichets.save(guichet);
    }

    private ResultActions call(HttpMethod method, String path, Utilisateur user, String body) throws Exception {
        em.flush();
        em.clear();
        var builder = request(method, path).header("Authorization", "Bearer " + jwtService.generateToken(user));
        if (body != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(body.replace('\'', '"'));
        }
        return mvc.perform(builder);
    }

    private String takeTicket(Citoyen citoyen) throws Exception {
        String response = call(POST, "/api/tickets", citoyen, "{'idService':'%s'}".formatted(serviceId))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.numero");
    }

    private ResultActions action(AgentGuichet agent, String numero, String action) throws Exception {
        return call(PUT, "/api/agent/tickets/" + numero + "/" + action, agent, null);
    }

    private ResultActions transfer(AgentGuichet agent, String numero, Guichet destination) throws Exception {
        return call(PUT, "/api/agent/tickets/" + numero + "/transfer", agent,
                "{'guichetId':%d,'motif':'Signature'}".formatted(destination.getIdGuichet()));
    }

    private List<EtapeParcours> steps(String numero) {
        em.flush();
        em.clear();
        return em.createQuery("select e from EtapeParcours e where e.ticket.numero = ?1 order by e.ordre",
                EtapeParcours.class).setParameter(1, numero).getResultList();
    }

    @Test
    void smartVisitFallsBackToTheSimpleEstimate() throws Exception {
        String numero = takeTicket(client);
        call(GET, "/api/queue/" + numero, client, null)
                .andExpect(jsonPath("$.sourceEstimation").value("SIMPLE"));
        // Une personne en attente, 5 minutes, un seul guichet ; ni IA ni horaires
        call(GET, "/api/smart-visit/" + serviceId, other, null)
                .andExpect(jsonPath("$.affluence").value("FAIBLE"))
                .andExpect(jsonPath("$.tempsAttenteEstime").value(5))
                .andExpect(jsonPath("$.source").value("SIMPLE"))
                .andExpect(jsonPath("$.conseil").value("Venez maintenant"));

        guichets.findById(counter1.getIdGuichet()).orElseThrow().setStatut(GuichetStatus.CLOSED);
        call(GET, "/api/smart-visit/" + serviceId, other, null)
                .andExpect(jsonPath("$.tempsAttenteEstime").doesNotExist())
                .andExpect(jsonPath("$.conseil").value(
                        "Aucun guichet ouvert. Pas assez de données pour conseiller un meilleur moment"));
        call(GET, "/api/smart-visit/inconnu", client, null).andExpect(status().isNotFound());
    }

    @Test
    void transferKeepsTheTicketAndGivesPriority() throws Exception {
        String first = takeTicket(client);
        call(POST, "/api/agent/next", agent1, null).andExpect(jsonPath("$.numero").value(first));
        action(agent1, first, "start").andExpect(jsonPath("$.statut").value("IN_PROGRESS"));

        // Un client attend déjà au guichet 2 quand le premier y est transféré
        counter2 = guichets.findById(counter2.getIdGuichet()).orElseThrow();
        counter2.getServices().add(services.findById(serviceId).orElseThrow());
        String second = takeTicket(other);

        transfer(agent1, first, counter2).andExpect(status().isOk())
                .andExpect(jsonPath("$.guichet").value("G2"))
                .andExpect(jsonPath("$.statut").value("WAITING"));
        transfer(agent1, first, counter2).andExpect(status().isForbidden());

        call(GET, "/api/queue/" + first, client, null)
                .andExpect(jsonPath("$.guichet").value("G2"))
                .andExpect(jsonPath("$.personnesDevant").value(0));
        call(GET, "/api/queue/" + first + "/parcours", client, null)
                .andExpect(jsonPath("$[0].statut").value("COMPLETED"))
                .andExpect(jsonPath("$[1].guichet").value("G2"))
                .andExpect(jsonPath("$[1].statut").value("WAITING"));
        call(GET, "/api/queue/" + first + "/parcours", other, null).andExpect(status().isForbidden());
        call(GET, "/api/agent/queue", agent2, null)
                .andExpect(jsonPath("$.enAttente[0].numero").value(first))
                .andExpect(jsonPath("$.enAttente[0].transfere").value(true))
                .andExpect(jsonPath("$.enAttente[1].numero").value(second));
        call(GET, "/api/agent/transfers", agent2, null)
                .andExpect(jsonPath("$.entrants[0].numero").value(first))
                .andExpect(jsonPath("$.entrants[0].motif").value("Signature"))
                .andExpect(jsonPath("$.sortants.length()").value(0));
        call(GET, "/api/agent/transfers", agent1, null)
                .andExpect(jsonPath("$.sortants[0].guichetDestination").value("G2"));

        call(POST, "/api/agent/next", agent2, null).andExpect(jsonPath("$.numero").value(first));
        action(agent2, first, "complete").andExpect(jsonPath("$.statut").value("COMPLETED"));

        List<EtapeParcours> steps = steps(first);
        assertThat(steps).extracting(EtapeParcours::getOrdre).containsExactly(1, 2);
        assertThat(steps).extracting(EtapeParcours::getStatut)
                .containsExactly(EtapeStatus.COMPLETED, EtapeStatus.COMPLETED);
        assertThat(steps.get(1).getGuichet().getNumero()).isEqualTo("G2");
        assertThat(steps.get(1).isPrioritaire()).isTrue();
        assertThat(steps.get(0).getHeureDebut()).isNotNull();
    }

    @Test
    void invalidTransfersAreRefused() throws Exception {
        String numero = takeTicket(client);
        call(POST, "/api/agent/next", agent1, null).andExpect(status().isOk());

        transfer(agent1, numero, counter1).andExpect(status().isBadRequest());
        transfer(agent2, numero, counter1).andExpect(status().isForbidden());
        call(PUT, "/api/agent/tickets/" + numero + "/transfer", agent1,
                "{'guichetId':%d}".formatted(counter2.getIdGuichet()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.motif").exists());

        call(GET, "/api/agent/guichets", agent1, null).andExpect(jsonPath("$[0].numero").value("G2"));
        guichets.findById(counter2.getIdGuichet()).orElseThrow().setStatut(GuichetStatus.CLOSED);
        transfer(agent1, numero, counter2).andExpect(status().isConflict());
        call(GET, "/api/agent/guichets", agent1, null).andExpect(jsonPath("$[0].statut").value("CLOSED"));

        assertThat(steps(numero)).hasSize(1);
    }

    @Test
    void agentActionsFollowTheTicketStatus() throws Exception {
        String first = takeTicket(client);
        String second = takeTicket(other);
        call(GET, "/api/queue/" + second, other, null).andExpect(jsonPath("$.position").value(2));
        call(POST, "/api/agent/next", agent2, null).andExpect(status().isNotFound());

        call(POST, "/api/agent/next", agent1, null).andExpect(jsonPath("$.numero").value(first));
        call(POST, "/api/agent/next", agent1, null).andExpect(status().isConflict());
        call(PUT, "/api/tickets/" + first + "/cancel", client, null).andExpect(status().isBadRequest());
        action(agent1, first, "missed").andExpect(jsonPath("$.statut").value("MISSED"));
        action(agent1, first, "start").andExpect(status().isBadRequest());

        call(PUT, "/api/tickets/" + second + "/cancel", other, null)
                .andExpect(jsonPath("$.statut").value("CANCELLED"));
        call(POST, "/api/agent/next", agent1, null).andExpect(status().isNotFound());
        assertThat(steps(first).get(0).getStatut()).isEqualTo(EtapeStatus.MISSED);
        assertThat(steps(second).get(0).getStatut()).isEqualTo(EtapeStatus.CANCELLED);
    }

    @Test
    void agentSeesItsCounterAndTheDestinationQueues() throws Exception {
        String numero = takeTicket(client);
        takeTicket(other);

        call(GET, "/api/agent/guichet", agent1, null)
                .andExpect(jsonPath("$.numero").value("G1"))
                .andExpect(jsonPath("$.statut").value("OPEN"))
                .andExpect(jsonPath("$.services[0]").value("Etat civil"))
                .andExpect(jsonPath("$.enAttente").value(2));
        call(GET, "/api/agent/guichets", agent1, null)
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].enAttente").value(0));

        call(POST, "/api/agent/next", agent1, null).andExpect(jsonPath("$.numero").value(numero));
        transfer(agent1, numero, counter2).andExpect(status().isOk());
        call(GET, "/api/agent/guichets", agent1, null).andExpect(jsonPath("$[0].enAttente").value(1));
        call(GET, "/api/agent/guichet", client, null).andExpect(status().isForbidden());
    }

    @Test
    void clientReadsOnlyItsNotifications() throws Exception {
        String numero = takeTicket(client);
        call(POST, "/api/agent/next", agent1, null).andExpect(status().isOk());
        transfer(agent1, numero, counter2).andExpect(status().isOk());
        call(PUT, "/api/tickets/" + numero + "/cancel", client, null).andExpect(status().isOk());

        String list = call(GET, "/api/notifications", client, null).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<String> types = JsonPath.read(list, "$[*].type");
        assertThat(types).containsExactly(
                "TICKET_CANCELLED", "TICKET_TRANSFERRED", "TICKET_CALLED", "TICKET_CREATED");
        Integer id = JsonPath.read(list, "$[0].id");

        call(PUT, "/api/notifications/" + id + "/read", other, null).andExpect(status().isNotFound());
        call(PUT, "/api/notifications/" + id + "/read", client, null).andExpect(jsonPath("$.lue").value(true));
        call(GET, "/api/notifications", other, null).andExpect(jsonPath("$.length()").value(0));
        call(GET, "/api/notifications", agent1, null).andExpect(status().isForbidden());
    }
}
