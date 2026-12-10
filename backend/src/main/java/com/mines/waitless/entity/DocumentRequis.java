package com.mines.waitless.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "documents_requis")
public class DocumentRequis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "procedure_id", nullable = false)
    private Procedure procedure;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean obligatoire = true;

    // Vérifications visuelles attendues par DocuCheck AI
    @Column(nullable = false)
    private boolean signatureRequise;

    @Column(nullable = false)
    private boolean cachetRequis;

    public Integer getId() {
        return id;
    }

    public Procedure getProcedure() {
        return procedure;
    }

    public void setProcedure(Procedure procedure) {
        this.procedure = procedure;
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

    public boolean isObligatoire() {
        return obligatoire;
    }

    public void setObligatoire(boolean obligatoire) {
        this.obligatoire = obligatoire;
    }

    public boolean isSignatureRequise() {
        return signatureRequise;
    }

    public void setSignatureRequise(boolean signatureRequise) {
        this.signatureRequise = signatureRequise;
    }

    public boolean isCachetRequis() {
        return cachetRequis;
    }

    public void setCachetRequis(boolean cachetRequis) {
        this.cachetRequis = cachetRequis;
    }
}
