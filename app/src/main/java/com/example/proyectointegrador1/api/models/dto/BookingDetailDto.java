package com.example.proyectointegrador1.api.models.dto;

import java.math.BigDecimal;
import java.util.Date;

/**
 * DTO que coincide con BookingDetailDto del backend
 */
public class BookingDetailDto {
    private String id;
    private String machineId;
    private String machineTitle;
    private String machinePhoto;
    private String renterId;
    private String renterName;
    private String providerId;
    private String providerName;
    private Date start;
    private Date end;
    private String status; // BookingStatus como string
    private BigDecimal totalPrice;
    private CheckDataDto checkin;
    private CheckDataDto checkout;
    private Date createdAt;

    public BookingDetailDto() {
    }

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

    public String getMachineTitle() {
        return machineTitle;
    }

    public void setMachineTitle(String machineTitle) {
        this.machineTitle = machineTitle;
    }

    public String getMachinePhoto() {
        return machinePhoto;
    }

    public void setMachinePhoto(String machinePhoto) {
        this.machinePhoto = machinePhoto;
    }

    public String getRenterId() {
        return renterId;
    }

    public void setRenterId(String renterId) {
        this.renterId = renterId;
    }

    public String getRenterName() {
        return renterName;
    }

    public void setRenterName(String renterName) {
        this.renterName = renterName;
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

    public Date getStart() {
        return start;
    }

    public void setStart(Date start) {
        this.start = start;
    }

    public Date getEnd() {
        return end;
    }

    public void setEnd(Date end) {
        this.end = end;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public CheckDataDto getCheckin() {
        return checkin;
    }

    public void setCheckin(CheckDataDto checkin) {
        this.checkin = checkin;
    }

    public CheckDataDto getCheckout() {
        return checkout;
    }

    public void setCheckout(CheckDataDto checkout) {
        this.checkout = checkout;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
