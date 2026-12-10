package com.mines.waitless.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Passage d'un ticket à un guichet. Les heures servent aussi à la future prédiction du temps d'attente.
@Entity
@Table(name = "etapes_parcours",
        uniqueConstraints = @UniqueConstraint(name = "uk_etape_ordre", columnNames = {"ticket_id", "ordre"}),
        indexes = @Index(name = "idx_etape_file", columnList = "guichet_id, statut, prioritaire, heureEntree"))
public class EtapeParcours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Column(nullable = false)
    private Integer ordre;

    // Étape prévue par la procédure (absente pour un transfert hors parcours)
    @ManyToOne
    @JoinColumn(name = "etape_procedure_id")
    private EtapeProcedure etapeProcedure;

    @ManyToOne
    @JoinColumn(name = "guichet_id")
    private Guichet guichet;

    @ManyToOne
    @JoinColumn(name = "agent_id")
    private AgentGuichet agent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(30)")
    private EtapeStatus statut = EtapeStatus.WAITING;

    // Un client transféré passe en tête de la nouvelle file
    @Column(nullable = false)
    private boolean prioritaire;

    @Column(nullable = false)
    private LocalDateTime heureEntree;

    private LocalDateTime heureAppel;
    private LocalDateTime heureDebut;
    private LocalDateTime heureFin;

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public Integer getOrdre() {
        return ordre;
    }

    public void setOrdre(Integer ordre) {
        this.ordre = ordre;
    }

    public EtapeProcedure getEtapeProcedure() {
        return etapeProcedure;
    }

    public void setEtapeProcedure(EtapeProcedure etapeProcedure) {
        this.etapeProcedure = etapeProcedure;
    }

    public Guichet getGuichet() {
        return guichet;
    }

    public void setGuichet(Guichet guichet) {
        this.guichet = guichet;
    }

    public AgentGuichet getAgent() {
        return agent;
    }

    public void setAgent(AgentGuichet agent) {
        this.agent = agent;
    }

    public EtapeStatus getStatut() {
        return statut;
    }

    public void setStatut(EtapeStatus statut) {
        this.statut = statut;
    }

    public boolean isPrioritaire() {
        return prioritaire;
    }

    public void setPrioritaire(boolean prioritaire) {
        this.prioritaire = prioritaire;
    }

    public LocalDateTime getHeureEntree() {
        return heureEntree;
    }

    public void setHeureEntree(LocalDateTime heureEntree) {
        this.heureEntree = heureEntree;
    }

    public LocalDateTime getHeureAppel() {
        return heureAppel;
    }

    public void setHeureAppel(LocalDateTime heureAppel) {
        this.heureAppel = heureAppel;
    }

    public LocalDateTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalDateTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public LocalDateTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalDateTime heureFin) {
        this.heureFin = heureFin;
    }
}
