package com.mines.waitless.service;

import com.mines.waitless.dto.NotificationResponse;
import com.mines.waitless.entity.Notification;
import com.mines.waitless.entity.NotificationType;
import com.mines.waitless.entity.Ticket;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    // Enregistre une notification pour le propriétaire du ticket (appelée par NotificationConsumer)
    public void notifier(Ticket ticket, NotificationType type, String titre, String message,
                         LocalDateTime dateCreation) {
        Notification notification = new Notification();
        notification.setDestinataire(ticket.getUtilisateur());
        notification.setTicket(ticket);
        notification.setType(type);
        notification.setTitre(titre);
        notification.setMessage(message);
        notification.setDateCreation(dateCreation);
        notifications.save(notification);
    }

    public boolean dejaNotifie(Ticket ticket, NotificationType type) {
        return notifications.existsByTicketAndType(ticket, type);
    }

    public List<NotificationResponse> list(Long utilisateurId) {
        return notifications.findByDestinataire_IdOrderByDateCreationDescIdDesc(utilisateurId)
                .stream().map(NotificationResponse::from).toList();
    }

    // La notification d'un autre utilisateur est traitée comme inexistante
    public NotificationResponse markAsRead(Long id, Long utilisateurId) {
        Notification notification = notifications.findById(id)
                .filter(found -> found.getDestinataire().getId().equals(utilisateurId))
                .orElseThrow(() -> ApiException.notFound("Notification not found"));
        notification.setLue(true);
        return NotificationResponse.from(notification);
    }
}
