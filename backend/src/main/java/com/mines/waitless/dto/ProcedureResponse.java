package com.mines.waitless.dto;

import com.mines.waitless.entity.DocumentRequis;
import com.mines.waitless.entity.EtapeProcedure;
import com.mines.waitless.entity.Procedure;

import java.util.List;

public record ProcedureResponse(Integer id, String nom, String description,
                                int dureeEstimee, List<Step> etapes,
                                String serviceId, List<Document> documentsRequis) {

    public record Step(Integer id, Integer ordre, String libelle, Integer dureeEstimee) {

        static Step from(EtapeProcedure etape) {
            return new Step(etape.getIdEtape(), etape.getOrdre(),
                    etape.getLibelle(), etape.getDureeEstimee());
        }
    }

    public record Document(String nom, String description, boolean obligatoire) {
        static Document from(DocumentRequis document) {
            return new Document(document.getNom(), document.getDescription(), document.isObligatoire());
        }
    }

    public static ProcedureResponse from(Procedure procedure) {
        return new ProcedureResponse(procedure.getIdProcedure(), procedure.getNom(),
                procedure.getDescription() == null ? "" : procedure.getDescription(),
                procedure.getDureeEstimee() == null ? 0 : procedure.getDureeEstimee(),
                procedure.getEtapes().stream().map(Step::from).toList(),
                procedure.getService() == null ? null : procedure.getService().getIdService(),
                procedure.getDocumentsRequis().stream().map(Document::from).toList());
    }
}
