package com.mines.waitless.controller;

import com.mines.waitless.dto.*;
import com.mines.waitless.service.ProcedureAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/procedures")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProcedureController {

    private final ProcedureAdminService service;

    public AdminProcedureController(ProcedureAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdminProcedureResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public AdminProcedureResponse get(@PathVariable Integer id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminProcedureResponse create(@Valid @RequestBody AdminProcedureRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AdminProcedureResponse update(@PathVariable Integer id, @Valid @RequestBody AdminProcedureRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Integer id) {
        service.deactivate(id);
    }
}
