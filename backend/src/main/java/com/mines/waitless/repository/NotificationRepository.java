package com.mines.waitless.repository;

import com.mines.waitless.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByDestinataire_IdOrderByDateCreationDescIdDesc(Long utilisateurId);

    boolean existsByTicketAndType(com.mines.waitless.entity.Ticket ticket,
                                  com.mines.waitless.entity.NotificationType type);
}
