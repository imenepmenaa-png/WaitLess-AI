
package com.mines.waitless.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    private String numero;

    private String statut;

    private LocalDateTime heureCreation;

    private LocalDateTime heureAppel;

    private LocalDateTime heureFin;

    private Integer tempsAttenteEstimee;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;
@ManyToOne
@JoinColumn(name = "guichet_id")
private Guichet guichet;
    @OneToMany
    @JoinTable(
        name = "ticket_procedures",
        joinColumns = @JoinColumn(name = "ticket_numero"),
        inverseJoinColumns = @JoinColumn(name = "procedure_id")
    )
    private List<Procedure> procedures = new ArrayList<>();

    public Ticket() {
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public LocalDateTime getHeureCreation() {
        return heureCreation;
    }

    public void setHeureCreation(LocalDateTime heureCreation) {
        this.heureCreation = heureCreation;
    }

    public LocalDateTime getHeureAppel() {
        return heureAppel;
    }

    public void setHeureAppel(LocalDateTime heureAppel) {
        this.heureAppel = heureAppel;
    }

    public LocalDateTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalDateTime heureFin) {
        this.heureFin = heureFin;
    }

    public Integer getTempsAttenteEstimee() {
        return tempsAttenteEstimee;
    }

    public void setTempsAttenteEstimee(Integer tempsAttenteEstimee) {
        this.tempsAttenteEstimee = tempsAttenteEstimee;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public List<Procedure> getProcedures() {
        return procedures;
    }

    public void setProcedures(List<Procedure> procedures) {
        this.procedures = procedures;
    }
    public Guichet getGuichet() {
    return guichet;
}

public void setGuichet(Guichet guichet) {
    this.guichet = guichet;
}
}
