package com.example.proyectointegrador1.api.models.dto;

import java.util.Date;

/**
 * DTO que coincide con CreateBookingDto del backend
 */
public class CreateBookingDto {
    private String machineId;
    private Date start;
    private Date end;
    private Double quantity; // Para hectáreas, toneladas, km

    public CreateBookingDto() {
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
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

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }
}
