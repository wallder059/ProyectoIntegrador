package com.example.proyectointegrador1.api.models.dto;

import com.example.proyectointegrador1.models.enums.BookingStatus;

/**
 * DTO que coincide con UpdateStatusDto del backend
 */
public class UpdateStatusDto {
    private BookingStatus status;

    public UpdateStatusDto() {
    }

    public UpdateStatusDto(BookingStatus status) {
        this.status = status;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
