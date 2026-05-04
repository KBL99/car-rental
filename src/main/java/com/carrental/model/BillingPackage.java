package com.carrental.model;

import java.math.BigDecimal;

public class BillingPackage {

    private String id;
    private String packageName;
    private int durationHours;
    private int includedKilometers;
    private BigDecimal price;

    public BillingPackage() {
    }

    public BillingPackage(String id, String packageName, int durationHours, int includedKilometers, BigDecimal price) {
        this.id = id;
        this.packageName = packageName;
        this.durationHours = durationHours;
        this.includedKilometers = includedKilometers;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(int durationHours) {
        this.durationHours = durationHours;
    }

    public int getIncludedKilometers() {
        return includedKilometers;
    }

    public void setIncludedKilometers(int includedKilometers) {
        this.includedKilometers = includedKilometers;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}