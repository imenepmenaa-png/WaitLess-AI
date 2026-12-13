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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"app.admin.email=", "app.admin.password="})
@Transactional
class StatisticsIntegrationTest {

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
    private Administrateur admin;
    private Citoyen client;
    private AgentGuichet agent;
    private String serviceId;

    @BeforeEach
    void setUp() {
        SynchronousNotifications.brancher(producer, consumer);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        admin = user(new Administrateur());
        client = user(new Citoyen());
        agent = user(new AgentGuichet());
        Organisation organisation = new Organisation();
        organisation.setNom("Org test");
        organisations.save(organisation);

        com.mines.waitless.entity.Service service = new com.mines.waitless.entity.Service();
        serviceId = UUID.randomUUID().toString();
        service.setIdService(serviceId);
        service.setNomService("Etat civil");
        service.setOrganisation(organisation);
        services.save(service);

        Guichet guichet = new Guichet();
        guichet.setNumero("S1");
        guichet.setStatut(GuichetStatus.OPEN);
        guichet.setAgent(agent);
        guichet.setOrganisation(organisation);
        guichet.getServices().add(service);
        guichets.save(guichet);
    }

    private <T extends Utilisateur> T user(T user) {
        user.setNomComplet("Test");
        user.setEmail(UUID.randomUUID() + "@example.test");
        user.setMotDePasse("x");
        return utilisateurs.save(user);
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

    private String body(ResultActions result) throws Exception {
        return result.andExpect(status().is2xxSuccessful()).andReturn().getResponse().getContentAsString();
    }

    private String takeTicket() throws Exception {
        return JsonPath.read(body(call(POST, "/api/tickets", client, "{'idService':'%s'}".formatted(serviceId))),
                "$.numero");
    }

    private String statistics() throws Exception {
        return body(call(GET, "/api/admin/statistics", admin, null));
    }

    private static long number(String json, String path) {
        return JsonPath.<Number>read(json, path).longValue();
    }

    // Numéros des tickets ayant reçu « votre tour approche »
    private List<String> warned() throws Exception {
        return JsonPath.read(body(call(GET, "/api/notifications", client, null)),
                "$[?(@.type == 'TURN_APPROACHING')].numeroTicket");
    }

    @Test
    void statisticsAreComputedFromTheDatabase() throws Exception {
        // La base de développement peut déjà contenir des données : on compare avant et après
        String before = statistics();
        String first = takeTicket();
        takeTicket();
        call(POST, "/api/agent/next", agent, null).andExpect(status().isOk());

        // Heures fixées pour obtenir une attente de 10 min et un traitement de 4 min
        LocalDateTime now = LocalDateTime.now().withNano(0);
        EtapeParcours step = em.createQuery("select e from EtapeParcours e where e.ticket.numero = ?1",
                EtapeParcours.class).setParameter(1, first).getSingleResult();
        step.setHeureEntree(now);
        step.setHeureAppel(now.plusMinutes(10));
        step.setHeureDebut(now.plusMinutes(10));
        call(PUT, "/api/agent/tickets/" + first + "/complete", agent, null).andExpect(status().isOk());
        em.createQuery("update EtapeParcours e set e.heureFin = ?1 where e.ticket.numero = ?2")
                .setParameter(1, now.plusMinutes(14)).setParameter(2, first).executeUpdate();

        String after = statistics();
        assertThat(number(after, "$.ticketsDuJour") - number(before, "$.ticketsDuJour")).isEqualTo(2);
        assertThat(number(after, "$.enAttente") - number(before, "$.enAttente")).isEqualTo(1);
        assertThat(number(after, "$.termines") - number(before, "$.termines")).isEqualTo(1);
        assertThat(number(after, "$.transferts")).isEqualTo(number(before, "$.transferts"));
        assertThat(number(after, "$.clients")).isEqualTo(number(before, "$.clients"));
        assertThat(number(after, "$.guichetsActifs")).isPositive();

        String mine = "$.services[?(@.idService == '" + serviceId + "')].";
        assertThat(JsonPath.<List<Integer>>read(after, mine + "ticketsDuJour")).containsExactly(2);
        assertThat(JsonPath.<List<Integer>>read(after, mine + "termines")).containsExactly(1);
        assertThat(JsonPath.<List<Double>>read(after, mine + "tempsMoyenAttente")).containsExactly(10.0);
        assertThat(JsonPath.<List<Double>>read(after, mine + "tempsMoyenTraitement")).containsExactly(4.0);

        List<Integer> hourly = JsonPath.read(after, "$.affluenceParHeure[*].tickets");
        assertThat(hourly.stream().mapToLong(Integer::longValue).sum())
                .isEqualTo(number(after, "$.ticketsDuJour"));
    }

    @Test
    void onlyAdminReadsStatistics() throws Exception {
        call(GET, "/api/admin/statistics", client, null).andExpect(status().isForbidden());
        call(GET, "/api/admin/statistics", agent, null).andExpect(status().isForbidden());
    }

    @Test
    void turnApproachingIsSentOnceWhenThreePeopleRemain() throws Exception {
        List<String> numbers = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            numbers.add(takeTicket());
        }
        assertThat(warned()).isEmpty();

        // Le 1er est appelé : les 4 suivants ont au plus 3 personnes devant eux, pas le 6e
        call(POST, "/api/agent/next", agent, null).andExpect(status().isOk());
        assertThat(warned()).containsExactlyInAnyOrderElementsOf(numbers.subList(1, 5));

        // Une annulation fait avancer la file : le 6e est prévenu, les autres pas une seconde fois
        call(PUT, "/api/tickets/" + numbers.get(1) + "/cancel", client, null).andExpect(status().isOk());
        assertThat(warned()).containsExactlyInAnyOrderElementsOf(numbers.subList(1, 6));
    }
}
