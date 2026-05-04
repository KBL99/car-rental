package com.carrental.viewmodel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ActiveRentalView {

    private final String tripId;
    private final String vehicleDisplayName;
    private final String customerName;
    private final LocalDateTime startDateTime;
    private final LocalDateTime expectedReturnDateTime;
    private final int rentalHours;
    private final BigDecimal estimatedPrice;

    public ActiveRentalView(String tripId, String vehicleDisplayName, String customerName, LocalDateTime startDateTime,
                            LocalDateTime expectedReturnDateTime, int rentalHours, BigDecimal estimatedPrice) {
        this.tripId = tripId;
        this.vehicleDisplayName = vehicleDisplayName;
        this.customerName = customerName;
        this.startDateTime = startDateTime;
        this.expectedReturnDateTime = expectedReturnDateTime;
        this.rentalHours = rentalHours;
        this.estimatedPrice = estimatedPrice;
    }

    public String getTripId() {
        return tripId;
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

    public LocalDateTime getExpectedReturnDateTime() {
        return expectedReturnDateTime;
    }

    public int getRentalHours() {
        return rentalHours;
    }

    public BigDecimal getEstimatedPrice() {
        return estimatedPrice;
    }
}