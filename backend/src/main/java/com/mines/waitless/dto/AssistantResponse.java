package com.mines.waitless.dto;

import com.mines.waitless.entity.Procedure;

import java.util.List;

// source : "IA" ou "recherche simple". Sans démarche trouvée, procedure est nul et message est rempli.
public record AssistantResponse(String source, String message, Demarche procedure) {

    public record Demarche(Integer id, String nom, String service,
                           List<ProcedureResponse.Step> etapes,
                           List<ProcedureResponse.Document> documentsRequis) {
    }

    public static AssistantResponse trouvee(String source, Procedure procedure) {
        ProcedureResponse details = ProcedureResponse.from(procedure);
        String service = procedure.getService() == null ? null : procedure.getService().getNomService();
        return new AssistantResponse(source, null, new Demarche(details.id(), details.nom(),
                service, details.etapes(), details.documentsRequis()));
    }

    public static AssistantResponse aucune(String source) {
        return new AssistantResponse(source, "Aucune démarche trouvée, reformulez votre demande", null);
    }
}
