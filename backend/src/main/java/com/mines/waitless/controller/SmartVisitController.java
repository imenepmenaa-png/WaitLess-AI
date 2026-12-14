package com.mines.waitless.controller;

import com.mines.waitless.dto.SmartVisitResponse;
import com.mines.waitless.service.SmartVisitService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/smart-visit")
@PreAuthorize("hasRole('CLIENT')")
public class SmartVisitController {

    private final SmartVisitService service;

    public SmartVisitController(SmartVisitService service) {
        this.service = service;
    }

    @GetMapping("/{serviceId}")
    public SmartVisitResponse analyse(@PathVariable String serviceId) {
        return service.analyser(serviceId);
    }
}
