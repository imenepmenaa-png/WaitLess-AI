
package com.mines.waitless.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mines.waitless.entity.Ticket;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.repository.TicketRepository;

@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final TicketRepository ticketRepository;

    public QueueController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    // GET QUEUE INFORMATION FOR MY TICKET
    @GetMapping("/{numero}")
    public ResponseEntity<?> getQueueInformation(
            @PathVariable String numero,
            Authentication authentication) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        Ticket ticket = ticketRepository.findById(numero)
                .orElse(null);

        if (ticket == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Ticket not found"));
        }

        if (!ticket.getUtilisateur().getId()
                .equals(utilisateur.getId())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "You cannot access this ticket"));
        }

        String statut = ticket.getStatut();

        if ("ANNULE".equals(statut) || "TERMINE".equals(statut)) {
            return ResponseEntity.ok(Map.of(
                    "numero", ticket.getNumero(),
                    "statut", statut,
                    "position", 0,
                    "personnesDevant", 0,
                    "tempsAttenteEstimee", 0
            ));
        }

        if ("APPELE".equals(statut)) {
            return ResponseEntity.ok(Map.of(
                    "numero", ticket.getNumero(),
                    "statut", statut,
                    "position", 0,
                    "personnesDevant", 0,
                    "tempsAttenteEstimee", 0
            ));
        }

        long personnesDevant =
                ticketRepository
                        .countByService_IdServiceAndStatutAndHeureCreationBefore(
                                ticket.getService().getIdService(),
                                "EN_ATTENTE",
                                ticket.getHeureCreation()
                        );

        int dureeMoyenne =
                ticket.getService().getDureeMoyenneMinutes() == null
                        ? 0
                        : ticket.getService().getDureeMoyenneMinutes();

        long position = personnesDevant + 1;

        long tempsAttente =
                personnesDevant * dureeMoyenne;

        return ResponseEntity.ok(Map.of(
                "numero", ticket.getNumero(),
                "statut", statut,
                "position", position,
                "personnesDevant", personnesDevant,
                "tempsAttenteEstimee", tempsAttente
        ));
    }

    private Utilisateur getAuthenticatedUser(
            Authentication authentication) {

        if (authentication == null
                || !(authentication.getPrincipal()
                        instanceof Utilisateur)) {
            return null;
        }

        return (Utilisateur) authentication.getPrincipal();
    }
}
