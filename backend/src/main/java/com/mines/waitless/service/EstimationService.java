package com.mines.waitless.service;

import com.mines.waitless.dto.Estimation;
import com.mines.waitless.entity.GuichetStatus;
import com.mines.waitless.repository.GuichetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.LocalDateTime;

// Temps d'attente : demandé au service IA, avec une formule simple en repli.
// Une panne du service IA ne fait jamais échouer la requête.
@org.springframework.stereotype.Service
public class EstimationService {

    private static final Logger log = LoggerFactory.getLogger(EstimationService.class);

    private record Demande(String serviceId, long position, long guichetsActifs,
                           int heure, int jour, int dureeMoyenne) {
    }

    private record Reponse(boolean disponible, Long minutes) {
    }

    private final GuichetRepository guichets;
    private final RestClient ia;

    public EstimationService(GuichetRepository guichets, @Value("${app.ai.url}") String url) {
        this.guichets = guichets;
        SimpleClientHttpRequestFactory requetes = new SimpleClientHttpRequestFactory();
        requetes.setConnectTimeout(Duration.ofSeconds(1));
        requetes.setReadTimeout(Duration.ofSeconds(3));
        this.ia = RestClient.builder().baseUrl(url).requestFactory(requetes).build();
    }

    public long guichetsOuverts(String serviceId) {
        return guichets.countByActifTrueAndStatutAndServices_IdService(GuichetStatus.OPEN, serviceId);
    }

    public Estimation estimer(com.mines.waitless.entity.Service service, long personnesDevant) {
        long ouverts = guichetsOuverts(service.getIdService());
        int duree = service.getDureeMoyenneMinutes() == null ? 0 : service.getDureeMoyenneMinutes();
        if (ouverts > 0) {
            LocalDateTime maintenant = LocalDateTime.now();
            try {
                Reponse reponse = ia.post().uri("/predict")
                        .body(new Demande(service.getIdService(), personnesDevant + 1, ouverts,
                                maintenant.getHour(), maintenant.getDayOfWeek().getValue(), duree))
                        .retrieve()
                        .body(Reponse.class);
                if (reponse != null && reponse.disponible() && reponse.minutes() != null) {
                    return new Estimation(reponse.minutes(), "IA");
                }
            } catch (RestClientException e) {
                log.debug("Service IA indisponible : estimation simple");
            }
        }
        return simple(personnesDevant, duree, ouverts);
    }

    // Personnes devant x durée moyenne, partagé entre les guichets ouverts
    public static Estimation simple(long personnesDevant, int duree, long guichetsOuverts) {
        long guichets = Math.max(1, guichetsOuverts);
        return new Estimation((personnesDevant * duree + guichets - 1) / guichets, "SIMPLE");
    }
}
