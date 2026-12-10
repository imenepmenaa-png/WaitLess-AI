package com.mines.waitless.dto;

import com.mines.waitless.entity.DocumentRequis;
import com.mines.waitless.entity.EtapeProcedure;
import com.mines.waitless.entity.Procedure;

import java.util.Comparator;
import java.util.List;

public record AdminProcedureResponse(Integer id, String nom, String description, Integer dureeEstimee,
                                     String serviceId, boolean actif,
                                     List<Step> etapes, List<Document> documentsRequis) {

    public record Step(Integer id, Integer ordre, String libelle, Integer dureeEstimee, Integer guichetId) {

        static Step from(EtapeProcedure etape) {
            return new Step(etape.getIdEtape(), etape.getOrdre(), etape.getLibelle(), etape.getDureeEstimee(),
                    etape.getGuichet() == null ? null : etape.getGuichet().getIdGuichet());
        }
    }

    public record Document(Integer id, String nom, String description, boolean obligatoire,
                           boolean signatureRequise, boolean cachetRequis) {

        static Document from(DocumentRequis document) {
            return new Document(document.getId(), document.getNom(), document.getDescription(),
                    document.isObligatoire(), document.isSignatureRequise(), document.isCachetRequis());
        }
    }

    public static AdminProcedureResponse from(Procedure procedure) {
        return new AdminProcedureResponse(procedure.getIdProcedure(), procedure.getNom(),
                procedure.getDescription(), procedure.getDureeEstimee(),
                procedure.getService() == null ? null : procedure.getService().getIdService(),
                procedure.isActif(),
                procedure.getEtapes().stream()
                        .sorted(Comparator.comparing(EtapeProcedure::getOrdre))
                        .map(Step::from).toList(),
                procedure.getDocumentsRequis().stream().map(Document::from).toList());
    }
}
