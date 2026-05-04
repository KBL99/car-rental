package com.carrental.viewmodel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DashboardTripView {

    private final String vehicleDisplayName;
    private final String customerName;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private final int distanceTravelled;
    private final BigDecimal basePackagePrice;

    public DashboardTripView(String vehicleDisplayName, String customerName, LocalDateTime startDateTime,
                             LocalDateTime endDateTime, int distanceTravelled, BigDecimal basePackagePrice) {
        this.vehicleDisplayName = vehicleDisplayName;
        this.customerName = customerName;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.distanceTravelled = distanceTravelled;
        this.basePackagePrice = basePackagePrice;
    }

    public String getVehicleDisplayName() {
        return vehicleDisplayName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public int getDistanceTravelled() {
        return distanceTravelled;
    }

    public BigDecimal getBasePackagePrice() {
        return basePackagePrice;
    }
}