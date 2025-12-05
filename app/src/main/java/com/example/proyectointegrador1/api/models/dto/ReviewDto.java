package com.example.proyectointegrador1.api.models.dto;

import java.util.Date;

/**
 * DTO que coincide con ReviewDto del backend
 */
public class ReviewDto {
    private String id;
    private String renterName;
    private String renterPhoto;
    private Integer rating;
    private String comment;
    private Date createdAt;

    public ReviewDto() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRenterName() {
        return renterName;
    }

    public void setRenterName(String renterName) {
        this.renterName = renterName;
    }

    public String getRenterPhoto() {
        return renterPhoto;
    }

    public void setRenterPhoto(String renterPhoto) {
        this.renterPhoto = renterPhoto;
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
