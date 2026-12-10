package com.mines.waitless.dto;

import com.mines.waitless.entity.Citoyen;
import com.mines.waitless.entity.Utilisateur;

public record UserResponse(Long id, String nomComplet, String email, String type, String telephone) {

    public static UserResponse from(Utilisateur user) {
        return new UserResponse(user.getId(), user.getNomComplet(), user.getEmail(),
                user.getRole().name(), telephoneOf(user));
    }

    static String telephoneOf(Utilisateur user) {
        return user instanceof Citoyen citoyen && citoyen.getTelephone() != null
                ? citoyen.getTelephone() : "";
    }
}
