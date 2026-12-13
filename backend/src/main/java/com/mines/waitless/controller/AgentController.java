package com.mines.waitless.controller;

import com.mines.waitless.dto.*;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent")
@PreAuthorize("hasRole('AGENT')")
public class AgentController {

    private final TicketService service;

    public AgentController(TicketService service) {
        this.service = service;
    }

    @GetMapping("/queue")
    public AgentQueueResponse queue(@AuthenticationPrincipal Utilisateur agent) {
        return service.queue(agent);
    }

    @PostMapping("/next")
    public TicketCalledResponse callNext(@AuthenticationPrincipal Utilisateur agent) {
        return service.callNext(agent);
    }

    @PutMapping("/tickets/{numero}/start")
    public TicketStatusResponse start(@AuthenticationPrincipal Utilisateur agent, @PathVariable String numero) {
        return service.start(agent, numero);
    }

    @PutMapping("/tickets/{numero}/hold")
    public TicketStatusResponse hold(@AuthenticationPrincipal Utilisateur agent, @PathVariable String numero) {
        return service.hold(agent, numero);
    }

    @PutMapping("/tickets/{numero}/resume")
    public TicketStatusResponse resume(@AuthenticationPrincipal Utilisateur agent, @PathVariable String numero) {
        return service.resume(agent, numero);
    }

    @PutMapping("/tickets/{numero}/complete")
    public TicketStatusResponse complete(@AuthenticationPrincipal Utilisateur agent, @PathVariable String numero) {
        return service.complete(agent, numero);
    }

    @PutMapping("/tickets/{numero}/missed")
    public TicketStatusResponse missed(@AuthenticationPrincipal Utilisateur agent, @PathVariable String numero) {
        return service.missed(agent, numero);
    }

    @PutMapping("/tickets/{numero}/transfer")
    public TicketTransferResponse transfer(
            @AuthenticationPrincipal Utilisateur agent,
            @PathVariable String numero,
            @Valid @RequestBody TransferTicketRequest request) {
        return service.transfer(agent, numero, request);
    }

    @GetMapping("/transfers")
    public TransferHistoryResponse transfers(@AuthenticationPrincipal Utilisateur agent) {
        return service.transferHistory(agent);
    }

    @GetMapping("/guichet")
    public CounterSummaryResponse counter(@AuthenticationPrincipal Utilisateur agent) {
        return service.counter(agent);
    }

    @GetMapping("/guichets")
    public List<CounterSummaryResponse> destinations(@AuthenticationPrincipal Utilisateur agent) {
        return service.transferDestinations(agent);
    }
}
