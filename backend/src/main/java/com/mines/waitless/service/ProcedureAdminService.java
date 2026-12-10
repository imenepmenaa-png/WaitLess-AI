package com.mines.waitless.service;

import com.mines.waitless.dto.AdminProcedureRequest;
import com.mines.waitless.dto.AdminProcedureResponse;
import com.mines.waitless.entity.DocumentRequis;
import com.mines.waitless.entity.EtapeProcedure;
import com.mines.waitless.entity.Procedure;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.GuichetRepository;
import com.mines.waitless.repository.ProcedureRepository;
import com.mines.waitless.repository.ServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProcedureAdminService {

    private final ProcedureRepository procedures;
    private final ServiceRepository services;
    private final GuichetRepository guichets;

    public ProcedureAdminService(ProcedureRepository procedures, ServiceRepository services,
                                 GuichetRepository guichets) {
        this.procedures = procedures;
        this.services = services;
        this.guichets = guichets;
    }

    public List<AdminProcedureResponse> list() {
        return procedures.findAll().stream().map(AdminProcedureResponse::from).toList();
    }

    public AdminProcedureResponse get(Integer id) {
        return AdminProcedureResponse.from(find(id));
    }

    public AdminProcedureResponse create(AdminProcedureRequest request) {
        Procedure procedure = new Procedure();
        apply(procedure, request);
        return AdminProcedureResponse.from(procedures.saveAndFlush(procedure));
    }

    public AdminProcedureResponse update(Integer id, AdminProcedureRequest request) {
        Procedure procedure = find(id);
        apply(procedure, request);
        procedures.flush(); // attribue les ids des nouveaux éléments, signale les suppressions interdites
        return AdminProcedureResponse.from(procedure);
    }

    public void deactivate(Integer id) {
        find(id).setActif(false);
    }

    private Procedure find(Integer id) {
        return procedures.findById(id).orElseThrow(() -> ApiException.notFound("Procedure not found"));
    }

    private void apply(Procedure procedure, AdminProcedureRequest request) {
        procedure.setNom(request.nom());
        procedure.setDescription(request.description());
        procedure.setDureeEstimee(request.dureeEstimee());
        procedure.setService(services.findById(request.serviceId())
                .orElseThrow(() -> ApiException.notFound("Service not found")));
        if (request.actif() != null) {
            procedure.setActif(request.actif());
        }
        applySteps(procedure, request.etapes() == null ? List.of() : request.etapes());
        applyDocuments(procedure, request.documentsRequis() == null ? List.of() : request.documentsRequis());
    }

    private void applySteps(Procedure procedure, List<AdminProcedureRequest.Step> requested) {
        Map<Integer, EtapeProcedure> existing = procedure.getEtapes().stream()
                .collect(Collectors.toMap(EtapeProcedure::getIdEtape, Function.identity()));
        List<EtapeProcedure> result = new ArrayList<>();
        for (AdminProcedureRequest.Step item : requested) {
            EtapeProcedure etape;
            if (item.id() == null) {
                etape = new EtapeProcedure();
                etape.setProcedure(procedure);
            } else {
                etape = existing.remove(item.id());
                if (etape == null) {
                    throw ApiException.badRequest("Unknown or repeated step ID");
                }
            }
            etape.setOrdre(result.size() + 1);
            etape.setLibelle(item.libelle());
            etape.setDureeEstimee(item.dureeEstimee());
            etape.setGuichet(item.guichetId() == null ? null
                    : guichets.findById(item.guichetId())
                            .orElseThrow(() -> ApiException.notFound("Counter not found")));
            result.add(etape);
        }
        procedure.getEtapes().removeAll(existing.values());
        result.stream().filter(etape -> etape.getIdEtape() == null).forEach(procedure.getEtapes()::add);
    }

    private void applyDocuments(Procedure procedure, List<AdminProcedureRequest.Document> requested) {
        Map<Integer, DocumentRequis> existing = procedure.getDocumentsRequis().stream()
                .collect(Collectors.toMap(DocumentRequis::getId, Function.identity()));
        List<DocumentRequis> added = new ArrayList<>();
        for (AdminProcedureRequest.Document item : requested) {
            DocumentRequis document;
            if (item.id() == null) {
                document = new DocumentRequis();
                document.setProcedure(procedure);
                added.add(document);
            } else {
                document = existing.remove(item.id());
                if (document == null) {
                    throw ApiException.badRequest("Unknown or repeated document ID");
                }
            }
            document.setNom(item.nom());
            document.setDescription(item.description());
            document.setObligatoire(item.obligatoire() == null || item.obligatoire());
            document.setSignatureRequise(Boolean.TRUE.equals(item.signatureRequise()));
            document.setCachetRequis(Boolean.TRUE.equals(item.cachetRequis()));
        }
        procedure.getDocumentsRequis().removeAll(existing.values());
        procedure.getDocumentsRequis().addAll(added);
    }
}
