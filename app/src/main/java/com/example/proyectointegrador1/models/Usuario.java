package com.example.proyectointegrador1.models;

import java.util.Date;

public class Usuario {
    private String id;
    private String nombre;
    private String email;
    private String telefono;
    private String usuario; // username
    private String rol; // CLIENTE o PRESTADOR
    private Date fechaRegistro;
    private boolean verificado; // Solo para prestadores - indica si su cuenta está verificada
    private boolean verComoCliente; // Solo para prestadores - permite ver interfaz de cliente

    // Constructor vacío necesario para serialización
    public Usuario() {
    }

    // Constructor completo
    public Usuario(String id, String nombre, String email, String telefono, String usuario, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.usuario = usuario;
        this.rol = rol;
        this.fechaRegistro = new Date();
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public boolean isVerificado() {
        return verificado;
    }

    public void setVerificado(boolean verificado) {
        this.verificado = verificado;
    }

    public boolean isVerComoCliente() {
        return verComoCliente;
    }

    public void setVerComoCliente(boolean verComoCliente) {
        this.verComoCliente = verComoCliente;
    }

    // Constantes para roles
    public static final String ROL_CLIENTE = "CLIENTE";
    public static final String ROL_PRESTADOR = "PRESTADOR";
}

