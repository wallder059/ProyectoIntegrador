package com.example.proyectointegrador1.api.models.dto;

import com.example.proyectointegrador1.models.enums.MachineCategory;

import java.util.Date;
import java.util.List;

/**
 * DTO que coincide con MachineDetailDto del backend
 */
public class MachineDetailDto {
    private String id;
    private String providerId;
    private String providerName;
    private String title;
    private String description;
    private MachineCategory category;
    private String categoryString; // Campo auxiliar para deserialización desde string
    private CategoryDataDto categoryData;
    private List<String> photos;
    private LocationDto location;
    private Double rating;
    private Integer reviewsCount;
    private Boolean isActive;
    private Date createdAt;

    public MachineDetailDto() {
    }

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

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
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
        // Si el enum está null pero tenemos el string, intentar convertirlo
        if (category == null && categoryString != null && !categoryString.isEmpty()) {
            android.util.Log.d("MachineDetailDto", "Enum category es null, intentando convertir desde string: '" + categoryString + "'");
            category = MachineCategory.fromString(categoryString);
            if (category != null) {
                android.util.Log.d("MachineDetailDto", "✓ Categoría convertida desde string: " + category);
            } else {
                android.util.Log.w("MachineDetailDto", "⚠ No se pudo convertir categoría desde string: '" + categoryString + "'");
            }
        }
        return category;
    }

    public void setCategory(MachineCategory category) {
        this.category = category;
    }
    
    /**
     * Setter para deserialización desde JSON cuando viene como string
     */
    public void setCategory(String categoryString) {
        this.categoryString = categoryString;
        if (categoryString != null && !categoryString.isEmpty()) {
            android.util.Log.d("MachineDetailDto", "Deserializando categoría desde string: '" + categoryString + "'");
            this.category = MachineCategory.fromString(categoryString);
            if (this.category != null) {
                android.util.Log.d("MachineDetailDto", "✓ Categoría deserializada: " + this.category);
            } else {
                android.util.Log.w("MachineDetailDto", "⚠ No se pudo deserializar categoría: '" + categoryString + "'");
            }
        }
    }
    
    /**
     * Setter para deserialización desde JSON cuando viene como número (0, 1, 2)
     * Mapeo: 0=Servicios, 1=Semillas, 2=Caña
     */
    public void setCategory(Integer categoryInt) {
        if (categoryInt != null) {
            android.util.Log.d("MachineDetailDto", "Deserializando categoría desde número: " + categoryInt);
            MachineCategory[] values = MachineCategory.values();
            if (categoryInt >= 0 && categoryInt < values.length) {
                this.category = values[categoryInt];
                android.util.Log.d("MachineDetailDto", "✓ Categoría deserializada desde número " + categoryInt + ": " + this.category);
            } else {
                android.util.Log.w("MachineDetailDto", "⚠ Número de categoría inválido: " + categoryInt + ", valores válidos: 0-2");
                this.category = null;
            }
        } else {
            this.category = null;
        }
    }

    public CategoryDataDto getCategoryData() {
        return categoryData;
    }

    public void setCategoryData(CategoryDataDto categoryData) {
        this.categoryData = categoryData;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos;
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
