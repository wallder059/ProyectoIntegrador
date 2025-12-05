package com.example.proyectointegrador1.api.models.dto;

import java.util.Date;
import java.util.List;

/**
 * DTO que coincide con CheckDataDto del backend
 */
public class CheckDataDto {
    private List<String> photos;
    private Date timestamp;
    private String notes;

    public CheckDataDto() {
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
