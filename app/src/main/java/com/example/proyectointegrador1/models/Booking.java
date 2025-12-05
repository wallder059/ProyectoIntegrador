package com.example.proyectointegrador1.models;

import com.example.proyectointegrador1.models.enums.BookingStatus;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Modelo Booking que coincide con el backend C# (Booking.cs)
 * Campos: id, machineId, renterId, providerId, start, end, status, 
 * totalPrice, checkin, checkout, createdAt
 */
public class Booking {
    private String id;
    private String machineId;
    private String renterId;
    private String providerId;
    private Date start;
    private Date end;
    private BookingStatus status;
    private BigDecimal totalPrice;
    private CheckData checkin;
    private CheckData checkout;
    private Date createdAt;

    // Constructor vacío necesario para serialización
    public Booking() {
        this.status = BookingStatus.Pending;
        this.createdAt = new Date();
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public String getRenterId() {
        return renterId;
    }

    public void setRenterId(String renterId) {
        this.renterId = renterId;
    }

    public String getProviderId() {
        return providerId;
    }

    public void setProviderId(String providerId) {
        this.providerId = providerId;
    }

    public Date getStart() {
        return start;
    }

    public void setStart(Date start) {
        this.start = start;
    }

    public Date getEnd() {
        return end;
    }

    public void setEnd(Date end) {
        this.end = end;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public CheckData getCheckin() {
        return checkin;
    }

    public void setCheckin(CheckData checkin) {
        this.checkin = checkin;
    }

    public CheckData getCheckout() {
        return checkout;
    }

    public void setCheckout(CheckData checkout) {
        this.checkout = checkout;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    // Métodos de compatibilidad con código antiguo (Reserva)
    @Deprecated
    public String getClienteId() {
        return renterId;
    }

    @Deprecated
    public void setClienteId(String clienteId) {
        this.renterId = clienteId;
    }

    @Deprecated
    public String getMaquinariaId() {
        return machineId;
    }

    @Deprecated
    public void setMaquinariaId(String maquinariaId) {
        this.machineId = maquinariaId;
    }

    @Deprecated
    public Date getFechaInicio() {
        return start;
    }

    @Deprecated
    public void setFechaInicio(Date fechaInicio) {
        this.start = fechaInicio;
    }

    @Deprecated
    public Date getFechaFin() {
        return end;
    }

    @Deprecated
    public void setFechaFin(Date fechaFin) {
        this.end = fechaFin;
    }

    @Deprecated
    public double getPrecioTotal() {
        return totalPrice != null ? totalPrice.doubleValue() : 0.0;
    }

    @Deprecated
    public void setPrecioTotal(double precioTotal) {
        this.totalPrice = BigDecimal.valueOf(precioTotal);
    }

    @Deprecated
    public String getEstado() {
        return status != null ? status.toString() : BookingStatus.Pending.toString();
    }

    @Deprecated
    public void setEstado(String estado) {
        this.status = BookingStatus.fromString(estado);
    }

    @Deprecated
    public Date getFechaCreacion() {
        return createdAt;
    }

    @Deprecated
    public void setFechaCreacion(Date fechaCreacion) {
        this.createdAt = fechaCreacion;
    }
}
