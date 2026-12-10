package com.mines.waitless.controller;

import com.mines.waitless.dto.*;
import com.mines.waitless.service.ScheduleAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/schedules")
@PreAuthorize("hasRole('ADMIN')")
public class AdminScheduleController {

    private final ScheduleAdminService service;

    public AdminScheduleController(ScheduleAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdminScheduleResponse> list(@RequestParam(required = false) String serviceId) {
        return service.list(serviceId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminScheduleResponse create(@Valid @RequestBody ScheduleRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AdminScheduleResponse update(@PathVariable Integer id, @Valid @RequestBody ScheduleRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
