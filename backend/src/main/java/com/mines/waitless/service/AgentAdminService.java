package com.mines.waitless.service;

import com.mines.waitless.dto.AgentRequest;
import com.mines.waitless.dto.AgentResponse;
import com.mines.waitless.entity.AgentGuichet;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.GuichetRepository;
import com.mines.waitless.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AgentAdminService {

    private final UtilisateurRepository utilisateurs;
    private final GuichetRepository guichets;
    private final PasswordEncoder passwordEncoder;

    public AgentAdminService(UtilisateurRepository utilisateurs, GuichetRepository guichets,
                             PasswordEncoder passwordEncoder) {
        this.utilisateurs = utilisateurs;
        this.guichets = guichets;
        this.passwordEncoder = passwordEncoder;
    }

    public List<AgentResponse> list() {
        return utilisateurs.findAgents().stream().map(this::toResponse).toList();
    }

    public AgentResponse get(Long id) {
        return toResponse(find(id));
    }

    public AgentResponse create(AgentRequest request) {
        if (request.motDePasse() == null || request.motDePasse().isBlank()) {
            throw ApiException.badRequest("Password is required");
        }
        AgentGuichet agent = new AgentGuichet();
        apply(agent, request);
        return toResponse(utilisateurs.save(agent));
    }

    public AgentResponse update(Long id, AgentRequest request) {
        AgentGuichet agent = find(id);
        apply(agent, request);
        return toResponse(agent);
    }

    // Désactivation plutôt que suppression : l'historique des transferts reste lié à l'agent
    public void deactivate(Long id) {
        disable(find(id));
    }

    private void disable(AgentGuichet agent) {
        agent.setActif(false);
        guichets.findByAgent_Id(agent.getId()).ifPresent(guichet -> guichet.setAgent(null));
    }

    private AgentGuichet find(Long id) {
        return utilisateurs.findById(id)
                .filter(AgentGuichet.class::isInstance)
                .map(AgentGuichet.class::cast)
                .orElseThrow(() -> ApiException.notFound("Agent not found"));
    }

    private void apply(AgentGuichet agent, AgentRequest request) {
        if (!request.email().equalsIgnoreCase(agent.getEmail())
                && utilisateurs.existsByEmail(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already exists");
        }
        String matricule = request.matricule() == null || request.matricule().isBlank()
                ? null : request.matricule();
        if (matricule != null && utilisateurs.matriculeUtilise(matricule, agent.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Matricule already used");
        }
        agent.setNomComplet(request.nomComplet());
        agent.setEmail(request.email());
        agent.setMatricule(matricule);
        if (request.motDePasse() != null && !request.motDePasse().isBlank()) {
            agent.setMotDePasse(passwordEncoder.encode(request.motDePasse()));
        }
        if (Boolean.TRUE.equals(request.actif())) {
            agent.setActif(true);
        } else if (Boolean.FALSE.equals(request.actif())) {
            disable(agent);
        }
    }

    private AgentResponse toResponse(AgentGuichet agent) {
        return AgentResponse.from(agent, agent.getId() == null ? null
                : guichets.findByAgent_Id(agent.getId()).orElse(null));
    }
}
