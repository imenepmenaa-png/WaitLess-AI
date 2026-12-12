
package com.mines.waitless.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mines.waitless.entity.Guichet;
import com.mines.waitless.entity.Ticket;
import com.mines.waitless.entity.TicketStatus;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByNumero(String numero);

    List<Ticket> findByUtilisateur_IdOrderByHeureCreationDesc(
            Long utilisateurId
    );

    List<Ticket> findByGuichetAndStatutInOrderByHeureAppel(Guichet guichet, Collection<TicketStatus> statuts);

    boolean existsByGuichetAndStatutIn(Guichet guichet, Collection<TicketStatus> statuts);

    List<Ticket> findByHeureCreationGreaterThanEqualAndHeureCreationBefore(
            java.time.LocalDateTime debut, java.time.LocalDateTime fin);
}
