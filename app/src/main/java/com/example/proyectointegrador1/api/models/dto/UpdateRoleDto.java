package com.example.proyectointegrador1.api.models.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO para actualizar el rol de un usuario
 * Campo requerido: Role (int) - 0=ADMIN, 1=PROVIDER, 2=RENTER
 */
public class UpdateRoleDto {
    @SerializedName("role")
    private Integer role; // 0=ADMIN, 1=PROVIDER, 2=RENTER

    public UpdateRoleDto() {
    }

    public UpdateRoleDto(Integer role) {
        this.role = role;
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

