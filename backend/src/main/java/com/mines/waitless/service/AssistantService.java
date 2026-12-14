package com.mines.waitless.service;

import com.mines.waitless.dto.AssistantResponse;
import com.mines.waitless.entity.Procedure;
import com.mines.waitless.repository.ProcedureRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.text.Normalizer;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// VoiceDoc : retrouve la démarche demandée. La réponse ne contient que des données de la base.
// Le service IA choisit la démarche ; s'il est indisponible, recherche simple par mots-clés.
// La phrase du client n'est pas écrite dans les logs.
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class AssistantService {

    private static final Logger log = LoggerFactory.getLogger(AssistantService.class);

    // Mots ignorés par la recherche simple (en plus des mots de moins de 3 lettres)
    private static final Set<String> MOTS_VIDES = Set.of("les", "des", "une", "mon", "mes", "pour",
            "avec", "dans", "sur", "veux", "veut", "voudrais", "faire", "comment", "bonjour", "merci", "svp");

    private record Fiche(Integer id, String nom, String description, String motsCles) {
    }

    private record Demande(String texte, List<Fiche> procedures) {
    }

    private record Reponse(Integer procedureId, double score) {
    }

    private final ProcedureRepository procedures;
    private final RestClient ia;

    public AssistantService(ProcedureRepository procedures, @Value("${app.ai.url}") String url) {
        this.procedures = procedures;
        SimpleClientHttpRequestFactory requetes = new SimpleClientHttpRequestFactory();
        requetes.setConnectTimeout(Duration.ofSeconds(1));
        requetes.setReadTimeout(Duration.ofSeconds(3));
        this.ia = RestClient.builder().baseUrl(url).requestFactory(requetes).build();
    }

    public AssistantResponse repondre(String texte) {
        List<Procedure> actives = procedures.findAll().stream().filter(Procedure::isActif).toList();
        try {
            List<Fiche> fiches = actives.stream()
                    .map(p -> new Fiche(p.getIdProcedure(), p.getNom(), p.getDescription(), p.getMotsCles()))
                    .toList();
            Reponse reponse = ia.post().uri("/assistant")
                    .body(new Demande(texte, fiches))
                    .retrieve()
                    .body(Reponse.class);
            if (reponse != null) {
                return actives.stream()
                        .filter(p -> p.getIdProcedure().equals(reponse.procedureId()))
                        .findFirst()
                        .map(p -> AssistantResponse.trouvee("IA", p))
                        .orElseGet(() -> AssistantResponse.aucune("IA"));
            }
        } catch (RestClientException e) {
            log.debug("Service IA indisponible : recherche simple");
        }
        return rechercheSimple(texte, actives);
    }

    // Un mot trouvé dans le nom vaut 2 points, dans la description 1 point.
    // Plus de la moitié des mots de la demande doivent être trouvés.
    private AssistantResponse rechercheSimple(String texte, List<Procedure> actives) {
        Set<String> demandes = mots(texte);
        Procedure meilleure = null;
        int meilleurScore = 0;
        for (Procedure procedure : actives) {
            Set<String> nom = mots(procedure.getNom());
            Set<String> description = mots(procedure.getDescription());
            int trouves = 0;
            int score = 0;
            for (String mot : demandes) {
                if (nom.contains(mot)) {
                    trouves++;
                    score += 2;
                } else if (description.contains(mot)) {
                    trouves++;
                    score++;
                }
            }
            if (trouves * 2 > demandes.size() && score > meilleurScore) {
                meilleure = procedure;
                meilleurScore = score;
            }
        }
        return meilleure == null ? AssistantResponse.aucune("recherche simple")
                : AssistantResponse.trouvee("recherche simple", meilleure);
    }

    // Minuscules, accents retirés, mots utiles seulement
    private static Set<String> mots(String texte) {
        if (texte == null) {
            return Set.of();
        }
        String simple = Normalizer.normalize(texte.toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return Arrays.stream(simple.split("[^a-z0-9]+"))
                .filter(mot -> mot.length() >= 3 && !MOTS_VIDES.contains(mot))
                .collect(Collectors.toSet());
    }
}
