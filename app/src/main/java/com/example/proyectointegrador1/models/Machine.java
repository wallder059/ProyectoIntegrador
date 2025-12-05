package com.example.proyectointegrador1.models;

import com.example.proyectointegrador1.models.enums.MachineCategory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Modelo Machine que coincide con el backend C# (Machine.cs)
 * Campos: id, providerId, title, description, category, categoryData, 
 * photos, location, calendar, rating, reviewsCount, createdAt, isActive
 */
public class Machine {
    private String id;
    private String providerId;
    private String title;
    private String description;
    private MachineCategory category;
    private CategoryData categoryData;
    private List<String> photos;
    private GeoLocation location;
    private List<CalendarEntry> calendar;
    private Double rating;
    private Integer reviewsCount;
    private Date createdAt;
    private Boolean isActive;

    // Constructor vacío necesario para serialización
    public Machine() {
        this.photos = new ArrayList<>();
        this.calendar = new ArrayList<>();
        this.categoryData = new CategoryData();
        this.location = new GeoLocation();
        this.rating = 0.0;
        this.reviewsCount = 0;
        this.isActive = true;
        this.createdAt = new Date();
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProviderId() {
        return providerId;
    }

    public void setProviderId(String providerId) {
        this.providerId = providerId;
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

    public CategoryData getCategoryData() {
        return categoryData;
    }

    public void setCategoryData(CategoryData categoryData) {
        this.categoryData = categoryData;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos;
    }

    public GeoLocation getLocation() {
        return location;
    }

    public void setLocation(GeoLocation location) {
        this.location = location;
    }

    public List<CalendarEntry> getCalendar() {
        return calendar;
    }

    public void setCalendar(List<CalendarEntry> calendar) {
        this.calendar = calendar;
    }

    public Double getRating() {
        return rating != null ? rating : 0.0;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Integer getReviewsCount() {
        return reviewsCount != null ? reviewsCount : 0;
    }

    public void setReviewsCount(Integer reviewsCount) {
        this.reviewsCount = reviewsCount;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getIsActive() {
        return isActive != null ? isActive : true;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    // Métodos de compatibilidad con código antiguo (maquinaria)
    @Deprecated
    public String getNombre() {
        return title;
    }

    @Deprecated
    public void setNombre(String nombre) {
        this.title = nombre;
    }

    @Deprecated
    public String getPrestadorId() {
        return providerId;
    }

    @Deprecated
    public void setPrestadorId(String prestadorId) {
        this.providerId = prestadorId;
    }

    @Deprecated
    public List<String> getImagenes() {
        return photos;
    }

    @Deprecated
    public void setImagenes(List<String> imagenes) {
        this.photos = imagenes;
    }

    @Deprecated
    public String getEstado() {
        return isActive ? "DISPONIBLE" : "OCUPADO";
    }

    @Deprecated
    public Date getFechaCreacion() {
        return createdAt;
    }
}
