package com.mines.waitless.service;

import com.mines.waitless.dto.StatisticsResponse;
import com.mines.waitless.entity.*;
import com.mines.waitless.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.stream.Collectors;

// Statistiques recalculées à chaque appel à partir de la base
@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private final UtilisateurRepository utilisateurs;
    private final GuichetRepository guichets;
    private final ServiceRepository services;
    private final TicketRepository tickets;
    private final EtapeParcoursRepository etapes;
    private final TransfertGuichetRepository transferts;

    public StatisticsService(UtilisateurRepository utilisateurs, GuichetRepository guichets,
                             ServiceRepository services, TicketRepository tickets,
                             EtapeParcoursRepository etapes, TransfertGuichetRepository transferts) {
        this.utilisateurs = utilisateurs;
        this.guichets = guichets;
        this.services = services;
        this.tickets = tickets;
        this.etapes = etapes;
        this.transferts = transferts;
    }

    public StatisticsResponse today() {
        LocalDateTime debut = LocalDate.now().atStartOfDay();
        LocalDateTime fin = debut.plusDays(1);
        List<Ticket> duJour = tickets.findByHeureCreationGreaterThanEqualAndHeureCreationBefore(debut, fin);
        List<EtapeParcours> passages = etapes.findByHeureEntreeGreaterThanEqualAndHeureEntreeBefore(debut, fin);

        List<StatisticsResponse.ServiceStats> parService = services.findAll().stream()
                .map(service -> statsDuService(service, duJour, passages))
                .toList();

        // TreeMap : les heures sont rangées dans l'ordre
        List<StatisticsResponse.HourStats> parHeure = duJour.stream()
                .collect(Collectors.groupingBy(ticket -> ticket.getHeureCreation().getHour(),
                        TreeMap::new, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> new StatisticsResponse.HourStats(entry.getKey(), entry.getValue()))
                .toList();

        return new StatisticsResponse(
                utilisateurs.countClients(),
                guichets.countByActifTrueAndStatut(GuichetStatus.OPEN),
                duJour.size(),
                compter(duJour, TicketStatus.WAITING),
                compter(duJour, TicketStatus.COMPLETED),
                transferts.countByDateTransfertGreaterThanEqualAndDateTransfertBefore(debut, fin),
                attenteMoyenne(passages),
                traitementMoyen(passages),
                parService,
                parHeure);
    }

    private StatisticsResponse.ServiceStats statsDuService(com.mines.waitless.entity.Service service,
                                                           List<Ticket> duJour, List<EtapeParcours> passages) {
        String id = service.getIdService();
        List<Ticket> sesTickets = duJour.stream()
                .filter(ticket -> ticket.getService().getIdService().equals(id)).toList();
        List<EtapeParcours> sesPassages = passages.stream()
                .filter(etape -> etape.getTicket().getService().getIdService().equals(id)).toList();
        return new StatisticsResponse.ServiceStats(id, service.getNomService(), sesTickets.size(),
                compter(sesTickets, TicketStatus.WAITING), compter(sesTickets, TicketStatus.COMPLETED),
                attenteMoyenne(sesPassages), traitementMoyen(sesPassages));
    }

    private long compter(List<Ticket> liste, TicketStatus statut) {
        return liste.stream().filter(ticket -> ticket.getStatut() == statut).count();
    }

    // Attente : de l'entrée dans la file jusqu'à l'appel
    private Double attenteMoyenne(List<EtapeParcours> passages) {
        return enMinutes(passages.stream()
                .filter(etape -> etape.getHeureAppel() != null)
                .mapToLong(etape -> Duration.between(etape.getHeureEntree(), etape.getHeureAppel()).toSeconds())
                .average());
    }

    // Traitement : du début (ou de l'appel si l'agent n'a pas cliqué « commencer ») à la fin
    private Double traitementMoyen(List<EtapeParcours> passages) {
        return enMinutes(passages.stream()
                .filter(etape -> etape.getStatut() == EtapeStatus.COMPLETED)
                .mapToLong(etape -> Duration.between(
                        etape.getHeureDebut() != null ? etape.getHeureDebut() : etape.getHeureAppel(),
                        etape.getHeureFin()).toSeconds())
                .average());
    }

    // Secondes vers minutes, avec une décimale
    private Double enMinutes(OptionalDouble secondes) {
        return secondes.isPresent() ? Math.round(secondes.getAsDouble() / 6) / 10.0 : null;
    }
}
