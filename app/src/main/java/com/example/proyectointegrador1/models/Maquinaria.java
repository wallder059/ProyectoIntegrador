package com.example.proyectointegrador1.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Maquinaria {
    private String id;
    private String nombre;
    private String tipo; // TRACTOR, COSECHADORA_SEMILLA, COSECHADORA_CANA, SERVICIO
    private String categoria; // CAÑA, SEMILLAS, SERVICIO
    private String descripcion;
    private double precioPorDia;
    private String ubicacion;
    private String prestadorId; // ID del usuario que la publica
    private List<String> imagenes;
    private List<Date> fechasDisponibles;
    private String estado; // DISPONIBLE, OCUPADO, MANTENIMIENTO
    private String metodoPago; // POR_DIAS, POR_HECTAREAS, FIJO
    private double areaHectareas; // Área en hectáreas (solo si método es POR_HECTAREAS)
    private List<Placa> placas; // Lista de placas de la maquinaria (opcional)
    private Date fechaCreacion;

    // Constructor vacío necesario para serialización
    public Maquinaria() {
        this.imagenes = new ArrayList<>();
        this.fechasDisponibles = new ArrayList<>();
        this.placas = new ArrayList<>();
        this.fechaCreacion = new Date();
        this.estado = ESTADO_DISPONIBLE;
    }

    // Constructor completo
    public Maquinaria(String nombre, String tipo, String categoria, String descripcion, 
                     double precioPorDia, String ubicacion, String prestadorId) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.precioPorDia = precioPorDia;
        this.ubicacion = ubicacion;
        this.prestadorId = prestadorId;
        this.imagenes = new ArrayList<>();
        this.fechasDisponibles = new ArrayList<>();
        this.placas = new ArrayList<>();
        this.estado = ESTADO_DISPONIBLE;
        this.fechaCreacion = new Date();
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecioPorDia() {
        return precioPorDia;
    }

    public void setPrecioPorDia(double precioPorDia) {
        this.precioPorDia = precioPorDia;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getPrestadorId() {
        return prestadorId;
    }

    public void setPrestadorId(String prestadorId) {
        this.prestadorId = prestadorId;
    }

    public List<String> getImagenes() {
        return imagenes;
    }

    public void setImagenes(List<String> imagenes) {
        this.imagenes = imagenes;
    }

    public List<Date> getFechasDisponibles() {
        return fechasDisponibles;
    }

    public void setFechasDisponibles(List<Date> fechasDisponibles) {
        this.fechasDisponibles = fechasDisponibles;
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

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public double getAreaHectareas() {
        return areaHectareas;
    }

    public void setAreaHectareas(double areaHectareas) {
        this.areaHectareas = areaHectareas;
    }

    public List<Placa> getPlacas() {
        return placas;
    }

    public void setPlacas(List<Placa> placas) {
        this.placas = placas;
    }

    // Constantes para tipos
    public static final String TIPO_TRACTOR = "TRACTOR";
    public static final String TIPO_COSECHADORA_SEMILLA = "COSECHADORA_SEMILLA";
    public static final String TIPO_COSECHADORA_CANA = "COSECHADORA_CANA";
    public static final String TIPO_SERVICIO = "SERVICIO";

    // Constantes para categorías
    public static final String CATEGORIA_CANA = "CAÑA";
    public static final String CATEGORIA_SEMILLAS = "SEMILLAS";
    public static final String CATEGORIA_SERVICIO = "SERVICIO";

    // Constantes para estados
    public static final String ESTADO_DISPONIBLE = "DISPONIBLE";
    public static final String ESTADO_OCUPADO = "OCUPADO";
    public static final String ESTADO_MANTENIMIENTO = "MANTENIMIENTO";

    // Constantes para métodos de pago
    public static final String METODO_POR_DIAS = "POR_DIAS";
    public static final String METODO_POR_HECTAREAS = "POR_HECTAREAS";
    public static final String METODO_FIJO = "FIJO";
}

