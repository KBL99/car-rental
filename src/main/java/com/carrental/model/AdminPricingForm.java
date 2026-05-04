package com.carrental.model;

import java.math.BigDecimal;

public class AdminPricingForm {

    private String packageName;
    private Integer durationHours;
    private Integer includedKilometers;
    private BigDecimal price;

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public Integer getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(Integer durationHours) {
        this.durationHours = durationHours;
    }

    public Integer getIncludedKilometers() {
        return includedKilometers;
    }

    public void setIncludedKilometers(Integer includedKilometers) {
        this.includedKilometers = includedKilometers;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}