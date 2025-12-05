package com.example.proyectointegrador1.api.models;

public class EstadoReservaRequest {
    private String estado;

    public EstadoReservaRequest() {
    }

    public EstadoReservaRequest(String estado) {
        this.estado = estado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}


