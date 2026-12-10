package com.mines.waitless;

import com.mines.waitless.entity.*;
import com.mines.waitless.repository.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {"app.admin.email=", "app.admin.password="})
@Transactional
class DataModelIntegrationTest {

    @Autowired EntityManager em;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired OrganisationRepository organisations;
    @Autowired ServiceRepository services;
    @Autowired ProcedureRepository procedures;
    @Autowired GuichetRepository guichets;
    @Autowired TicketRepository tickets;
    @Autowired EtapeParcoursRepository etapes;
    @Autowired TransfertGuichetRepository transferts;
    @Autowired NotificationRepository notifications;

    private <T extends Utilisateur> T user(T user) {
        user.setNomComplet("Test");
        user.setEmail(UUID.randomUUID() + "@example.test");
        user.setMotDePasse("x");
        return utilisateurs.save(user);
    }

    private com.mines.waitless.entity.Service service(Organisation organisation) {
        com.mines.waitless.entity.Service service = new com.mines.waitless.entity.Service();
        service.setIdService(UUID.randomUUID().toString());
        service.setNomService("Service test");
        service.setOrganisation(organisation);
        return services.save(service);
    }

    private Guichet guichet(Organisation organisation, com.mines.waitless.entity.Service service) {
        Guichet guichet = new Guichet();
        guichet.setNumero("G");
        guichet.setStatut(GuichetStatus.OPEN);
        guichet.setOrganisation(organisation);
        guichet.getServices().add(service);
        return guichets.save(guichet);
    }

    private Ticket ticket(String numero, Utilisateur client,
                          com.mines.waitless.entity.Service service, Procedure procedure) {
        Ticket ticket = new Ticket();
        ticket.setNumero(numero);
        ticket.setStatut(TicketStatus.WAITING);
        ticket.setHeureCreation(LocalDateTime.now());
        ticket.setUtilisateur(client);
        ticket.setService(service);
        ticket.setProcedure(procedure);
        return tickets.save(ticket);
    }

    @Test
    void journeyAcrossTwoCountersIsPersisted() {
        Organisation organisation = new Organisation();
        organisation.setNom("Org");
        organisations.save(organisation);
        com.mines.waitless.entity.Service service = service(organisation);
        Guichet first = guichet(organisation, service);
        Guichet second = guichet(organisation, service);

        Procedure procedure = new Procedure();
        procedure.setNom("Procédure");
        procedure.setService(service);
        EtapeProcedure step = new EtapeProcedure();
        step.setOrdre(1);
        step.setLibelle("Vérification");
        step.setProcedure(procedure);
        step.setGuichet(first);
        procedure.getEtapes().add(step);
        DocumentRequis document = new DocumentRequis();
        document.setNom("CIN");
        document.setProcedure(procedure);
        procedure.getDocumentsRequis().add(document);
        procedures.save(procedure);

        Citoyen client = user(new Citoyen());
        AgentGuichet agent = user(new AgentGuichet());
        Ticket ticket = ticket("TCK-A", client, service, procedure);
        // Plusieurs tickets peuvent suivre la même procédure
        ticket("TCK-B", client, service, procedure);

        EtapeParcours etape = new EtapeParcours();
        etape.setTicket(ticket);
        etape.setOrdre(1);
        etape.setEtapeProcedure(step);
        etape.setGuichet(second);
        etape.setPrioritaire(true);
        etape.setHeureEntree(LocalDateTime.now());
        etapes.save(etape);
        ticket.setEtapeCourante(etape);
        ticket.setGuichet(second);
        ticket.setStatut(TicketStatus.TRANSFERRED);

        TransfertGuichet transfert = new TransfertGuichet();
        transfert.setTicket(ticket);
        transfert.setGuichetOrigine(first);
        transfert.setGuichetDestination(second);
        transfert.setAgent(agent);
        transfert.setDateTransfert(LocalDateTime.now());
        transferts.save(transfert);

        Notification notification = new Notification();
        notification.setDestinataire(client);
        notification.setTicket(ticket);
        notification.setType(NotificationType.TICKET_TRANSFERRED);
        notification.setTitre("Transfert");
        notification.setMessage("Rendez-vous au guichet suivant");
        notification.setDateCreation(LocalDateTime.now());
        notifications.save(notification);

        em.flush();
        em.clear();

        Ticket reloaded = tickets.findByNumero("TCK-A").orElseThrow();
        assertThat(reloaded.getId()).isNotNull();
        assertThat(reloaded.getVersion()).isEqualTo(1L);
        assertThat(reloaded.getStatut()).isEqualTo(TicketStatus.TRANSFERRED);
        assertThat(reloaded.getEtapeCourante().isPrioritaire()).isTrue();
        assertThat(reloaded.getProcedure().getEtapes()).hasSize(1);
        assertThat(reloaded.getProcedure().getDocumentsRequis()).hasSize(1);
        assertThat(reloaded.getGuichet().getServices()).hasSize(1);
    }

    @Test
    void concurrentTicketUpdateIsRejected() {
        com.mines.waitless.entity.Service service = service(null);
        Ticket stale = ticket("TCK-V", user(new Citoyen()), service, null);
        em.flush();
        em.detach(stale);

        Ticket fresh = tickets.findByNumero("TCK-V").orElseThrow();
        fresh.setStatut(TicketStatus.CALLED);
        em.flush();

        stale.setStatut(TicketStatus.CANCELLED);
        assertThatThrownBy(() -> tickets.saveAndFlush(stale))
                .isInstanceOf(OptimisticLockingFailureException.class);
    }

    @Test
    void ticketNumberIsUnique() {
        com.mines.waitless.entity.Service service = service(null);
        Citoyen client = user(new Citoyen());
        ticket("TCK-U", client, service, null);
        assertThatThrownBy(() -> {
            ticket("TCK-U", client, service, null);
            tickets.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}
