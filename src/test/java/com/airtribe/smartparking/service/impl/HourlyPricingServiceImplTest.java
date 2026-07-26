package com.airtribe.smartparking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.airtribe.smartparking.model.VehicleType;
import org.junit.jupiter.api.Test;

class HourlyPricingServiceImplTest {

    private final HourlyPricingServiceImpl hourlyPricingService = new HourlyPricingServiceImpl();

    @Test
    void returnsHourlyPriceForMotorcycle() {
        assertThat(hourlyPricingService.getHourlyPrice(VehicleType.MOTORCYCLE))
                .isEqualByComparingTo("10.00");
    }

    @Test
    void returnsHourlyPriceForCar() {
        assertThat(hourlyPricingService.getHourlyPrice(VehicleType.CAR))
                .isEqualByComparingTo("20.00");
    }

    @Test
    void returnsHourlyPriceForBus() {
        assertThat(hourlyPricingService.getHourlyPrice(VehicleType.BUS))
                .isEqualByComparingTo("50.00");
    }

    @Test
    void rejectsNullVehicleType() {
        assertThatThrownBy(() -> hourlyPricingService.getHourlyPrice(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Vehicle type is required");
    }
}
