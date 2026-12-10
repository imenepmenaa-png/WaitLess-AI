package com.mines.waitless.service;

import com.mines.waitless.dto.AdminGuichetRequest;
import com.mines.waitless.dto.GuichetResponse;
import com.mines.waitless.entity.AgentGuichet;
import com.mines.waitless.entity.Guichet;
import com.mines.waitless.entity.GuichetStatus;
import com.mines.waitless.entity.Organisation;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.GuichetRepository;
import com.mines.waitless.repository.OrganisationRepository;
import com.mines.waitless.repository.ServiceRepository;
import com.mines.waitless.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class GuichetAdminService {

    private final GuichetRepository guichets;
    private final OrganisationRepository organisations;
    private final ServiceRepository services;
    private final UtilisateurRepository utilisateurs;

    public GuichetAdminService(GuichetRepository guichets, OrganisationRepository organisations,
                               ServiceRepository services, UtilisateurRepository utilisateurs) {
        this.guichets = guichets;
        this.organisations = organisations;
        this.services = services;
        this.utilisateurs = utilisateurs;
    }

    public List<GuichetResponse> list() {
        return guichets.findAll().stream().map(GuichetResponse::from).toList();
    }

    public GuichetResponse get(Integer id) {
        return GuichetResponse.from(find(id));
    }

    public GuichetResponse create(AdminGuichetRequest request) {
        Guichet guichet = new Guichet();
        guichet.setStatut(GuichetStatus.CLOSED);
        apply(guichet, request);
        return GuichetResponse.from(guichets.save(guichet));
    }

    public GuichetResponse update(Integer id, AdminGuichetRequest request) {
        Guichet guichet = find(id);
        apply(guichet, request);
        return GuichetResponse.from(guichet);
    }

    public void deactivate(Integer id) {
        disable(find(id));
    }

    public GuichetResponse assignAgent(Integer id, Long agentId) {
        Guichet guichet = find(id);
        if (!guichet.isActif()) {
            throw ApiException.badRequest("Counter is disabled");
        }
        AgentGuichet agent = utilisateurs.findById(agentId)
                .filter(AgentGuichet.class::isInstance)
                .map(AgentGuichet.class::cast)
                .orElseThrow(() -> ApiException.notFound("Agent not found"));
        if (!agent.isActif()) {
            throw ApiException.badRequest("Agent account is disabled");
        }
        guichets.findByAgent_Id(agentId)
                .filter(other -> !other.getIdGuichet().equals(id))
                .ifPresent(other -> {
                    throw new ApiException(HttpStatus.CONFLICT, "Agent is already assigned to another counter");
                });
        guichet.setAgent(agent);
        return GuichetResponse.from(guichet);
    }

    public GuichetResponse unassignAgent(Integer id) {
        Guichet guichet = find(id);
        guichet.setAgent(null);
        return GuichetResponse.from(guichet);
    }

    private Guichet find(Integer id) {
        return guichets.findById(id).orElseThrow(() -> ApiException.notFound("Counter not found"));
    }

    // Un guichet désactivé est fermé et libère son agent
    private void disable(Guichet guichet) {
        guichet.setActif(false);
        guichet.setStatut(GuichetStatus.CLOSED);
        guichet.setAgent(null);
    }

    private void apply(Guichet guichet, AdminGuichetRequest request) {
        Organisation organisation = organisations.findById(request.organisationId())
                .orElseThrow(() -> ApiException.notFound("Organisation not found"));
        if (guichets.numeroUtilise(organisation.getIdOrganisation(), request.numero(), guichet.getIdGuichet())) {
            throw new ApiException(HttpStatus.CONFLICT, "Counter number already used in this organisation");
        }
        guichet.setNumero(request.numero());
        guichet.setOrganisation(organisation);
        if (request.statut() != null) {
            guichet.setStatut(request.statut());
        }
        if (request.serviceIds() != null) {
            setServices(guichet, request.serviceIds(), organisation);
        }
        if (Boolean.TRUE.equals(request.actif())) {
            guichet.setActif(true);
        } else if (Boolean.FALSE.equals(request.actif())) {
            disable(guichet);
        }
    }

    private void setServices(Guichet guichet, Set<String> ids, Organisation organisation) {
        List<com.mines.waitless.entity.Service> found = services.findAllById(ids);
        if (found.size() != ids.size()) {
            throw ApiException.notFound("Service not found");
        }
        boolean foreign = found.stream().anyMatch(service -> service.getOrganisation() != null
                && !service.getOrganisation().getIdOrganisation().equals(organisation.getIdOrganisation()));
        if (foreign) {
            throw ApiException.badRequest("Service belongs to another organisation");
        }
        guichet.getServices().clear();
        guichet.getServices().addAll(found);
    }
}
