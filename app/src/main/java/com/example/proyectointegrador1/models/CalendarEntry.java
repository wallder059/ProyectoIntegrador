package com.example.proyectointegrador1.models;

import java.util.Date;

/**
 * Clase que coincide con CalendarEntry del backend C#
 * Representa una entrada en el calendario de una máquina
 */
public class CalendarEntry {
    private String id;
    private Date start;
    private Date end;
    private String status; // "blocked" o "reserved"
    private String bookingId; // ID de la reserva si status es "reserved"

    public CalendarEntry() {
        this.status = "blocked";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }
}
