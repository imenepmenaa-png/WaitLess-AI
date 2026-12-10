package com.mines.waitless.dto;

import com.mines.waitless.entity.EtapeProcedure;
import com.mines.waitless.entity.Procedure;

import java.util.List;

public record ProcedureResponse(Integer id, String nom, String description,
                                int dureeEstimee, List<Step> etapes) {

    public record Step(Integer id, Integer ordre, String libelle, Integer dureeEstimee) {

        static Step from(EtapeProcedure etape) {
            return new Step(etape.getIdEtape(), etape.getOrdre(),
                    etape.getLibelle(), etape.getDureeEstimee());
        }
    }

    public static ProcedureResponse from(Procedure procedure) {
        return new ProcedureResponse(procedure.getIdProcedure(), procedure.getNom(),
                procedure.getDescription() == null ? "" : procedure.getDescription(),
                procedure.getDureeEstimee() == null ? 0 : procedure.getDureeEstimee(),
                procedure.getEtapes().stream().map(Step::from).toList());
    }
}
