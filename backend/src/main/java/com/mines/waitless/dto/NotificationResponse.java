package com.mines.waitless.dto;

import com.mines.waitless.entity.Notification;
import com.mines.waitless.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(Long id, NotificationType type, String titre, String message,
                                   String numeroTicket, boolean lue, LocalDateTime dateCreation) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getType(), notification.getTitre(),
                notification.getMessage(),
                notification.getTicket() == null ? null : notification.getTicket().getNumero(),
                notification.isLue(), notification.getDateCreation());
    }
}
