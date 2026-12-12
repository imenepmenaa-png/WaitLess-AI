package com.mines.waitless.controller;

import com.mines.waitless.dto.StatisticsResponse;
import com.mines.waitless.service.StatisticsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/statistics")
@PreAuthorize("hasRole('ADMIN')")
public class AdminStatisticsController {

    private final StatisticsService service;

    public AdminStatisticsController(StatisticsService service) {
        this.service = service;
    }

    @GetMapping
    public StatisticsResponse today() {
        return service.today();
    }
}
