
package com.mines.waitless.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CITOYEN")
public class Citoyen extends Utilisateur {

    @Column
    private String telephone;

    @Override
    public Role getRole() {
        return Role.CLIENT;
    }

    public Citoyen() {
        super();
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}
