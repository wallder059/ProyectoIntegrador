package com.example.proyectointegrador1.api.models;

import com.google.gson.annotations.SerializedName;

/**
 * Request para registro de usuario según la API
 * Campos requeridos: name, lastname, email, password, phone, role
 * El campo role es OBLIGATORIO según RegisterRequestDto del backend
 * NOTA: El backend espera role como entero (0=ADMIN, 1=PROVIDER, 2=RENTER)
 */
public class RegisterRequest {
    private String name;
    private String lastname;
    private String email;
    private String password;
    private String phone;
    
    @SerializedName("role")
    private Integer role; // REQUERIDO: 0=ADMIN, 1=PROVIDER, 2=RENTER

    public RegisterRequest() {
    }

    public RegisterRequest(String name, String lastname, String email, String password, String phone, Integer role) {
        this.name = name;
        this.lastname = lastname;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
    }
    
    /**
     * Constructor que acepta String y lo convierte a Integer
     */
    public RegisterRequest(String name, String lastname, String email, String password, String phone, String roleString) {
        this.name = name;
        this.lastname = lastname;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = convertRoleToInt(roleString);
    }

    // Getters y Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }
    
    public void setRole(String roleString) {
        this.role = convertRoleToInt(roleString);
    }
    
    /**
     * Convierte un string de rol a número según el backend
     * ADMIN = 0, PROVIDER = 1, RENTER = 2
     */
    private Integer convertRoleToInt(String roleString) {
        if (roleString == null) {
            return 2; // Por defecto RENTER
        }
        switch (roleString.toUpperCase()) {
            case "ADMIN":
                return 0;
            case "PROVIDER":
                return 1;
            case "RENTER":
            default:
                return 2; // Por defecto RENTER
        }
    }
}

