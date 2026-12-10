package com.mines.waitless.dto;

import com.mines.waitless.entity.AppointmentStatus;
import com.mines.waitless.entity.RendezVous;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponse(Integer idRdv, LocalDate dateRendezVous, LocalTime heureDebut,
                                  LocalTime heureFin, AppointmentStatus statut) {

    public static AppointmentResponse from(RendezVous rdv) {
        return new AppointmentResponse(rdv.getIdRdv(), rdv.getDateRendezVous(),
                rdv.getHeureDebut(), rdv.getHeureFin(), rdv.getStatut());
    }
}
