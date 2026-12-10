
package com.mines.waitless.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mines.waitless.entity.EtapeProcedure;
import com.mines.waitless.entity.Procedure;
import com.mines.waitless.repository.ProcedureRepository;

@RestController
@RequestMapping("/api/procedures")
public class ProcedureController {

    private final ProcedureRepository procedureRepository;

    public ProcedureController(ProcedureRepository procedureRepository) {
        this.procedureRepository = procedureRepository;
    }

    // GET ALL PROCEDURES WITH THEIR STEPS
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllProcedures() {

        List<Map<String, Object>> procedures =
                procedureRepository.findAll()
                        .stream()
                        .map(this::convertProcedureToMap)
                        .toList();

        return ResponseEntity.ok(procedures);
    }

    // GET ONE PROCEDURE BY ID WITH ITS STEPS
    @GetMapping("/{id}")
    public ResponseEntity<?> getProcedureById(@PathVariable Integer id) {

        return procedureRepository.findById(id)
                .map(procedure ->
                        ResponseEntity.ok(convertProcedureToMap(procedure)))
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(Map.of("message", "Procedure not found")));
    }

    // CONVERT PROCEDURE AND ITS STEPS TO JSON DATA
    private Map<String, Object> convertProcedureToMap(Procedure procedure) {

        List<Map<String, Object>> steps =
                procedure.getEtapes()
                        .stream()
                        .map(this::convertStepToMap)
                        .toList();

        return Map.of(
                "id", procedure.getIdProcedure(),
                "nom", procedure.getNom(),
                "description", procedure.getDescription() == null
                        ? "" : procedure.getDescription(),
                "dureeEstimee", procedure.getDureeEstimee() == null
                        ? 0 : procedure.getDureeEstimee(),
                "etapes", steps
        );
    }

    // CONVERT ONE STEP TO JSON DATA
    private Map<String, Object> convertStepToMap(EtapeProcedure etape) {

        return Map.of(
                "id", etape.getIdEtape(),
                "ordre", etape.getOrdre(),
                "libelle", etape.getLibelle(),
                "dureeEstimee", etape.getDureeEstimee()
        );
    }
}
