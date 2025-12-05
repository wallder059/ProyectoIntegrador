package com.example.proyectointegrador1.api.models;

/**
 * Request para login que coincide con LoginRequestDto del backend C#
 * Campos: email, password
 * NOTA: El backend solo acepta email, no username
 */
public class LoginRequest {
    private String email;
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}


