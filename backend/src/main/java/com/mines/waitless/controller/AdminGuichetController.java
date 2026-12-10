package com.mines.waitless.controller;

import com.mines.waitless.dto.*;
import com.mines.waitless.service.GuichetAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/guichets")
@PreAuthorize("hasRole('ADMIN')")
public class AdminGuichetController {

    private final GuichetAdminService service;

    public AdminGuichetController(GuichetAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<GuichetResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public GuichetResponse get(@PathVariable Integer id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GuichetResponse create(@Valid @RequestBody AdminGuichetRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public GuichetResponse update(@PathVariable Integer id, @Valid @RequestBody AdminGuichetRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Integer id) {
        service.deactivate(id);
    }

    @PutMapping("/{id}/agent")
    public GuichetResponse assignAgent(@PathVariable Integer id, @Valid @RequestBody AssignAgentRequest request) {
        return service.assignAgent(id, request.agentId());
    }

    @DeleteMapping("/{id}/agent")
    public GuichetResponse unassignAgent(@PathVariable Integer id) {
        return service.unassignAgent(id);
    }
}
