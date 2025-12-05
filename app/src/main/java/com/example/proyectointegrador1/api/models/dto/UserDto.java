package com.example.proyectointegrador1.api.models.dto;

import java.util.Date;

/**
 * DTO que coincide con UserDto del backend
 */
public class UserDto {
    private String id;
    private String name;
    private String lastname;
    private String email;
    private String phone;
    private String role;
    private Integer roleInt; // Campo temporal para manejar cuando viene como número
    private String photoUrl;
    private Boolean verified;
    private Date createdAt;

    public UserDto() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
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

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public Boolean getVerified() {
        return verified;
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
