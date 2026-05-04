package com.carrental.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Trip {

    private String id;
    private String vehicleId;
    private String customerId;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private Integer startOdometer;
    private Integer endOdometer;
    private BigDecimal basePackagePrice;

    public Trip() {
    }

    public Trip(String id, String vehicleId, String customerId, LocalDateTime startDateTime, LocalDateTime endDateTime,
                Integer startOdometer, Integer endOdometer, BigDecimal basePackagePrice) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.startOdometer = startOdometer;
        this.endOdometer = endOdometer;
        this.basePackagePrice = basePackagePrice;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public void setEndDateTime(LocalDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }

    public Integer getStartOdometer() {
        return startOdometer;
    }

    public void setStartOdometer(Integer startOdometer) {
        this.startOdometer = startOdometer;
    }

    public Integer getEndOdometer() {
        return endOdometer;
    }

    public void setEndOdometer(Integer endOdometer) {
        this.endOdometer = endOdometer;
    }

    public BigDecimal getBasePackagePrice() {
        return basePackagePrice;
    }

    public void setBasePackagePrice(BigDecimal basePackagePrice) {
        this.basePackagePrice = basePackagePrice;
    }
}