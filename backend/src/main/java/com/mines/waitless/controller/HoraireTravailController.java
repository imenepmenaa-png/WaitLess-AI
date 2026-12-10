package com.mines.waitless.controller;

import com.mines.waitless.dto.ScheduleResponse;
import com.mines.waitless.entity.HoraireTravail;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.HoraireTravailRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@PreAuthorize("isAuthenticated()")
public class HoraireTravailController {

    private final HoraireTravailRepository horaireTravailRepository;

    public HoraireTravailController(HoraireTravailRepository horaireTravailRepository) {
        this.horaireTravailRepository = horaireTravailRepository;
    }

    @GetMapping("/service/{idService}")
    public List<ScheduleResponse> getSchedulesByService(@PathVariable String idService) {
        List<HoraireTravail> horaires =
                horaireTravailRepository.findByService_IdService(idService);

        if (horaires.isEmpty()) {
            throw ApiException.notFound("No schedules found for this service");
        }

        return horaires.stream().map(ScheduleResponse::from).toList();
    }
}
