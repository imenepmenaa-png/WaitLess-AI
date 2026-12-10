package com.mines.waitless.controller;

import com.mines.waitless.dto.ServiceResponse;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.ServiceRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@PreAuthorize("isAuthenticated()")
public class ServiceController {

    private final ServiceRepository serviceRepository;

    public ServiceController(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    @GetMapping
    public List<ServiceResponse> getAllServices() {
        return serviceRepository.findAll().stream()
                .filter(service -> service.isActif())
                .map(ServiceResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ServiceResponse getServiceById(@PathVariable String id) {
        return serviceRepository.findById(id)
                .filter(service -> service.isActif())
                .map(ServiceResponse::from)
                .orElseThrow(() -> ApiException.notFound("Service not found"));
    }
}
