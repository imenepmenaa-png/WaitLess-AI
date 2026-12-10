package com.mines.waitless.dto;

import com.mines.waitless.entity.HoraireTravail;

import java.time.LocalTime;

public record AdminScheduleResponse(Integer id, String serviceId, String jour,
                                    LocalTime heureDebut, LocalTime heureFin) {

    public static AdminScheduleResponse from(HoraireTravail horaire) {
        return new AdminScheduleResponse(horaire.getId(), horaire.getService().getIdService(),
                horaire.getJour(), horaire.getHeureDebut(), horaire.getHeureFin());
    }
}
