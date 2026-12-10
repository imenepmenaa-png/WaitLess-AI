
package com.mines.waitless.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "etapes_procedure")
public class EtapeProcedure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEtape;

    private Integer ordre;

    private String libelle;

    private Integer dureeEstimee;

    @ManyToOne
    @JoinColumn(name = "procedure_id", nullable = false)
    private Procedure procedure;

    // Guichet cible de l'étape (facultatif)
    @ManyToOne
    @JoinColumn(name = "guichet_id")
    private Guichet guichet;

    public EtapeProcedure() {
    }

    public Integer getIdEtape() {
        return idEtape;
    }

    public Integer getOrdre() {
        return ordre;
    }

    public void setOrdre(Integer ordre) {
        this.ordre = ordre;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public Integer getDureeEstimee() {
        return dureeEstimee;
    }

    public void setDureeEstimee(Integer dureeEstimee) {
        this.dureeEstimee = dureeEstimee;
    }

    public Procedure getProcedure() {
        return procedure;
    }

    public void setProcedure(Procedure procedure) {
        this.procedure = procedure;
    }

    public Guichet getGuichet() {
        return guichet;
    }

    public void setGuichet(Guichet guichet) {
        this.guichet = guichet;
    }
}
