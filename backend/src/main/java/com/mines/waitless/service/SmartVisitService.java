package com.mines.waitless.service;

import com.mines.waitless.dto.Estimation;
import com.mines.waitless.dto.SmartVisitResponse;
import com.mines.waitless.entity.EtapeParcours;
import com.mines.waitless.entity.EtapeStatus;
import com.mines.waitless.entity.HoraireTravail;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.EtapeParcoursRepository;
import com.mines.waitless.repository.HoraireTravailRepository;
import com.mines.waitless.repository.ServiceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

// « Dois-je venir maintenant ? » : uniquement à partir des données de la base
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class SmartVisitService {

    // En dessous, l'historique ne permet pas de conseiller une heure
    private static final int MIN_PASSAGES = 10;
    private static final int MIN_PASSAGES_PAR_HEURE = 3;

    private record Moment(String libelle, double attenteMoyenne) {
    }

    private final ServiceRepository services;
    private final EtapeParcoursRepository etapes;
    private final HoraireTravailRepository horaires;
    private final EstimationService estimations;

    public SmartVisitService(ServiceRepository services, EtapeParcoursRepository etapes,
                             HoraireTravailRepository horaires, EstimationService estimations) {
        this.services = services;
        this.etapes = etapes;
        this.horaires = horaires;
        this.estimations = estimations;
    }

    public SmartVisitResponse analyser(String serviceId) {
        com.mines.waitless.entity.Service service = services.findById(serviceId)
                .filter(com.mines.waitless.entity.Service::isActif)
                .orElseThrow(() -> ApiException.notFound("Service not found"));

        long enAttente = etapes.countByStatutAndGuichetIsNullAndTicket_Service_IdService(
                EtapeStatus.WAITING, serviceId);
        long ouverts = estimations.guichetsOuverts(serviceId);
        double parGuichet = (double) enAttente / Math.max(1, ouverts);
        String affluence = parGuichet <= 2 ? "FAIBLE" : parGuichet <= 5 ? "MOYENNE" : "ELEVEE";

        LocalDateTime maintenant = LocalDateTime.now();
        List<HoraireTravail> plages = horaires.findByService_IdService(serviceId);
        // Sans horaires enregistrés, le service n'est pas considéré comme fermé
        boolean ouvert = plages.isEmpty()
                || estOuvert(plages, maintenant.getDayOfWeek(), maintenant.toLocalTime());

        Estimation estimation = ouvert && ouverts > 0 ? estimations.estimer(service, enAttente) : null;
        Moment meilleur = meilleurMoment(serviceId, plages, maintenant);

        String conseil;
        if (estimation != null && (affluence.equals("FAIBLE")
                || (meilleur != null && estimation.minutes() <= meilleur.attenteMoyenne()))) {
            conseil = "Venez maintenant";
        } else {
            String motif = ouverts == 0 ? "Aucun guichet ouvert. " : ouvert ? "" : "Service fermé. ";
            conseil = motif + (meilleur != null
                    ? "Meilleur moment : " + meilleur.libelle()
                    : "Pas assez de données pour conseiller un meilleur moment");
        }

        return new SmartVisitResponse(affluence, enAttente, ouverts,
                estimation == null ? null : estimation.minutes(),
                estimation == null ? null : estimation.source(), conseil);
    }

    private boolean estOuvert(List<HoraireTravail> plages, DayOfWeek jour, LocalTime heure) {
        return plages.stream().anyMatch(p -> p.getJour().equals(jour.name())
                && !heure.isBefore(p.getHeureDebut()) && heure.isBefore(p.getHeureFin()));
    }

    // L'heure d'ouverture à venir où l'attente observée a été la plus courte
    private Moment meilleurMoment(String serviceId, List<HoraireTravail> plages, LocalDateTime maintenant) {
        List<EtapeParcours> passages =
                etapes.findByOrdreAndHeureAppelNotNullAndTicket_Service_IdService(1, serviceId);
        if (passages.size() < MIN_PASSAGES) {
            return null;
        }
        Map<Integer, List<EtapeParcours>> parHeure = passages.stream()
                .collect(Collectors.groupingBy(e -> e.getHeureEntree().getHour()));

        for (int dansJours = 0; dansJours <= 7; dansJours++) {
            DayOfWeek jour = maintenant.plusDays(dansJours).getDayOfWeek();
            Moment meilleur = null;
            for (var entree : parHeure.entrySet()) {
                int heure = entree.getKey();
                if (entree.getValue().size() < MIN_PASSAGES_PAR_HEURE
                        || (dansJours == 0 && heure <= maintenant.getHour())
                        || !estOuvert(plages, jour, LocalTime.of(heure, 0))) {
                    continue;
                }
                double moyenne = entree.getValue().stream()
                        .mapToLong(e -> Duration.between(e.getHeureEntree(), e.getHeureAppel()).toMinutes())
                        .average().orElse(0);
                if (meilleur == null || moyenne < meilleur.attenteMoyenne()) {
                    String nomJour = dansJours == 0 ? "aujourd’hui" : dansJours == 1 ? "demain"
                            : jour.getDisplayName(TextStyle.FULL, Locale.FRENCH);
                    meilleur = new Moment(nomJour + " vers " + heure + " h", moyenne);
                }
            }
            if (meilleur != null) {
                return meilleur;
            }
        }
        return null;
    }
}
