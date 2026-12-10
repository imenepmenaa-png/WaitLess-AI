package com.mines.waitless.dto;

import com.mines.waitless.entity.AgentGuichet;
import com.mines.waitless.entity.Guichet;

public record AgentResponse(Long id, String nomComplet, String email, String matricule,
                            boolean actif, Integer guichetId) {

    public static AgentResponse from(AgentGuichet agent, Guichet guichet) {
        return new AgentResponse(agent.getId(), agent.getNomComplet(), agent.getEmail(),
                agent.getMatricule(), agent.isActif(),
                guichet == null ? null : guichet.getIdGuichet());
    }
}
