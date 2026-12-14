package com.mines.waitless.controller;

import com.mines.waitless.dto.AssistantRequest;
import com.mines.waitless.dto.AssistantResponse;
import com.mines.waitless.service.AssistantService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
@PreAuthorize("hasRole('CLIENT')")
public class AssistantController {

    private final AssistantService service;

    public AssistantController(AssistantService service) {
        this.service = service;
    }

    @PostMapping
    public AssistantResponse demander(@Valid @RequestBody AssistantRequest request) {
        return service.repondre(request.texte());
    }
}
