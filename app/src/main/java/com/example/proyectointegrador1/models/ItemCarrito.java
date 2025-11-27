package com.example.proyectointegrador1.models;

import java.util.Date;

public class ItemCarrito {
    private String maquinariaId;
    private String nombreMaquinaria;
    private String imagenUrl;
    private Date fechaInicio;
    private Date fechaFin;
    private int dias;
    private double precioPorDia;
    private double precioTotal;

    // Constructor vacío
    public ItemCarrito() {
    }

    // Constructor completo
    public ItemCarrito(String maquinariaId, String nombreMaquinaria, String imagenUrl,
                      Date fechaInicio, Date fechaFin, int dias, double precioPorDia) {
        this.maquinariaId = maquinariaId;
        this.nombreMaquinaria = nombreMaquinaria;
        this.imagenUrl = imagenUrl;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.dias = dias;
        this.precioPorDia = precioPorDia;
        this.precioTotal = dias * precioPorDia;
    }

    // Getters y Setters
    public String getMaquinariaId() {
        return maquinariaId;
    }

    public void setMaquinariaId(String maquinariaId) {
        this.maquinariaId = maquinariaId;
    }

    public String getNombreMaquinaria() {
        return nombreMaquinaria;
    }

    public void setNombreMaquinaria(String nombreMaquinaria) {
        this.nombreMaquinaria = nombreMaquinaria;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        this.dias = dias;
        calcularPrecioTotal();
    }

    public double getPrecioPorDia() {
        return precioPorDia;
    }

    public void setPrecioPorDia(double precioPorDia) {
        this.precioPorDia = precioPorDia;
        calcularPrecioTotal();
    }

    public double getPrecioTotal() {
        return precioTotal;
    }

    public void setPrecioTotal(double precioTotal) {
        this.precioTotal = precioTotal;
    }

    // Método para calcular el precio total
    private void calcularPrecioTotal() {
        this.precioTotal = dias * precioPorDia;
    }
}



