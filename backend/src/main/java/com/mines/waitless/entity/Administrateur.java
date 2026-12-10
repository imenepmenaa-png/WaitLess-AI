
package com.mines.waitless.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class Administrateur extends Utilisateur {

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    public Administrateur() {
        super();
    }
}
