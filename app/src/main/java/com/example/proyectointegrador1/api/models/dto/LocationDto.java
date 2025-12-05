package com.example.proyectointegrador1.api.models.dto;

/**
 * DTO que coincide con LocationDto del backend
 */
public class LocationDto {
    private Double latitude;
    private Double longitude;

    public LocationDto() {
    }

    public LocationDto(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
