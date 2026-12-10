package com.mines.waitless.service;

import com.mines.waitless.dto.AdminServiceRequest;
import com.mines.waitless.dto.AdminServiceResponse;
import com.mines.waitless.entity.Service;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.OrganisationRepository;
import com.mines.waitless.repository.ServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@org.springframework.stereotype.Service
@Transactional
public class ServiceAdminService {

    private final ServiceRepository services;
    private final OrganisationRepository organisations;

    public ServiceAdminService(ServiceRepository services, OrganisationRepository organisations) {
        this.services = services;
        this.organisations = organisations;
    }

    public List<AdminServiceResponse> list() {
        return services.findAll().stream().map(AdminServiceResponse::from).toList();
    }

    public AdminServiceResponse get(String id) {
        return AdminServiceResponse.from(find(id));
    }

    public AdminServiceResponse create(AdminServiceRequest request) {
        String id = request.idService() == null ? UUID.randomUUID().toString() : request.idService();
        // Sans ce contrôle, save() écraserait le service existant
        if (services.existsById(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Service ID already exists");
        }
        Service service = new Service();
        service.setIdService(id);
        apply(service, request);
        return AdminServiceResponse.from(services.save(service));
    }

    public AdminServiceResponse update(String id, AdminServiceRequest request) {
        Service service = find(id);
        apply(service, request);
        return AdminServiceResponse.from(service);
    }

    // Désactivation : les tickets existants restent rattachés au service
    public void deactivate(String id) {
        find(id).setActif(false);
    }

    private Service find(String id) {
        return services.findById(id).orElseThrow(() -> ApiException.notFound("Service not found"));
    }

    private void apply(Service service, AdminServiceRequest request) {
        service.setNomService(request.nomService());
        service.setDescription(request.description());
        service.setDureeMoyenneMinutes(request.dureeMoyenneMinutes());
        service.setPriorite(request.priorite());
        service.setOrganisation(request.organisationId() == null ? null
                : organisations.findById(request.organisationId())
                        .orElseThrow(() -> ApiException.notFound("Organisation not found")));
        if (request.actif() != null) {
            service.setActif(request.actif());
        }
    }
}
