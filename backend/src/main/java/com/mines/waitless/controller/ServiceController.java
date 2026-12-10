
package com.mines.waitless.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mines.waitless.repository.ServiceRepository;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceRepository serviceRepository;

    public ServiceController(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    // GET ALL SERVICES
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllServices() {

        List<Map<String, Object>> services =
                serviceRepository.findAll()
                        .stream()
                        .map(service -> Map.<String, Object>of(
                                "idService", service.getIdService(),
                                "nomService", service.getNomService(),
                                "description",
                                service.getDescription() == null
                                        ? "" : service.getDescription(),
                                "dureeMoyenneMinutes",
                                service.getDureeMoyenneMinutes() == null
                                        ? 0 : service.getDureeMoyenneMinutes(),
                                "priorite",
                                service.getPriorite() == null
                                        ? 0 : service.getPriorite()
                        ))
                        .toList();

        return ResponseEntity.ok(services);
    }

    // GET SERVICE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getServiceById(
            @PathVariable String id) {

        return serviceRepository.findById(id)
                .map(service -> ResponseEntity.ok(
                        Map.of(
                                "idService", service.getIdService(),
                                "nomService", service.getNomService(),
                                "description",
                                service.getDescription() == null
                                        ? "" : service.getDescription(),
                                "dureeMoyenneMinutes",
                                service.getDureeMoyenneMinutes() == null
                                        ? 0 : service.getDureeMoyenneMinutes(),
                                "priorite",
                                service.getPriorite() == null
                                        ? 0 : service.getPriorite()
                        )
                ))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Service not found")));
    }
}
