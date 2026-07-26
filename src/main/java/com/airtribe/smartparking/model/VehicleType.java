package com.airtribe.smartparking.model;

import java.math.BigDecimal;

public enum VehicleType {
    MOTORCYCLE(new BigDecimal("10.00")),
    CAR(new BigDecimal("20.00")),
    BUS(new BigDecimal("50.00"));

    private final BigDecimal hourlyRate;

    VehicleType(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }
}