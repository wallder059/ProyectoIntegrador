package com.example.proyectointegrador1.models;

import java.util.Date;

/**
 * Modelo Review que coincide con el backend C# (Review.cs)
 * Campos: id, machineId, renterId, bookingId, rating, comment, createdAt
 */
public class Review {
    private String id;
    private String machineId;
    private String renterId;
    private String bookingId;
    private Integer rating; // 1-5
    private String comment;
    private Date createdAt;

    // Constructor vacío necesario para serialización
    public Review() {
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

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
