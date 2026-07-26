package com.airtribe.smartparking.service.impl;

import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.service.HourlyPricingService;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class HourlyPricingServiceImpl implements HourlyPricingService {

    @Override
    public BigDecimal getHourlyPrice(VehicleType vehicleType) {
        if (vehicleType == null) {
            throw new IllegalArgumentException("Vehicle type is required");
        }
        return vehicleType.getHourlyRate();
    }
}
