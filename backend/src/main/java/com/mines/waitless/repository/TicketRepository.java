
package com.mines.waitless.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mines.waitless.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, String> {

    List<Ticket> findByUtilisateur_IdOrderByHeureCreationDesc(
            Long utilisateurId
    );

    long countByService_IdServiceAndStatutAndHeureCreationBefore(
            String serviceId,
            String statut,
            LocalDateTime heureCreation
    );

    Ticket findFirstByService_IdServiceAndStatutOrderByHeureCreationAsc(
            String serviceId,
            String statut
    );
}
