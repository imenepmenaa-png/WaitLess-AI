package com.mines.waitless.service;

import com.mines.waitless.dto.*;
import com.mines.waitless.entity.*;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.kafka.NotificationProducer;
import com.mines.waitless.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

// Cycle de vie d'un ticket. Chaque méthode est une transaction : le ticket, son étape
// et le transfert sont enregistrés ensemble ou pas du tout. La notification part ensuite
// dans Kafka, seulement si la transaction a réussi.
@Service
@Transactional
public class TicketService {

    // Le client occupe le guichet
    private static final EnumSet<TicketStatus> AU_GUICHET =
            EnumSet.of(TicketStatus.CALLED, TicketStatus.IN_PROGRESS);
    // Le ticket est pris en charge par le guichet (au guichet ou en pause)
    private static final EnumSet<TicketStatus> EN_COURS =
            EnumSet.of(TicketStatus.CALLED, TicketStatus.IN_PROGRESS, TicketStatus.ON_HOLD);

    private final TicketRepository tickets;
    private final EtapeParcoursRepository etapes;
    private final TransfertGuichetRepository transferts;
    private final GuichetRepository guichets;
    private final ServiceRepository services;
    private final NotificationService notifications;
    private final NotificationProducer producer;
    private final EstimationService estimations;

    public TicketService(TicketRepository tickets, EtapeParcoursRepository etapes,
                         TransfertGuichetRepository transferts, GuichetRepository guichets,
                         ServiceRepository services, NotificationService notifications,
                         NotificationProducer producer, EstimationService estimations) {
        this.tickets = tickets;
        this.etapes = etapes;
        this.transferts = transferts;
        this.guichets = guichets;
        this.services = services;
        this.notifications = notifications;
        this.producer = producer;
        this.estimations = estimations;
    }

    // ---------- Client ----------

