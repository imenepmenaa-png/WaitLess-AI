package com.mines.waitless.kafka;

import com.mines.waitless.entity.NotificationType;
import com.mines.waitless.entity.Ticket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;

@Component
public class NotificationProducer {

    public static final String TOPIC = "notifications";
    private static final Logger log = LoggerFactory.getLogger(NotificationProducer.class);

    private final KafkaTemplate<String, NotificationRequestedEvent> kafka;

    public NotificationProducer(KafkaTemplate<String, NotificationRequestedEvent> kafka) {
        this.kafka = kafka;
    }

    // À appeler dans une transaction : l'envoi attend le commit, pour que le consumer
    // trouve le ticket en base et qu'une action annulée ne notifie personne
    public void envoyer(Ticket ticket, NotificationType type, String titre, String message) {
        NotificationRequestedEvent event = new NotificationRequestedEvent(
                ticket.getNumero(), type, titre, message, LocalDateTime.now());
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                publier(event);
            }
        });
    }

    // Le ticket est déjà enregistré : une panne de Kafka ne doit pas faire échouer la requête
    private void publier(NotificationRequestedEvent event) {
        try {
            // Clé = numéro du ticket : les messages d'un même ticket restent dans l'ordre
            kafka.send(TOPIC, event.numeroTicket(), event).whenComplete((resultat, erreur) -> {
                if (erreur != null) {
                    signalerEchec(event, erreur);
                }
            });
        } catch (RuntimeException erreur) {
            signalerEchec(event, erreur);
        }
    }

    private void signalerEchec(NotificationRequestedEvent event, Throwable erreur) {
        log.error("Notification {} non envoyée pour le ticket {}", event.type(), event.numeroTicket(), erreur);
    }
}
