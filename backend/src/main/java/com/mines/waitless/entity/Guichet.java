
package com.mines.waitless.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;

@Entity
@Table(name = "guichets")
public class Guichet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idGuichet;

    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(30)")
    private GuichetStatus statut;

    @Column(nullable = false)
    private boolean actif = true;

    // Services traités par ce guichet
    @ManyToMany
    @JoinTable(name = "guichet_services",
            joinColumns = @JoinColumn(name = "guichet_id"),
            inverseJoinColumns = @JoinColumn(name = "service_id"))
    private Set<Service> services = new HashSet<>();

    @OneToOne
    @JoinColumn(name = "agent_id", unique = true)
    private AgentGuichet agent;

    @ManyToOne
    @JoinColumn(name = "organisation_id", nullable = false)
    private Organisation organisation;

    public Guichet() {
    }

    public Integer getIdGuichet() {
        return idGuichet;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public GuichetStatus getStatut() {
        return statut;
    }

    public void setStatut(GuichetStatus statut) {
        this.statut = statut;
    }

    public AgentGuichet getAgent() {
        return agent;
    }

    public void setAgent(AgentGuichet agent) {
        this.agent = agent;
    }

    public Organisation getOrganisation() {
        return organisation;
    }

    public void setOrganisation(Organisation organisation) {
        this.organisation = organisation;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public Set<Service> getServices() {
        return services;
    }
}
