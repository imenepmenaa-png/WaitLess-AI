package com.mines.waitless;

import com.mines.waitless.entity.Ticket;
import com.mines.waitless.kafka.NotificationConsumer;
import com.mines.waitless.kafka.NotificationProducer;
import com.mines.waitless.kafka.NotificationRequestedEvent;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

// Les tests annulés en fin de transaction ne font jamais de commit, donc rien ne part dans Kafka.
// Ici le faux producer appelle directement le consumer, dans la transaction du test.
final class SynchronousNotifications {

    private SynchronousNotifications() {
    }

    static void brancher(NotificationProducer producer, NotificationConsumer consumer) {
        doAnswer(appel -> {
            Ticket ticket = appel.getArgument(0);
            consumer.recevoir(new NotificationRequestedEvent(ticket.getNumero(), appel.getArgument(1),
                    appel.getArgument(2), appel.getArgument(3), LocalDateTime.now()));
            return null;
        }).when(producer).envoyer(any(), any(), any(), any());
    }
}
