
package com.mines.waitless.dto;

public class AuthResponse {

    private String token;
    private String type;
    private Long id;
    private String nomComplet;
    private String email;

    public AuthResponse(String token, String type, Long id,
                        String nomComplet, String email) {
        this.token = token;
        this.type = type;
        this.id = id;
        this.nomComplet = nomComplet;
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public String getType() {
        return type;
    }

    public Long getId() {
        return id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public String getEmail() {
        return email;
    }
}
