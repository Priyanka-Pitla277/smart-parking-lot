package com.airtribe.smartparking.service;

import com.airtribe.smartparking.model.VehicleType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ParkingFeeCalculator {

    BigDecimal calculate(VehicleType vehicleType, LocalDateTime checkInTime, LocalDateTime checkOutTime);
}