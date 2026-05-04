package com.carrental.viewmodel;

public class DashboardVehicleView {

    private final String make;
    private final String model;
    private final String licensePlate;
    private final boolean available;

    public DashboardVehicleView(String make, String model, String licensePlate, boolean available) {
        this.make = make;
        this.model = model;
        this.licensePlate = licensePlate;
        this.available = available;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public boolean isAvailable() {
        return available;
    }
}