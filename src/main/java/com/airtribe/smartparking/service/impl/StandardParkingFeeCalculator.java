package com.airtribe.smartparking.service.impl;

import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.service.ParkingFeeCalculator;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class StandardParkingFeeCalculator implements ParkingFeeCalculator {

    @Override
    public BigDecimal calculate(VehicleType vehicleType, LocalDateTime checkInTime, LocalDateTime checkOutTime) {
        if (checkOutTime.isBefore(checkInTime)) {
            throw new IllegalArgumentException("Check-out time cannot be before check-in time");
        }

        long parkedMinutes = Math.max(1, Duration.between(checkInTime, checkOutTime).toMinutes());
        long billedHours = (parkedMinutes + 59) / 60;
        return vehicleType.getHourlyRate().multiply(BigDecimal.valueOf(billedHours));
    }
}