package com.mines.waitless.controller;

import com.mines.waitless.dto.ParcoursResponse;
import com.mines.waitless.dto.QueueResponse;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.service.TicketService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/queue")
@PreAuthorize("hasRole('CLIENT')")
public class QueueController {

    private final TicketService service;

    public QueueController(TicketService service) {
        this.service = service;
    }

    @GetMapping("/{numero}")
    public QueueResponse getQueueInformation(
            @PathVariable String numero,
            @AuthenticationPrincipal Utilisateur utilisateur) {
        return service.queueInformation(utilisateur, numero);
    }

    @GetMapping("/{numero}/parcours")
    public List<ParcoursResponse> getParcours(
            @PathVariable String numero,
            @AuthenticationPrincipal Utilisateur utilisateur) {
        return service.parcours(utilisateur, numero);
    }
}
