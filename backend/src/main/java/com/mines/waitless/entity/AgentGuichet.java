
package com.mines.waitless.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("AGENT")
public class AgentGuichet extends Utilisateur {

    @Column
    private String matricule;

    @Override
    public Role getRole() {
        return Role.AGENT;
    }

    public AgentGuichet() {
        super();
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }
}
