package com.example.proyectointegrador1.models;

import java.util.Date;
import java.util.List;

/**
 * Clase que coincide con CheckData del backend C#
 * Representa datos de check-in o check-out de una reserva
 */
public class CheckData {
    private List<String> photos;
    private Date timestamp;
    private String notes;

    public CheckData() {
    }

    public List<String> getPhotos() {
        return photos;
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
