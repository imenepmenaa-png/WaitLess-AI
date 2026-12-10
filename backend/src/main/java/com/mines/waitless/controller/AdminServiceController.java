package com.mines.waitless.controller;

import com.mines.waitless.dto.*;
import com.mines.waitless.service.ServiceAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/services")
@PreAuthorize("hasRole('ADMIN')")
public class AdminServiceController {

    private final ServiceAdminService service;

    public AdminServiceController(ServiceAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdminServiceResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public AdminServiceResponse get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminServiceResponse create(@Valid @RequestBody AdminServiceRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AdminServiceResponse update(@PathVariable String id, @Valid @RequestBody AdminServiceRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable String id) {
        service.deactivate(id);
    }
}
