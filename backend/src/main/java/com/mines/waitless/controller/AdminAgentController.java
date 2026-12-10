package com.mines.waitless.controller;

import com.mines.waitless.dto.*;
import com.mines.waitless.service.AgentAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/agents")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAgentController {

    private final AgentAdminService service;

    public AdminAgentController(AgentAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<AgentResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public AgentResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgentResponse create(@Valid @RequestBody AgentRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AgentResponse update(@PathVariable Long id, @Valid @RequestBody AgentRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        service.deactivate(id);
    }
}
