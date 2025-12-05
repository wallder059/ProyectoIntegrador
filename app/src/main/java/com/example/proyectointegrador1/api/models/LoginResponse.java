package com.example.proyectointegrador1.api.models;

/**
 * Respuesta del login que coincide con LoginResponseDto del backend C#
 * Campos: token, userId, name, email, role, verified, photoUrl
 * NOTA: El backend NO retorna refreshToken ni objeto User completo
 */
public class LoginResponse {
    private String token;
    private String userId;
    private String name;
    private String email;
    private String role; // ADMIN, PROVIDER, RENTER
    private Integer roleInt; // Campo temporal para manejar cuando viene como número
    private boolean verified;
    private String photoUrl;

    public LoginResponse() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        // Si role está vacío pero roleInt tiene valor, convertir
        if ((role == null || role.isEmpty()) && roleInt != null) {
            switch (roleInt) {
                case 0:
                    return "ADMIN";
                case 1:
                    return "PROVIDER";
                case 2:
                default:
                    return "RENTER";
            }
        }
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
    
    /**
     * Método alternativo para cuando el backend retorna el rol como número
     * Gson puede usar este método si encuentra un Integer en lugar de String
     */
    @com.google.gson.annotations.SerializedName("role")
    public void setRole(Integer roleInt) {
        this.roleInt = roleInt;
        // Convertir inmediatamente a String
        if (roleInt != null) {
            switch (roleInt) {
                case 0:
                    this.role = "ADMIN";
                    break;
                case 1:
                    this.role = "PROVIDER";
                    break;
                case 2:
                default:
                    this.role = "RENTER";
                    break;
            }
        }
    }
    
    public Integer getRoleInt() {
        return roleInt;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    private String lastname; // Campo adicional del backend (no viene en LoginResponseDto pero lo necesitamos)

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    /**
     * Convierte LoginResponse a objeto Usuario para uso interno
     */
    public com.example.proyectointegrador1.models.Usuario toUsuario() {
        com.example.proyectointegrador1.models.Usuario usuario = new com.example.proyectointegrador1.models.Usuario();
        usuario.setId(userId);
        usuario.setName(name);
        usuario.setLastname(lastname); // Establecer lastname si está disponible
        usuario.setEmail(email);
        // Usar getRole() que maneja la conversión de número a string si es necesario
        usuario.setRole(getRole());
        usuario.setVerificado(verified); // Usar setVerificado (método en español de Usuario)
        usuario.setPhotoUrl(photoUrl);
        return usuario;
    }
}


