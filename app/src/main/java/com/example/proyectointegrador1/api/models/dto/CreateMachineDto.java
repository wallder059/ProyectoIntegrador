package com.example.proyectointegrador1.api.models.dto;

import com.example.proyectointegrador1.models.enums.MachineCategory;

/**
 * DTO que coincide con CreateMachineDto del backend
 */
public class CreateMachineDto {
    private String title;
    private String description;
    private MachineCategory category;
    private CategoryDataDto categoryData;
    private LocationDto location;

    public CreateMachineDto() {
        this.categoryData = new CategoryDataDto();
        this.location = new LocationDto();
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

    public CategoryDataDto getCategoryData() {
        return categoryData;
    }

    public void setCategoryData(CategoryDataDto categoryData) {
        this.categoryData = categoryData;
    }

    public LocationDto getLocation() {
        return location;
    }

    public void setLocation(LocationDto location) {
        this.location = location;
    }
}
