package com.example.proyectointegrador1.api.models.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Date;

/**
 * DTO de respuesta al actualizar el rol de un usuario
 * El campo Role viene como int: 0=ADMIN, 1=PROVIDER, 2=RENTER
 */
public class UserRoleResponseDto {
    private String id;
    private String name;
    private String lastname;
    private String email;
    private String phone;
    
    @SerializedName("role")
    private Integer role; // int: 0=ADMIN, 1=PROVIDER, 2=RENTER
    
    private String photoUrl;
    private Boolean verified;
    private Date createdAt;

    public UserRoleResponseDto() {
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

    /**
     * Obtiene el rol como string (ADMIN, PROVIDER, RENTER)
     */
    public String getRole() {
        if (role == null) {
            return null;
        }
        switch (role) {
            case 0:
                return "ADMIN";
            case 1:
                return "PROVIDER";
            case 2:
                return "RENTER";
            default:
                return null;
        }
    }

    /**
     * Obtiene el rol como int
     */
    public Integer getRoleInt() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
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

