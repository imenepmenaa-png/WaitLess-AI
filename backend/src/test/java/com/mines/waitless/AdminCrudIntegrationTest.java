package com.mines.waitless;

import com.jayway.jsonpath.JsonPath;
import com.mines.waitless.entity.*;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.springframework.http.HttpMethod.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"app.admin.email=", "app.admin.password="})
@Transactional
class AdminCrudIntegrationTest {

    @Autowired WebApplicationContext context;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired OrganisationRepository organisations;
    @Autowired JwtService jwtService;
    @Autowired EntityManager em;

    private MockMvc mvc;
    private Administrateur admin;
    private Citoyen client;
    private Integer organisationId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        admin = user(new Administrateur());
        client = user(new Citoyen());
        Organisation organisation = new Organisation();
        organisation.setNom("Org test");
        organisationId = organisations.save(organisation).getIdOrganisation();
    }

    private <T extends Utilisateur> T user(T user) {
        user.setNomComplet("Test");
        user.setEmail(UUID.randomUUID() + "@example.test");
        user.setMotDePasse("x");
        return utilisateurs.save(user);
    }

    // Chaque appel repart d'un contexte de persistance vide, comme une vraie requête
    private ResultActions call(HttpMethod method, String path, Utilisateur user, String body) throws Exception {
        em.flush();
        em.clear();
        var builder = request(method, path).header("Authorization", "Bearer " + jwtService.generateToken(user));
        if (body != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(body.replace('\'', '"'));
        }
        return mvc.perform(builder);
    }

    private ResultActions admin(HttpMethod method, String path, String body) throws Exception {
        return call(method, path, admin, body);
    }

    private static <T> T read(ResultActions result, String path) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), path);
    }

    private String createService(String id) throws Exception {
        admin(POST, "/api/admin/services",
                "{'idService':'%s','nomService':'Etat civil','organisationId':%d}".formatted(id, organisationId))
                .andExpect(status().isCreated());
        return id;
    }

    private Integer createCounter(String numero) throws Exception {
        ResultActions result = admin(POST, "/api/admin/guichets",
                "{'numero':'%s','organisationId':%d,'statut':'OUVERT'}".formatted(numero, organisationId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("OPEN"));
        return read(result, "$.idGuichet");
    }

    private static String newId() {
        return "T-" + UUID.randomUUID().toString().substring(0, 12);
    }

    @Test
    void onlyAdminReachesAdminApis() throws Exception {
        for (String path : new String[] {"services", "procedures", "guichets", "schedules", "agents"}) {
            admin(GET, "/api/admin/" + path, null).andExpect(status().isOk());
            call(GET, "/api/admin/" + path, client, null).andExpect(status().isForbidden());
            call(GET, "/api/admin/" + path, user(new AgentGuichet()), null).andExpect(status().isForbidden());
        }
    }

    @Test
    void serviceCrudAndDeactivation() throws Exception {
        String id = createService(newId());
        admin(POST, "/api/admin/services", "{'idService':'%s','nomService':'Autre'}".formatted(id))
                .andExpect(status().isConflict());
        admin(PUT, "/api/admin/services/" + id, "{'nomService':'Renommé','organisationId':%d}".formatted(organisationId))
                .andExpect(jsonPath("$.nomService").value("Renommé"));
        call(GET, "/api/services/" + id, client, null).andExpect(status().isOk());

        admin(DELETE, "/api/admin/services/" + id, null).andExpect(status().isNoContent());
        call(GET, "/api/services/" + id, client, null).andExpect(status().isNotFound());
        call(POST, "/api/tickets", client, "{'idService':'%s'}".formatted(id)).andExpect(status().isNotFound());
        admin(GET, "/api/admin/services/" + id, null).andExpect(jsonPath("$.actif").value(false));
    }

    @Test
    void procedureStepsAndDocumentsAreEditable() throws Exception {
        String serviceId = createService(newId());
        Integer counter = createCounter("P1");
        ResultActions created = admin(POST, "/api/admin/procedures", """
                {'nom':'Renouvellement','serviceId':'%s',
                 'etapes':[{'libelle':'A','guichetId':%d},{'libelle':'B'}],
                 'documentsRequis':[{'nom':'CIN'},{'nom':'Contrat','signatureRequise':true}]}
                """.formatted(serviceId, counter))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etapes[0].ordre").value(1))
                .andExpect(jsonPath("$.etapes[0].guichetId").value(counter))
                .andExpect(jsonPath("$.documentsRequis.length()").value(2));
        Integer id = read(created, "$.id");
        Integer stepB = read(created, "$.etapes[1].id");

        // B passe en premier, A est supprimée, C est ajoutée
        admin(PUT, "/api/admin/procedures/" + id, """
                {'nom':'Renouvellement','serviceId':'%s',
                 'etapes':[{'id':%d,'libelle':'B'},{'libelle':'C'}],
                 'documentsRequis':[{'nom':'Formulaire','obligatoire':false}]}
                """.formatted(serviceId, stepB))
                .andExpect(status().isOk());
        admin(GET, "/api/admin/procedures/" + id, null)
                .andExpect(jsonPath("$.etapes.length()").value(2))
                .andExpect(jsonPath("$.etapes[0].id").value(stepB))
                .andExpect(jsonPath("$.etapes[1].libelle").value("C"))
                .andExpect(jsonPath("$.documentsRequis.length()").value(1))
                .andExpect(jsonPath("$.documentsRequis[0].obligatoire").value(false));

        admin(PUT, "/api/admin/procedures/" + id,
                "{'nom':'X','serviceId':'%s','etapes':[{'id':999999,'libelle':'Z'}]}".formatted(serviceId))
                .andExpect(status().isBadRequest());
        admin(DELETE, "/api/admin/procedures/" + id, null).andExpect(status().isNoContent());
        call(GET, "/api/procedures/" + id, client, null).andExpect(status().isNotFound());
    }

    @Test
    void countersAndAgentAssignment() throws Exception {
        Integer first = createCounter("G1");
        Integer second = createCounter("G2");
        admin(POST, "/api/admin/guichets", "{'numero':'g1','organisationId':%d}".formatted(organisationId))
                .andExpect(status().isConflict());
        String serviceId = createService(newId());
        admin(PUT, "/api/admin/guichets/" + first,
                "{'numero':'G1','organisationId':%d,'statut':'PAUSE','serviceIds':['%s']}"
                        .formatted(organisationId, serviceId))
                .andExpect(jsonPath("$.statut").value("PAUSED"))
                .andExpect(jsonPath("$.serviceIds[0]").value(serviceId));

        String email = UUID.randomUUID() + "@example.test";
        String password = UUID.randomUUID().toString();
        ResultActions agent = admin(POST, "/api/admin/agents",
                "{'nomComplet':'Agent','email':'%s','motDePasse':'%s'}".formatted(email, password))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
        Integer agentId = read(agent, "$.id");
        admin(POST, "/api/admin/agents",
                "{'nomComplet':'Agent','email':'%s','motDePasse':'%s'}".formatted(email, password))
                .andExpect(status().isConflict());
        admin(POST, "/api/admin/agents", "{'nomComplet':'Agent','email':'sans-mdp@example.test'}")
                .andExpect(status().isBadRequest());

        String assign = "{'agentId':%d}".formatted(agentId);
        admin(PUT, "/api/admin/guichets/" + first + "/agent", assign)
                .andExpect(jsonPath("$.agent.id").value(agentId));
        admin(PUT, "/api/admin/guichets/" + second + "/agent", assign).andExpect(status().isConflict());
        admin(PUT, "/api/admin/guichets/" + second + "/agent", "{'agentId':%d}".formatted(client.getId()))
                .andExpect(status().isNotFound());
        admin(DELETE, "/api/admin/guichets/" + first + "/agent", null)
                .andExpect(jsonPath("$.agent").isEmpty());
        admin(PUT, "/api/admin/guichets/" + second + "/agent", assign).andExpect(status().isOk());

        // L'agent peut se connecter, puis plus du tout après désactivation
        String login = "{'email':'%s','motDePasse':'%s'}".formatted(email, password);
        call(POST, "/api/auth/login", client, login).andExpect(jsonPath("$.type").value("AGENT"));
        Utilisateur saved = utilisateurs.findByEmail(email).orElseThrow();
        admin(DELETE, "/api/admin/agents/" + agentId, null).andExpect(status().isNoContent());
        call(GET, "/api/users/me", saved, null).andExpect(status().isUnauthorized());
        call(POST, "/api/auth/login", client, login).andExpect(status().isUnauthorized());
        admin(GET, "/api/admin/guichets/" + second, null).andExpect(jsonPath("$.agent").isEmpty());

        admin(DELETE, "/api/admin/guichets/" + second, null).andExpect(status().isNoContent());
        admin(PUT, "/api/admin/guichets/" + second + "/agent", assign).andExpect(status().isBadRequest());
    }

    @Test
    void schedulesCrudRejectsOverlaps() throws Exception {
        String serviceId = createService(newId());
        String body = "{'serviceId':'%s','jour':'MONDAY','heureDebut':'%s','heureFin':'%s'}";
        ResultActions morning = admin(POST, "/api/admin/schedules", body.formatted(serviceId, "08:00", "12:00"))
                .andExpect(status().isCreated());
        Integer id = read(morning, "$.id");
        admin(POST, "/api/admin/schedules", body.formatted(serviceId, "13:00", "17:00"))
                .andExpect(status().isCreated());
        admin(POST, "/api/admin/schedules", body.formatted(serviceId, "11:00", "14:00"))
                .andExpect(status().isConflict());
        admin(POST, "/api/admin/schedules", body.formatted(serviceId, "12:00", "09:00"))
                .andExpect(status().isBadRequest());
        admin(PUT, "/api/admin/schedules/" + id, body.formatted(serviceId, "08:30", "12:00"))
                .andExpect(jsonPath("$.heureDebut").value("08:30:00"));
        admin(DELETE, "/api/admin/schedules/" + id, null).andExpect(status().isNoContent());
        admin(GET, "/api/admin/schedules?serviceId=" + serviceId, null)
                .andExpect(jsonPath("$.length()").value(1));
    }
}
