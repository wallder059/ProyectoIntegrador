package com.example.proyectointegrador1.api.models;

public class DisponibilidadResponse {
    private boolean disponible;
    private String mensaje;

    public DisponibilidadResponse() {
    }

    public DisponibilidadResponse(boolean disponible, String mensaje) {
        this.disponible = disponible;
        this.mensaje = mensaje;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}


