package com.mines.waitless.kafka;

import com.mines.waitless.entity.NotificationType;

import java.time.LocalDateTime;

// Message envoyé dans Kafka (en JSON) : « il faut créer cette notification »
public record NotificationRequestedEvent(String numeroTicket, NotificationType type, String titre,
                                         String message, LocalDateTime dateCreation) {
}
