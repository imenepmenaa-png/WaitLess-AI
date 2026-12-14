package com.mines.waitless;

import com.mines.waitless.entity.*;
import com.mines.waitless.repository.ProcedureRepository;
import com.mines.waitless.repository.UtilisateurRepository;
import com.mines.waitless.security.JwtService;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Pendant les tests, le service IA est injoignable : c'est la recherche simple qui répond
@SpringBootTest(properties = {"app.admin.email=", "app.admin.password="})
@Transactional
class AssistantIntegrationTest {

    @Autowired WebApplicationContext context;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired ProcedureRepository procedures;
    @Autowired JwtService jwtService;

    private MockMvc mvc;
    private Citoyen client;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
        client = user(new Citoyen());

        // Mots inventés : les démarches déjà présentes dans la base ne peuvent pas répondre
        Procedure procedure = new Procedure();
        procedure.setNom("Licence zorbage");
        procedure.setDescription("Renouveler une licence de zorbage.");
        DocumentRequis document = new DocumentRequis();
        document.setProcedure(procedure);
        document.setNom("Ancienne licence");
        procedure.getDocumentsRequis().add(document);
        EtapeProcedure etape = new EtapeProcedure();
        etape.setProcedure(procedure);
        etape.setOrdre(1);
        etape.setLibelle("Dépôt du dossier");
        procedure.getEtapes().add(etape);
        procedures.save(procedure);
    }

    private <T extends Utilisateur> T user(T user) {
        user.setNomComplet("Test");
        user.setEmail(UUID.randomUUID() + "@example.test");
        user.setMotDePasse("x");
        return utilisateurs.save(user);
    }

    private ResultActions demander(Utilisateur user, String texte) throws Exception {
        return mvc.perform(post("/api/assistant")
                .header("Authorization", "Bearer " + jwtService.generateToken(user))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"texte\": \"" + texte + "\"}"));
    }

    @Test
    void findsTheProcedureWithItsStepsAndDocuments() throws Exception {
        demander(client, "Je veux renouveler ma licence de ZORBAGE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("recherche simple"))
                .andExpect(jsonPath("$.procedure.nom").value("Licence zorbage"))
                .andExpect(jsonPath("$.procedure.etapes[0].libelle").value("Dépôt du dossier"))
                .andExpect(jsonPath("$.procedure.documentsRequis[0].nom").value("Ancienne licence"));
    }

    @Test
    void saysWhenNothingMatches() throws Exception {
        demander(client, "quxplorf blimtaz")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.procedure").doesNotExist())
                .andExpect(jsonPath("$.message").value("Aucune démarche trouvée, reformulez votre demande"));
    }

    @Test
    void refusesEmptyOrTooLongText() throws Exception {
        demander(client, "   ").andExpect(status().isBadRequest());
        demander(client, "a".repeat(301)).andExpect(status().isBadRequest());
    }

    @Test
    void isForbiddenToAgents() throws Exception {
        demander(user(new AgentGuichet()), "licence zorbage").andExpect(status().isForbidden());
    }
}
