package com.airtribe.smartparking.dto;

import com.airtribe.smartparking.model.VehicleType;
import java.math.BigDecimal;

public class HourlyPriceResponse {

    private VehicleType vehicleType;
    private BigDecimal hourlyPrice;

    public HourlyPriceResponse() {
    }

    public HourlyPriceResponse(VehicleType vehicleType, BigDecimal hourlyPrice) {
        this.vehicleType = vehicleType;
        this.hourlyPrice = hourlyPrice;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public BigDecimal getHourlyPrice() {
        return hourlyPrice;
    }

    public void setHourlyPrice(BigDecimal hourlyPrice) {
        this.hourlyPrice = hourlyPrice;
    }
}
