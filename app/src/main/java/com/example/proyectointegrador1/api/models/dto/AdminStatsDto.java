package com.example.proyectointegrador1.api.models.dto;

import java.math.BigDecimal;

/**
 * DTO que coincide con AdminStatsDto del backend
 */
public class AdminStatsDto {
    private Integer totalUsers;
    private Integer totalProviders;
    private Integer totalRenters;
    private Integer totalMachines;
    private Integer totalBookings;
    private Integer pendingVerifications;
    private BigDecimal totalRevenue;

    public AdminStatsDto() {
    }

    public Integer getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Integer totalUsers) {
        this.totalUsers = totalUsers;
    }

    public Integer getTotalProviders() {
        return totalProviders;
    }

    public void setTotalProviders(Integer totalProviders) {
        this.totalProviders = totalProviders;
    }

    public Integer getTotalRenters() {
        return totalRenters;
    }

    public void setTotalRenters(Integer totalRenters) {
        this.totalRenters = totalRenters;
    }

    public Integer getTotalMachines() {
        return totalMachines;
    }

    public void setTotalMachines(Integer totalMachines) {
        this.totalMachines = totalMachines;
    }

    public Integer getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(Integer totalBookings) {
        this.totalBookings = totalBookings;
    }

    public Integer getPendingVerifications() {
        return pendingVerifications;
    }

    public void setPendingVerifications(Integer pendingVerifications) {
        this.pendingVerifications = pendingVerifications;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
