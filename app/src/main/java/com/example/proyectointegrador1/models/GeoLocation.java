package com.example.proyectointegrador1.models;

import java.util.List;

/**
 * Clase que coincide con GeoLocation del backend C#
 * Representa una ubicación geográfica con coordenadas [longitude, latitude]
 */
public class GeoLocation {
    private String type; // Siempre "Point" para GeoJSON
    private List<Double> coordinates; // [longitude, latitude]

    public GeoLocation() {
        this.type = "Point";
    }

    public GeoLocation(double latitude, double longitude) {
        this.type = "Point";
        this.coordinates = java.util.Arrays.asList(longitude, latitude);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<Double> getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(List<Double> coordinates) {
        this.coordinates = coordinates;
    }

    /**
     * Obtiene la longitud (primer elemento del array)
     */
    public Double getLongitude() {
        if (coordinates == null || coordinates.size() < 1) {
            return null;
        }
        return coordinates.get(0);
    }

    /**
     * Establece la longitud (primer elemento del array)
     */
    public void setLongitude(Double longitude) {
        if (coordinates == null) {
            coordinates = new java.util.ArrayList<>();
        }
        if (coordinates.size() < 2) {
            coordinates.add(0, longitude);
            if (coordinates.size() == 1) {
                coordinates.add(1, null);
            }
        } else {
            coordinates.set(0, longitude);
        }
    }

    /**
     * Obtiene la latitud (segundo elemento del array)
     */
    public Double getLatitude() {
        if (coordinates == null || coordinates.size() < 2) {
            return null;
        }
        return coordinates.get(1);
    }

    /**
     * Establece la latitud (segundo elemento del array)
     */
    public void setLatitude(Double latitude) {
        if (coordinates == null) {
            coordinates = new java.util.ArrayList<>();
        }
        if (coordinates.size() < 1) {
            coordinates.add(0, null);
        }
        if (coordinates.size() < 2) {
            coordinates.add(1, latitude);
        } else {
            coordinates.set(1, latitude);
        }
    }
}
