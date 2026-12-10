package com.mines.waitless.dto;

import com.mines.waitless.entity.HoraireTravail;

import java.time.LocalTime;

public record ScheduleResponse(Integer id, String jour, LocalTime heureDebut, LocalTime heureFin) {

    public static ScheduleResponse from(HoraireTravail horaire) {
        return new ScheduleResponse(horaire.getId(), horaire.getJour(),
                horaire.getHeureDebut(), horaire.getHeureFin());
    }
}
