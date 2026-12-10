package com.mines.waitless.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Un ticket identifie tout le parcours du citoyen, quel que soit le nombre de guichets
@Entity
@Table(name = "tickets",
        uniqueConstraints = @UniqueConstraint(name = "uk_ticket_numero", columnNames = "numero"),
        indexes = {
                @Index(name = "idx_ticket_file", columnList = "service_id, statut, heureCreation"),
                @Index(name = "idx_ticket_guichet", columnList = "guichet_id, statut")
        })
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, length = 20)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(30)")
    private TicketStatus statut;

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
    @JoinColumn(name = "procedure_id")
    private Procedure procedure;

    // Guichet courant
    @ManyToOne
    @JoinColumn(name = "guichet_id")
    private Guichet guichet;

    @ManyToOne
    @JoinColumn(name = "etape_courante_id")
    private EtapeParcours etapeCourante;

    public Long getId() {
        return id;
    }

    public Long getVersion() {
        return version;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public TicketStatus getStatut() {
        return statut;
    }

    public void setStatut(TicketStatus statut) {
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

    public EtapeParcours getEtapeCourante() {
        return etapeCourante;
    }

    public void setEtapeCourante(EtapeParcours etapeCourante) {
        this.etapeCourante = etapeCourante;
    }
}
