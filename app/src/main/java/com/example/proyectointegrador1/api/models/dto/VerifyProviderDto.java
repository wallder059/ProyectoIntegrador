package com.example.proyectointegrador1.api.models.dto;

/**
 * DTO que coincide con VerifyProviderDto del backend
 */
public class VerifyProviderDto {
    private Boolean verified;

    public VerifyProviderDto() {
    }

    public VerifyProviderDto(Boolean verified) {
        this.verified = verified;
    }

    public Boolean getVerified() {
        return verified;
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }
}
