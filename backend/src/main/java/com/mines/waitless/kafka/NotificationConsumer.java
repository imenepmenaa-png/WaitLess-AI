package com.mines.waitless.kafka;

import com.mines.waitless.entity.NotificationType;
import com.mines.waitless.entity.Ticket;
import com.mines.waitless.repository.TicketRepository;
import com.mines.waitless.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class NotificationConsumer {

    private final TicketRepository tickets;
    private final NotificationService notifications;

    public NotificationConsumer(TicketRepository tickets, NotificationService notifications) {
        this.tickets = tickets;
        this.notifications = notifications;
    }

    @KafkaListener(topics = NotificationProducer.TOPIC)
    @Transactional
    public void recevoir(NotificationRequestedEvent event) {
        Ticket ticket = tickets.findByNumero(event.numeroTicket()).orElse(null);
        if (ticket == null) {
            return;
        }
        // « Votre tour approche » une seule fois : deux messages ont pu partir avant
        // que le premier soit enregistré
        if (event.type() == NotificationType.TURN_APPROACHING
                && notifications.dejaNotifie(ticket, event.type())) {
            return;
        }
        notifications.notifier(ticket, event.type(), event.titre(), event.message(), event.dateCreation());
    }
}
