
package com.mines.waitless.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "services")
public class Service {

    @Id
    private String idService;

    @Column(nullable = false)
    private String nomService;

    private String description;

    private Integer dureeMoyenneMinutes;

    private Integer priorite;

    @Column(nullable = false)
    private boolean actif = true;

    @ManyToOne
    @JoinColumn(name = "organisation_id")
    private Organisation organisation;

    @OneToMany(mappedBy = "service")
    private List<Ticket> tickets = new ArrayList<>();

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HoraireTravail> horaires = new ArrayList<>();

    public Service() {
    }

    public String getIdService() {
        return idService;
    }

    public void setIdService(String idService) {
        this.idService = idService;
    }

    public String getNomService() {
        return nomService;
    }

    public void setNomService(String nomService) {
        this.nomService = nomService;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDureeMoyenneMinutes() {
        return dureeMoyenneMinutes;
    }

    public void setDureeMoyenneMinutes(Integer dureeMoyenneMinutes) {
        this.dureeMoyenneMinutes = dureeMoyenneMinutes;
    }

    public Integer getPriorite() {
        return priorite;
    }

    public void setPriorite(Integer priorite) {
        this.priorite = priorite;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public List<HoraireTravail> getHoraires() {
        return horaires;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public Organisation getOrganisation() {
        return organisation;
    }

    public void setOrganisation(Organisation organisation) {
        this.organisation = organisation;
    }
}
