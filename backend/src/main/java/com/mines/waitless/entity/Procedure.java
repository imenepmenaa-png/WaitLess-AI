
package com.mines.waitless.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "procedures")
public class Procedure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idProcedure;

    @Column(nullable = false)
    private String nom;

    private String description;

    private Integer dureeEstimee;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean actif = true;

    @OneToMany(mappedBy = "procedure", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre")
    private List<EtapeProcedure> etapes = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "service_id")
    private Service service;

    @OneToMany(mappedBy = "procedure", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentRequis> documentsRequis = new ArrayList<>();

    public Procedure() {
    }

    public Integer getIdProcedure() {
        return idProcedure;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDureeEstimee() {
        return dureeEstimee;
    }

    public void setDureeEstimee(Integer dureeEstimee) {
        this.dureeEstimee = dureeEstimee;
    }

    public List<EtapeProcedure> getEtapes() {
        return etapes;
    }

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public List<DocumentRequis> getDocumentsRequis() {
        return documentsRequis;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
