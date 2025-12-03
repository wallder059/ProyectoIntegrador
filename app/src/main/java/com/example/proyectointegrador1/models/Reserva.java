package com.example.proyectointegrador1.models;

import java.util.Date;

public class Reserva {
    private String id;
    private String clienteId;
    private String maquinariaId;
    private Date fechaInicio;
    private Date fechaFin;
    private int dias;
    private double precioTotal;
    private String estado; // PENDIENTE, CONFIRMADA, CANCELADA, COMPLETADA
    private Date fechaCreacion;

    // Constructor vacío necesario para serialización
    public Reserva() {
        this.fechaCreacion = new Date();
        this.estado = ESTADO_PENDIENTE;
    }

    // Constructor completo
    public Reserva(String clienteId, String maquinariaId, Date fechaInicio, Date fechaFin, 
                   int dias, double precioTotal) {
        this.clienteId = clienteId;
        this.maquinariaId = maquinariaId;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.dias = dias;
        this.precioTotal = precioTotal;
        this.estado = ESTADO_PENDIENTE;
        this.fechaCreacion = new Date();
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClienteId() {
        return clienteId;
    }

    public void setClienteId(String clienteId) {
        this.clienteId = clienteId;
    }

    public String getMaquinariaId() {
        return maquinariaId;
    }

    public void setMaquinariaId(String maquinariaId) {
        this.maquinariaId = maquinariaId;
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
    }

    public double getPrecioTotal() {
        return precioTotal;
    }

    public void setPrecioTotal(double precioTotal) {
        this.precioTotal = precioTotal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    // Constantes para estados
    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_CONFIRMADA = "CONFIRMADA";
    public static final String ESTADO_EN_CURSO = "EN_CURSO";
    public static final String ESTADO_COMPLETADA = "COMPLETADA";
    public static final String ESTADO_CANCELADA = "CANCELADA";
    
    // Método helper para obtener el color del estado
    public static int getColorEstado(String estado) {
        if (estado == null) return android.R.color.darker_gray;
        switch (estado) {
            case ESTADO_PENDIENTE:
                return android.R.color.holo_orange_light;
            case ESTADO_CONFIRMADA:
                return android.R.color.holo_blue_light;
            case ESTADO_EN_CURSO:
                return android.R.color.holo_green_light;
            case ESTADO_COMPLETADA:
                return android.R.color.holo_green_dark;
            case ESTADO_CANCELADA:
                return android.R.color.holo_red_dark;
            default:
                return android.R.color.darker_gray;
        }
    }
}

