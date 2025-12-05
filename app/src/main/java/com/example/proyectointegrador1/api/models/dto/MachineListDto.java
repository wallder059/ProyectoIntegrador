package com.example.proyectointegrador1.api.models.dto;

import com.example.proyectointegrador1.models.enums.MachineCategory;

import java.math.BigDecimal;

/**
 * DTO que coincide con MachineListDto del backend
 */
public class MachineListDto {
    private String id;
    private String title;
    private String description;
    private MachineCategory category;
    private BigDecimal tarifaBase;
    private String mainPhoto;
    private LocationDto location;
    private Double rating;
    private Integer reviewsCount;
    private Double distance; // En kilómetros

    public MachineListDto() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public MachineCategory getCategory() {
        return category;
    }

    public void setCategory(MachineCategory category) {
        this.category = category;
    }

    public BigDecimal getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(BigDecimal tarifaBase) {
        this.tarifaBase = tarifaBase;
    }

    public String getMainPhoto() {
        return mainPhoto;
    }

    public void setMainPhoto(String mainPhoto) {
        this.mainPhoto = mainPhoto;
    }

    public LocationDto getLocation() {
        return location;
    }

    public void setLocation(LocationDto location) {
        this.location = location;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Integer getReviewsCount() {
        return reviewsCount;
    }

    public void setReviewsCount(Integer reviewsCount) {
        this.reviewsCount = reviewsCount;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }
}
