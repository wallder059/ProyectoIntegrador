package com.example.proyectointegrador1.api.models.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO que coincide con UpdateUserDto del backend
 */
public class UpdateUserDto {
    private String name;
    private String lastname;
    private String phone;
    
    @SerializedName("role")
    private Integer role; // 0=ADMIN, 1=PROVIDER, 2=RENTER

    public UpdateUserDto() {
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
    
    /**
     * Convierte un string de rol a número
     */
    public void setRole(String roleString) {
        if (roleString == null) {
            this.role = null;
            return;
        }
        switch (roleString.toUpperCase()) {
            case "ADMIN":
                this.role = 0;
                break;
            case "PROVIDER":
                this.role = 1;
                break;
            case "RENTER":
            default:
                this.role = 2;
                break;
        }
    }
}
