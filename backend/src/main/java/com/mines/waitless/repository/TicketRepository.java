
package com.mines.waitless.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mines.waitless.entity.Ticket;
import com.mines.waitless.entity.TicketStatus;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByNumero(String numero);


    List<Ticket> findByUtilisateur_IdOrderByHeureCreationDesc(
            Long utilisateurId
    );

    long countByService_IdServiceAndStatutAndHeureCreationBefore(
            String serviceId,
            TicketStatus statut,
            LocalDateTime heureCreation
    );

    Ticket findFirstByService_IdServiceAndStatutOrderByHeureCreationAsc(
            String serviceId,
            TicketStatus statut
    );
}
