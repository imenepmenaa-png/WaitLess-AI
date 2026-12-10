package com.mines.waitless.service;

import com.mines.waitless.dto.AdminScheduleResponse;
import com.mines.waitless.dto.ScheduleRequest;
import com.mines.waitless.entity.HoraireTravail;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.HoraireTravailRepository;
import com.mines.waitless.repository.ServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class ScheduleAdminService {

    private final HoraireTravailRepository horaires;
    private final ServiceRepository services;

    public ScheduleAdminService(HoraireTravailRepository horaires, ServiceRepository services) {
        this.horaires = horaires;
        this.services = services;
    }

    public List<AdminScheduleResponse> list(String serviceId) {
        List<HoraireTravail> found = serviceId == null
                ? horaires.findAll() : horaires.findByService_IdService(serviceId);
        return found.stream().map(AdminScheduleResponse::from).toList();
    }

    public AdminScheduleResponse create(ScheduleRequest request) {
        HoraireTravail horaire = new HoraireTravail();
        apply(horaire, request);
        return AdminScheduleResponse.from(horaires.save(horaire));
    }

    public AdminScheduleResponse update(Integer id, ScheduleRequest request) {
        HoraireTravail horaire = find(id);
        apply(horaire, request);
        return AdminScheduleResponse.from(horaire);
    }

    public void delete(Integer id) {
        horaires.delete(find(id));
    }

    private HoraireTravail find(Integer id) {
        return horaires.findById(id).orElseThrow(() -> ApiException.notFound("Schedule not found"));
    }

    private void apply(HoraireTravail horaire, ScheduleRequest request) {
        if (!request.heureDebut().isBefore(request.heureFin())) {
            throw ApiException.badRequest("End time must be after start time");
        }
        String jour = request.jour().name();
        // Vérifié avant toute modification de l'entité
        boolean overlap = horaires.findByService_IdService(request.serviceId()).stream()
                .anyMatch(other -> !Objects.equals(other.getId(), horaire.getId())
                        && jour.equals(other.getJour())
                        && request.heureDebut().isBefore(other.getHeureFin())
                        && other.getHeureDebut().isBefore(request.heureFin()));
        if (overlap) {
            throw new ApiException(HttpStatus.CONFLICT, "Schedule overlaps an existing one");
        }
        horaire.setService(services.findById(request.serviceId())
                .orElseThrow(() -> ApiException.notFound("Service not found")));
        horaire.setJour(jour);
        horaire.setHeureDebut(request.heureDebut());
        horaire.setHeureFin(request.heureFin());
    }
}
