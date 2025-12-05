package com.example.proyectointegrador1.api.models.dto;

/**
 * DTO que coincide con CreateReviewDto del backend
 */
public class CreateReviewDto {
    private String bookingId;
    private Integer rating; // 1-5
    private String comment;

    public CreateReviewDto() {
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
}
