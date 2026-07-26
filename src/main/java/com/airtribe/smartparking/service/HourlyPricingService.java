package com.airtribe.smartparking.service;

import com.airtribe.smartparking.model.VehicleType;
import java.math.BigDecimal;

public interface HourlyPricingService {

    BigDecimal getHourlyPrice(VehicleType vehicleType);
}
