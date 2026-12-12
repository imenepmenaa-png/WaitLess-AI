package com.mines.waitless;

import com.jayway.jsonpath.JsonPath;
import com.mines.waitless.entity.*;
import com.mines.waitless.repository.*;
import com.mines.waitless.security.JwtService;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Utilise la base de développement ; @Transactional annule les écritures après chaque test
@SpringBootTest(properties = {"app.admin.email=", "app.admin.password="})
@Transactional
class SecurityIntegrationTest {

    @Autowired WebApplicationContext context;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired ServiceRepository services;
    @Autowired GuichetRepository guichets;
    @Autowired OrganisationRepository organisations;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;

    private final String password = UUID.randomUUID().toString();
    private MockMvc mvc;
    private Citoyen client;
    private AgentGuichet agent;
    private Administrateur admin;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        client = create(new Citoyen());
        agent = create(new AgentGuichet());
        admin = create(new Administrateur());
    }

    private <T extends Utilisateur> T create(T user) {
        user.setNomComplet("Test");
        user.setEmail(UUID.randomUUID() + "@example.test");
        user.setMotDePasse(passwordEncoder.encode(password));
        return utilisateurs.save(user);
    }

    private ResultActions call(MockHttpServletRequestBuilder request, Utilisateur user) throws Exception {
        return mvc.perform(request.header("Authorization", "Bearer " + jwtService.generateToken(user)));
    }

    private ResultActions json(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String registerBody(String email, String motDePasse) {
        return "{\"nomComplet\":\"Test\",\"email\":\"%s\",\"motDePasse\":\"%s\",\"type\":\"ADMIN\"}"
                .formatted(email, motDePasse);
    }

    private static String roleInToken(String response) {
        String payload = JsonPath.<String>read(response, "$.token").split("\\.")[1];
        return JsonPath.read(new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8), "$.role");
    }

    @Test
    void registerOnlyCreatesClients() throws Exception {
        String email = UUID.randomUUID() + "@example.test";
        String response = json(post("/api/auth/register"), registerBody(email, password))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("CLIENT"))
                .andReturn().getResponse().getContentAsString();
        assertThat(roleInToken(response)).isEqualTo("CLIENT");

        json(post("/api/auth/register"), registerBody(email, password))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }

    @Test
    void invalidInputIsRejected() throws Exception {
        json(post("/api/auth/register"), registerBody("pas-un-email", "123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.motDePasse").exists());
        json(post("/api/auth/login"), "{}").andExpect(status().isBadRequest());
        json(post("/api/auth/login"), "{pas du json").andExpect(status().isBadRequest());
        call(get("/api/inconnu"), client).andExpect(status().isNotFound());
    }

    @Test
    void loginReturnsRoleAndRejectsBadCredentials() throws Exception {
        for (Utilisateur user : new Utilisateur[] {client, agent, admin}) {
            String response = json(post("/api/auth/login"),
                    "{\"email\":\"%s\",\"motDePasse\":\"%s\"}".formatted(user.getEmail(), password))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.type").value(user.getRole().name()))
                    .andReturn().getResponse().getContentAsString();
            assertThat(roleInToken(response)).isEqualTo(user.getRole().name());
        }
        json(post("/api/auth/login"), "{\"email\":\"%s\",\"motDePasse\":\"faux\"}".formatted(client.getEmail()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
        json(post("/api/auth/login"), "{\"email\":\"absent@example.test\",\"motDePasse\":\"faux\"}")
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingOrInvalidTokenIs401() throws Exception {
        mvc.perform(get("/api/services")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer abc"))
                .andExpect(status().isUnauthorized());

        // Token signé avant un changement de rôle : le rôle ne correspond plus à la base
        Administrateur fake = new Administrateur();
        fake.setEmail(client.getEmail());
        call(get("/api/admin/users"), fake).andExpect(status().isUnauthorized());
    }

    @Test
    void eachRoleOnlyReachesItsEndpoints() throws Exception {
        call(get("/api/admin/users"), admin).andExpect(status().isOk());
        call(get("/api/admin/users"), client).andExpect(status().isForbidden());
        call(get("/api/admin/users"), agent).andExpect(status().isForbidden());
        call(post("/api/agent/next"), client).andExpect(status().isForbidden());
        call(post("/api/agent/next"), admin).andExpect(status().isForbidden());
        call(post("/api/agent/next"), agent).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Agent or assigned counter not found"));
        for (String path : new String[] {"/api/tickets/my", "/api/appointments/my"}) {
            call(get(path), client).andExpect(status().isOk());
            call(get(path), agent).andExpect(status().isForbidden());
            call(get(path), admin).andExpect(status().isForbidden());
        }
        for (Utilisateur user : new Utilisateur[] {client, agent, admin}) {
            call(get("/api/users/me"), user).andExpect(status().isOk())
                    .andExpect(jsonPath("$.type").value(user.getRole().name()));
            call(get("/api/services"), user).andExpect(status().isOk());
        }
    }

    @Test
    void existingTicketFlowStillWorks() throws Exception {
        Organisation organisation = new Organisation();
        organisation.setNom("Org test");
        organisations.save(organisation);
        Guichet guichet = new Guichet();
        guichet.setNumero("G-test");
        guichet.setStatut(GuichetStatus.OPEN);
        guichet.setAgent(agent);
        guichet.setOrganisation(organisation);
        guichets.save(guichet);
        com.mines.waitless.entity.Service first = service("TEST-A");
        guichet.getServices().add(first);
        AgentGuichet secondAgent = create(new AgentGuichet());
        Guichet second = new Guichet();
        second.setNumero("G-test-2");
        second.setStatut(GuichetStatus.OPEN);
        second.setAgent(secondAgent);
        second.setOrganisation(organisation);
        guichets.save(second);

        String created = call(post("/api/tickets").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idService\":\"%s\"}".formatted(first.getIdService())), client)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("WAITING"))
                .andExpect(jsonPath("$.service.nomService").value("TEST-A"))
                .andReturn().getResponse().getContentAsString();
        String numero = JsonPath.read(created, "$.numero");

        call(get("/api/queue/" + numero), client).andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value(1));
        call(post("/api/agent/next"), agent).andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("CALLED"));
        call(put("/api/agent/tickets/" + numero + "/hold"), agent)
                .andExpect(jsonPath("$.statut").value("ON_HOLD"));
        call(put("/api/agent/tickets/" + numero + "/resume"), agent)
                .andExpect(jsonPath("$.statut").value("CALLED"));
        call(put("/api/agent/tickets/" + numero + "/transfer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"guichetId\":%d,\"motif\":\"Signature\"}".formatted(second.getIdGuichet())), agent)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guichet").value("G-test-2"));
        call(post("/api/agent/next"), secondAgent).andExpect(status().isOk());
        call(put("/api/agent/tickets/" + numero + "/complete"), secondAgent)
                .andExpect(jsonPath("$.statut").value("COMPLETED"));
        call(put("/api/tickets/" + numero + "/cancel"), client).andExpect(status().isBadRequest());
    }

    private com.mines.waitless.entity.Service service(String name) {
        com.mines.waitless.entity.Service service = new com.mines.waitless.entity.Service();
        service.setIdService(UUID.randomUUID().toString());
        service.setNomService(name);
        service.setDureeMoyenneMinutes(5);
        return services.save(service);
    }
}
