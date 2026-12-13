package com.mines.waitless;

import com.mines.waitless.entity.*;
import com.mines.waitless.kafka.NotificationProducer;
import com.mines.waitless.kafka.NotificationRequestedEvent;
import com.mines.waitless.repository.*;
import com.mines.waitless.service.NotificationService;
import com.mines.waitless.service.TicketService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

// Vrai parcours par un broker embarqué. Pas de @Transactional : il faut un vrai commit,
// donc les données créées sont supprimées après chaque test.
@SpringBootTest(properties = {"app.admin.email=", "app.admin.password=",
        "spring.kafka.listener.auto-startup=true"})
@EmbeddedKafka(partitions = 1, topics = NotificationProducer.TOPIC,
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
@DirtiesContext
class NotificationKafkaTest {

    @Autowired TicketService ticketService;
    @Autowired NotificationService notificationService;
    @Autowired KafkaTemplate<String, NotificationRequestedEvent> kafka;
    @Autowired TransactionTemplate transaction;
    @Autowired JdbcTemplate jdbc;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired OrganisationRepository organisations;
    @Autowired ServiceRepository services;

    private Citoyen client;
    private Organisation organisation;
    private String serviceId;

    @BeforeEach
    void setUp() {
        client = new Citoyen();
        client.setNomComplet("Test");
        client.setEmail(UUID.randomUUID() + "@example.test");
        client.setMotDePasse("x");
        utilisateurs.save(client);

        organisation = new Organisation();
        organisation.setNom("Org test");
        organisations.save(organisation);

        com.mines.waitless.entity.Service service = new com.mines.waitless.entity.Service();
        serviceId = UUID.randomUUID().toString();
        service.setIdService(serviceId);
        service.setNomService("Etat civil");
        service.setOrganisation(organisation);
        services.save(service);
    }

    @AfterEach
    void cleanUp() {
        Long id = client.getId();
        jdbc.update("delete from notifications where destinataire_id = ?", id);
        jdbc.update("update tickets set etape_courante_id = null where utilisateur_id = ?", id);
        jdbc.update("delete from etapes_parcours where ticket_id in "
                + "(select id from tickets where utilisateur_id = ?)", id);
        jdbc.update("delete from tickets where utilisateur_id = ?", id);
        services.deleteById(serviceId);
        organisations.delete(organisation);
        utilisateurs.delete(client);
    }

    @Test
    void notificationGoesThroughKafkaAfterCommit() {
        String numero = ticketService.create(client, serviceId).numero();

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(notificationService.list(client.getId()))
                        .extracting(n -> n.type()).containsExactly(NotificationType.TICKET_CREATED));

        // « Votre tour approche » reçu deux fois : une seule notification
        NotificationRequestedEvent approche = new NotificationRequestedEvent(numero,
                NotificationType.TURN_APPROACHING, "Votre tour approche", "Test", LocalDateTime.now());
        kafka.send(NotificationProducer.TOPIC, numero, approche);
        kafka.send(NotificationProducer.TOPIC, numero, approche);
        // Message témoin, lu après les deux précédents (même partition)
        kafka.send(NotificationProducer.TOPIC, numero, new NotificationRequestedEvent(numero,
                NotificationType.TICKET_CALLED, "Test", "Test", LocalDateTime.now()));

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(notificationService.list(client.getId()))
                        .extracting(n -> n.type()).containsExactlyInAnyOrder(NotificationType.TICKET_CREATED,
                                NotificationType.TURN_APPROACHING, NotificationType.TICKET_CALLED));
    }

    @Test
    void rolledBackActionSendsNothing() {
        transaction.executeWithoutResult(status -> {
            ticketService.create(client, serviceId);
            status.setRollbackOnly();
        });
        String numero = ticketService.create(client, serviceId).numero();

        // Seul le ticket réellement enregistré est notifié
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(notificationService.list(client.getId()))
                        .extracting(n -> n.numeroTicket()).containsExactly(numero));
    }
}
