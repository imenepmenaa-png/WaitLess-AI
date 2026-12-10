package com.mines.waitless.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "transferts_guichet", indexes = {
        @Index(name = "idx_transfert_origine", columnList = "guichet_origine_id, dateTransfert"),
        @Index(name = "idx_transfert_destination", columnList = "guichet_destination_id, dateTransfert")
})
public class TransfertGuichet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(optional = false)
    @JoinColumn(name = "guichet_origine_id", nullable = false)
    private Guichet guichetOrigine;

    @ManyToOne(optional = false)
    @JoinColumn(name = "guichet_destination_id", nullable = false)
    private Guichet guichetDestination;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private AgentGuichet agent;

    @Column(length = 500)
    private String motif;

    @Column(nullable = false)
    private boolean obligatoire = true;

    @Column(nullable = false)
    private LocalDateTime dateTransfert;

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public Guichet getGuichetOrigine() {
        return guichetOrigine;
    }

    public void setGuichetOrigine(Guichet guichetOrigine) {
        this.guichetOrigine = guichetOrigine;
    }

    public Guichet getGuichetDestination() {
        return guichetDestination;
    }

    public void setGuichetDestination(Guichet guichetDestination) {
        this.guichetDestination = guichetDestination;
    }

    public AgentGuichet getAgent() {
        return agent;
    }

    public void setAgent(AgentGuichet agent) {
        this.agent = agent;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public boolean isObligatoire() {
        return obligatoire;
    }

    public void setObligatoire(boolean obligatoire) {
        this.obligatoire = obligatoire;
    }

    public LocalDateTime getDateTransfert() {
        return dateTransfert;
    }

    public void setDateTransfert(LocalDateTime dateTransfert) {
        this.dateTransfert = dateTransfert;
    }
}
