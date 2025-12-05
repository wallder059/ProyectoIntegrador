package com.example.proyectointegrador1.models;

import java.util.Date;

/**
 * Modelo de Usuario que coincide con el backend C# (User.cs)
 * Campos: id, name, lastname, email, phone, role, photoUrl, verified, createdAt
 */
public class Usuario {
    private String id;
    private String name; // Nombre (coincide con backend)
    private String lastname; // Apellido (coincide con backend)
    private String email;
    private String phone; // Teléfono (opcional en backend)
    private String role; // ADMIN, PROVIDER, RENTER (UserRole enum)
    private String photoUrl; // URL de la foto de perfil
    private boolean verified; // Solo para prestadores - indica si su cuenta está verificada
    private Date createdAt; // Fecha de creación

    // Campo local para funcionalidad Android (no existe en backend)
    // Este campo se gestiona solo en SessionManager, no se envía a la API
    private boolean verComoCliente; // Solo para prestadores - permite ver interfaz de cliente

    // Constructor vacío necesario para serialización
    public Usuario() {
    }

    // Constructor completo
    public Usuario(String id, String name, String lastname, String email, String phone, String role) {
        this.id = id;
        this.name = name;
        this.lastname = lastname;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.createdAt = new Date();
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    // Métodos de compatibilidad (para mantener compatibilidad con código existente)
    @Deprecated
    public String getNombre() {
        return name;
    }

    @Deprecated
    public void setNombre(String nombre) {
        this.name = nombre;
    }

    @Deprecated
    public String getTelefono() {
        return phone;
    }

    @Deprecated
    public void setTelefono(String telefono) {
        this.phone = telefono;
    }

    @Deprecated
    public String getUsuario() {
        return name + " " + lastname; // Para compatibilidad
    }

    @Deprecated
    public void setUsuario(String usuario) {
        // No hacer nada, solo para compatibilidad
    }

    @Deprecated
    public String getRol() {
        return role;
    }

    @Deprecated
    public void setRol(String rol) {
        this.role = rol;
    }

    @Deprecated
    public Date getFechaRegistro() {
        return createdAt;
    }

    @Deprecated
    public void setFechaRegistro(Date fechaRegistro) {
        this.createdAt = fechaRegistro;
    }

    public boolean isVerificado() {
        return verified;
    }

    public void setVerificado(boolean verificado) {
        this.verified = verificado;
    }

    public boolean isVerComoCliente() {
        return verComoCliente;
    }

    public void setVerComoCliente(boolean verComoCliente) {
        this.verComoCliente = verComoCliente;
    }

    // Constantes para roles (coinciden con UserRole enum del backend)
    public static final String ROL_ADMIN = "ADMIN";
    public static final String ROL_PROVIDER = "PROVIDER";
    public static final String ROL_RENTER = "RENTER";

    // Constantes de compatibilidad (para código existente)
    @Deprecated
    public static final String ROL_CLIENTE = ROL_RENTER; // CLIENTE = RENTER
    @Deprecated
    public static final String ROL_PRESTADOR = ROL_PROVIDER; // PRESTADOR = PROVIDER

    // Métodos de utilidad
    public boolean isProvider() {
        return ROL_PROVIDER.equals(role);
    }

    public boolean isRenter() {
        return ROL_RENTER.equals(role);
    }

    public boolean isAdmin() {
        return ROL_ADMIN.equals(role);
    }

    public String getFullName() {
        return (name != null ? name : "") + " " + (lastname != null ? lastname : "");
    }
}

