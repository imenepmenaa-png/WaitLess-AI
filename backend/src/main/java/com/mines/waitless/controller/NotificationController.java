package com.mines.waitless.controller;

import com.mines.waitless.dto.NotificationResponse;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.service.NotificationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasRole('CLIENT')")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<NotificationResponse> list(@AuthenticationPrincipal Utilisateur utilisateur) {
        return service.list(utilisateur.getId());
    }

    @PutMapping("/{id}/read")
    public NotificationResponse markAsRead(@PathVariable Long id,
                                           @AuthenticationPrincipal Utilisateur utilisateur) {
        return service.markAsRead(id, utilisateur.getId());
    }
}
