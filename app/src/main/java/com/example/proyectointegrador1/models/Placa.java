package com.example.proyectointegrador1.models;

/**
 * Modelo para representar una placa de maquinaria
 * Contiene el número de placa y una descripción opcional
 */
public class Placa {
    private String numero;      // Número de placa (ej: "ABC-123")
    private String descripcion; // Descripción opcional (ej: "Placa frontal", "Chasis", etc.)

    // Constructor vacío
    public Placa() {
    }

    // Constructor completo
    public Placa(String numero, String descripcion) {
        this.numero = numero;
        this.descripcion = descripcion;
    }

    // Getters y Setters
    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}





