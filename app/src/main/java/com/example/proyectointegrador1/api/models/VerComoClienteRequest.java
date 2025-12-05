package com.example.proyectointegrador1.api.models;

public class VerComoClienteRequest {
    private boolean verComoCliente;

    public VerComoClienteRequest() {
    }

    public VerComoClienteRequest(boolean verComoCliente) {
        this.verComoCliente = verComoCliente;
    }

    public boolean isVerComoCliente() {
        return verComoCliente;
    }

    public void setVerComoCliente(boolean verComoCliente) {
        this.verComoCliente = verComoCliente;
    }
}


