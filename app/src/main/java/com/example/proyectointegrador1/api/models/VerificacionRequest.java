package com.example.proyectointegrador1.api.models;

public class VerificacionRequest {
    private boolean verificado;

    public VerificacionRequest() {
    }

    public VerificacionRequest(boolean verificado) {
        this.verificado = verificado;
    }

    public boolean isVerificado() {
        return verificado;
    }

    public void setVerificado(boolean verificado) {
        this.verificado = verificado;
    }
}


