package com.mines.waitless.controller;

import com.mines.waitless.dto.ProcedureResponse;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.ProcedureRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/procedures")
@PreAuthorize("isAuthenticated()")
public class ProcedureController {

    private final ProcedureRepository procedureRepository;

    public ProcedureController(ProcedureRepository procedureRepository) {
        this.procedureRepository = procedureRepository;
    }

    @GetMapping
    public List<ProcedureResponse> getAllProcedures() {
        return procedureRepository.findAll().stream()
                .filter(procedure -> procedure.isActif())
                .map(ProcedureResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ProcedureResponse getProcedureById(@PathVariable Integer id) {
        return procedureRepository.findById(id)
                .filter(procedure -> procedure.isActif())
                .map(ProcedureResponse::from)
                .orElseThrow(() -> ApiException.notFound("Procedure not found"));
    }
}
