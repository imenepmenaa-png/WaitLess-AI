package com.mines.waitless.dto;

import com.mines.waitless.entity.Utilisateur;

public record ProfileUpdateResponse(String message, String nomComplet, String email, String telephone) {

    public static ProfileUpdateResponse from(Utilisateur user) {
        return new ProfileUpdateResponse("Profile updated successfully",
                user.getNomComplet(), user.getEmail(), UserResponse.telephoneOf(user));
    }
}