    public TicketResponse create(Utilisateur utilisateur, String idService) {
        com.mines.waitless.entity.Service service = services.findById(idService)
                .filter(com.mines.waitless.entity.Service::isActif)
                .orElseThrow(() -> ApiException.notFound("Service not found"));

        Ticket ticket = new Ticket();
        ticket.setNumero("TCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        ticket.setStatut(TicketStatus.WAITING);
        ticket.setHeureCreation(LocalDateTime.now());
        ticket.setTempsAttenteEstimee(
                service.getDureeMoyenneMinutes() == null ? 0 : service.getDureeMoyenneMinutes());
        ticket.setUtilisateur(utilisateur);
        ticket.setService(service);
        tickets.save(ticket);
        ouvrirEtape(ticket, 1, null, false);

        producer.envoyer(ticket, NotificationType.TICKET_CREATED, "Ticket enregistré",
                "Votre ticket " + ticket.getNumero() + " est dans la file « " + service.getNomService() + " ».");
        return TicketResponse.from(ticket);
    }

    public TicketResponse cancel(Utilisateur utilisateur, String numero) {
        Ticket ticket = findOwnTicket(numero, utilisateur, "You cannot cancel this ticket");
        exiger(ticket, EnumSet.of(TicketStatus.WAITING), "This ticket can no longer be cancelled");
        ticket.setStatut(TicketStatus.CANCELLED);
        fermerEtape(ticket, EtapeStatus.CANCELLED);
        producer.envoyer(ticket, NotificationType.TICKET_CANCELLED, "Ticket annulé",
                "Votre ticket " + ticket.getNumero() + " a été annulé.");
        prevenirProchains(ticket.getService());
        return TicketResponse.from(ticket);
    }

    @Transactional(readOnly = true)
    public QueueResponse queueInformation(Utilisateur utilisateur, String numero) {
        Ticket ticket = findOwnTicket(numero, utilisateur, "You cannot access this ticket");
        String guichet = ticket.getGuichet() == null ? null : ticket.getGuichet().getNumero();

        if (ticket.getStatut() != TicketStatus.WAITING) {
            return new QueueResponse(ticket.getNumero(), ticket.getStatut(), 0, 0, 0, guichet, null);
        }

        EtapeParcours etape = ticket.getEtapeCourante();
        long devant = etape.getGuichet() == null
                ? etapes.countByStatutAndGuichetIsNullAndTicket_Service_IdServiceAndIdLessThan(
                        EtapeStatus.WAITING, ticket.getService().getIdService(), etape.getId())
                : etapes.countByStatutAndGuichetAndIdLessThan(
                        EtapeStatus.WAITING, etape.getGuichet(), etape.getId());
        Integer duree = ticket.getService().getDureeMoyenneMinutes();
        // Le modèle apprend sur la file d'un service : un client transféré, prioritaire
        // à un guichet précis, garde l'estimation simple
        Estimation estimation = etape.getGuichet() == null
                ? estimations.estimer(ticket.getService(), devant)
                : EstimationService.simple(devant, duree == null ? 0 : duree, 1);
        return new QueueResponse(ticket.getNumero(), ticket.getStatut(), devant + 1, devant,
                estimation.minutes(), guichet, estimation.source());
    }

    @Transactional(readOnly = true)
    public List<ParcoursResponse> parcours(Utilisateur utilisateur, String numero) {
        Ticket ticket = findOwnTicket(numero, utilisateur, "You cannot access this ticket");
        return etapes.findByTicketOrderByOrdre(ticket).stream().map(ParcoursResponse::from).toList();
    }

    // ---------- Agent ----------

    @Transactional(readOnly = true)
    public AgentQueueResponse queue(Utilisateur agent) {
        Guichet guichet = guichetDe(agent);
        List<AgentQueueResponse.Item> enCours = tickets.findByGuichetAndStatutInOrderByHeureAppel(guichet, EN_COURS)
                .stream().map(AgentQueueResponse.Item::from).toList();
        List<AgentQueueResponse.Item> enAttente = etapes.fileDuGuichet(guichet, EtapeStatus.WAITING)
                .stream().map(etape -> AgentQueueResponse.Item.from(etape.getTicket())).toList();
        return new AgentQueueResponse(enCours, enAttente);
    }

    public TicketCalledResponse callNext(Utilisateur agent) {
        Guichet guichet = guichetDe(agent);
        if (!guichet.isActif() || guichet.getStatut() != GuichetStatus.OPEN) {
            throw ApiException.badRequest("Counter is not open");
        }
        verifierGuichetLibre(guichet);

        EtapeParcours etape = etapes.fileDuGuichet(guichet, EtapeStatus.WAITING).stream().findFirst()
                .orElseThrow(() -> ApiException.notFound("No waiting tickets"));
        LocalDateTime maintenant = LocalDateTime.now();
        etape.setGuichet(guichet);
        etape.setAgent(guichet.getAgent());
        etape.setStatut(EtapeStatus.CALLED);
        etape.setHeureAppel(maintenant);

        // @Version sur Ticket : si deux guichets appellent le même ticket, un seul réussit
        Ticket ticket = etape.getTicket();
        ticket.setStatut(TicketStatus.CALLED);
        ticket.setHeureAppel(maintenant);
        ticket.setGuichet(guichet);

        producer.envoyer(ticket, NotificationType.TICKET_CALLED, "C'est votre tour",
                "Ticket " + ticket.getNumero() + " : présentez-vous au guichet " + guichet.getNumero() + ".");
        prevenirProchains(ticket.getService());
        return new TicketCalledResponse("Ticket called successfully", ticket.getNumero(),
                ticket.getStatut(), maintenant.toString(), guichet.getNumero());
    }

    public TicketStatusResponse start(Utilisateur agent, String numero) {
        Ticket ticket = findCounterTicket(guichetDe(agent), numero);
        exiger(ticket, EnumSet.of(TicketStatus.CALLED), "Only called tickets can be started");
        ticket.getEtapeCourante().setStatut(EtapeStatus.IN_PROGRESS);
        ticket.getEtapeCourante().setHeureDebut(LocalDateTime.now());
        return changer(ticket, TicketStatus.IN_PROGRESS, "Ticket started");
    }

    public TicketStatusResponse hold(Utilisateur agent, String numero) {
        Ticket ticket = findCounterTicket(guichetDe(agent), numero);
        exiger(ticket, AU_GUICHET, "Only called tickets can be put on hold");
        return changer(ticket, TicketStatus.ON_HOLD, "Ticket put on hold");
    }

    public TicketStatusResponse resume(Utilisateur agent, String numero) {
        Guichet guichet = guichetDe(agent);
        Ticket ticket = findCounterTicket(guichet, numero);
        exiger(ticket, EnumSet.of(TicketStatus.ON_HOLD), "Only tickets on hold can be resumed");
        verifierGuichetLibre(guichet);
        ticket.getEtapeCourante().setStatut(EtapeStatus.CALLED);
        return changer(ticket, TicketStatus.CALLED, "Ticket resumed");
    }

    public TicketStatusResponse complete(Utilisateur agent, String numero) {
        Ticket ticket = findCounterTicket(guichetDe(agent), numero);
        exiger(ticket, EN_COURS, "Ticket cannot be completed");
        ticket.setHeureFin(LocalDateTime.now());
        fermerEtape(ticket, EtapeStatus.COMPLETED);
        return changer(ticket, TicketStatus.COMPLETED, "Ticket completed successfully");
    }

    public TicketStatusResponse missed(Utilisateur agent, String numero) {
        Ticket ticket = findCounterTicket(guichetDe(agent), numero);
        exiger(ticket, EnumSet.of(TicketStatus.CALLED), "Only called tickets can be marked as missed");
        ticket.setHeureFin(LocalDateTime.now());
        fermerEtape(ticket, EtapeStatus.MISSED);
        return changer(ticket, TicketStatus.MISSED, "Ticket marked as missed");
    }

    public TicketTransferResponse transfer(Utilisateur agent, String numero, TransferTicketRequest request) {
        Guichet origine = guichetDe(agent);
        // Après un transfert, le ticket n'est plus à ce guichet : un second transfert est refusé
        Ticket ticket = findCounterTicket(origine, numero);
        exiger(ticket, EN_COURS, "Ticket cannot be transferred");

        Guichet destination = guichets.findById(request.guichetId())
                .orElseThrow(() -> ApiException.notFound("Destination counter not found"));
        if (destination.getIdGuichet().equals(origine.getIdGuichet())) {
            throw ApiException.badRequest("Destination must be another counter");
        }
        if (!destination.getOrganisation().getIdOrganisation()
                .equals(origine.getOrganisation().getIdOrganisation())) {
            throw ApiException.badRequest("Destination belongs to another organisation");
        }
        if (!destination.isActif() || destination.getStatut() != GuichetStatus.OPEN) {
            throw new ApiException(HttpStatus.CONFLICT, "Destination counter is not open");
        }

        int ordre = ticket.getEtapeCourante().getOrdre();
        fermerEtape(ticket, EtapeStatus.COMPLETED);
        ouvrirEtape(ticket, ordre + 1, destination, true);
        ticket.setGuichet(destination);
        ticket.setStatut(TicketStatus.WAITING);
        ticket.setHeureAppel(null);

        TransfertGuichet transfert = new TransfertGuichet();
        transfert.setTicket(ticket);
        transfert.setGuichetOrigine(origine);
        transfert.setGuichetDestination(destination);
        transfert.setAgent(origine.getAgent());
        transfert.setMotif(request.motif());
        transfert.setObligatoire(!Boolean.FALSE.equals(request.obligatoire()));
        transfert.setDateTransfert(LocalDateTime.now());
        transferts.save(transfert);

        producer.envoyer(ticket, NotificationType.TICKET_TRANSFERRED, "Changement de guichet",
                "Ticket " + ticket.getNumero() + " : rendez-vous au guichet " + destination.getNumero()
                        + ". Vous êtes prioritaire.");
        return new TicketTransferResponse("Ticket transferred successfully",
                ticket.getNumero(), destination.getNumero(), ticket.getStatut());
    }

    @Transactional(readOnly = true)
    public TransferHistoryResponse transferHistory(Utilisateur agent) {
        Guichet guichet = guichetDe(agent);
        return new TransferHistoryResponse(
                transferts.findByGuichetDestinationOrderByDateTransfertDesc(guichet)
                        .stream().map(TransferHistoryResponse.Item::from).toList(),
                transferts.findByGuichetOrigineOrderByDateTransfertDesc(guichet)
                        .stream().map(TransferHistoryResponse.Item::from).toList());
    }

    @Transactional(readOnly = true)
    public CounterSummaryResponse counter(Utilisateur agent) {
        return resumer(guichetDe(agent));
    }

    // Les guichets fermés ou en pause sont listés aussi : transfer() les refuse
    @Transactional(readOnly = true)
    public List<CounterSummaryResponse> transferDestinations(Utilisateur agent) {
        Guichet guichet = guichetDe(agent);
        return guichets.findByOrganisationAndActifTrueAndIdGuichetNotOrderByNumero(
                        guichet.getOrganisation(), guichet.getIdGuichet())
                .stream().map(this::resumer).toList();
    }

    private CounterSummaryResponse resumer(Guichet guichet) {
        return CounterSummaryResponse.from(guichet, etapes.fileDuGuichet(guichet, EtapeStatus.WAITING).size());
    }

    // ---------- Outils ----------

    // Appelée quand la file d'un service avance : prévient une seule fois ceux qui
    // n'ont plus que 3 personnes (ou moins) devant eux
    private void prevenirProchains(com.mines.waitless.entity.Service service) {
        for (EtapeParcours etape : etapes.findTop4ByStatutAndGuichetIsNullAndTicket_Service_IdServiceOrderById(
                EtapeStatus.WAITING, service.getIdService())) {
            Ticket ticket = etape.getTicket();
            if (!notifications.dejaNotifie(ticket, NotificationType.TURN_APPROACHING)) {
                producer.envoyer(ticket, NotificationType.TURN_APPROACHING, "Votre tour approche",
                        "Ticket " + ticket.getNumero() + " : 3 personnes au maximum avant vous.");
            }
        }
    }

    private void ouvrirEtape(Ticket ticket, int ordre, Guichet guichet, boolean prioritaire) {
        EtapeParcours etape = new EtapeParcours();
        etape.setTicket(ticket);
        etape.setOrdre(ordre);
        etape.setGuichet(guichet);
        etape.setPrioritaire(prioritaire);
        etape.setHeureEntree(LocalDateTime.now());
        ticket.setEtapeCourante(etapes.save(etape));
    }

    private void fermerEtape(Ticket ticket, EtapeStatus statut) {
        ticket.getEtapeCourante().setStatut(statut);
        ticket.getEtapeCourante().setHeureFin(LocalDateTime.now());
    }

    private TicketStatusResponse changer(Ticket ticket, TicketStatus statut, String message) {
        ticket.setStatut(statut);
        return new TicketStatusResponse(message, ticket.getNumero(), statut);
    }

    private void exiger(Ticket ticket, EnumSet<TicketStatus> autorises, String message) {
        if (!autorises.contains(ticket.getStatut())) {
            throw ApiException.badRequest(message);
        }
    }

    private void verifierGuichetLibre(Guichet guichet) {
        if (tickets.existsByGuichetAndStatutIn(guichet, AU_GUICHET)) {
            throw new ApiException(HttpStatus.CONFLICT, "Finish the current ticket first");
        }
    }

    private Guichet guichetDe(Utilisateur agent) {
        return guichets.findByAgent_Id(agent.getId())
                .orElseThrow(() -> ApiException.forbidden("Agent or assigned counter not found"));
    }

    // Le ticket doit être affecté au guichet de l'agent
    private Ticket findCounterTicket(Guichet guichet, String numero) {
        Ticket ticket = find(numero);
        if (ticket.getGuichet() == null
                || !ticket.getGuichet().getIdGuichet().equals(guichet.getIdGuichet())) {
            throw ApiException.forbidden("This ticket is not assigned to your counter");
        }
        return ticket;
    }

    private Ticket findOwnTicket(String numero, Utilisateur utilisateur, String forbiddenMessage) {
        Ticket ticket = find(numero);
        if (!ticket.getUtilisateur().getId().equals(utilisateur.getId())) {
            throw ApiException.forbidden(forbiddenMessage);
        }
        return ticket;
    }

    private Ticket find(String numero) {
        return tickets.findByNumero(numero).orElseThrow(() -> ApiException.notFound("Ticket not found"));
    }
}
