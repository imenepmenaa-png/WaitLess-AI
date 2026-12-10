
package com.mines.waitless.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mines.waitless.entity.HoraireTravail;
import com.mines.waitless.repository.HoraireTravailRepository;

@RestController
@RequestMapping("/api/schedules")
public class HoraireTravailController {

    private final HoraireTravailRepository horaireTravailRepository;

    public HoraireTravailController(
            HoraireTravailRepository horaireTravailRepository) {
        this.horaireTravailRepository = horaireTravailRepository;
    }

    @GetMapping("/service/{idService}")
    public ResponseEntity<?> getSchedulesByService(
            @PathVariable String idService) {

        List<HoraireTravail> horaires =
                horaireTravailRepository.findByService_IdService(idService);

        if (horaires.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No schedules found for this service"));
        }

        List<Map<String, Object>> result = horaires.stream().map(horaire -> {
            Map<String, Object> schedule = new HashMap<>();

            schedule.put("id", horaire.getId());
            schedule.put("jour", horaire.getJour());
            schedule.put("heureDebut", horaire.getHeureDebut());
            schedule.put("heureFin", horaire.getHeureFin());

            return schedule;
        }).toList();

        return ResponseEntity.ok(result);
    }
}
