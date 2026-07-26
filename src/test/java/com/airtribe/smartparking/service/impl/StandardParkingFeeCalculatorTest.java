package com.airtribe.smartparking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.airtribe.smartparking.model.VehicleType;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class StandardParkingFeeCalculatorTest {

    private final StandardParkingFeeCalculator calculator = new StandardParkingFeeCalculator();

    @Test
    void chargesMinimumOneHourForMotorcycle() {
        LocalDateTime checkInTime = LocalDateTime.of(2026, 7, 26, 10, 0, 0);
        LocalDateTime checkOutTime = LocalDateTime.of(2026, 7, 26, 10, 0, 0);

        assertThat(calculator.calculate(VehicleType.MOTORCYCLE, checkInTime, checkOutTime))
                .isEqualByComparingTo("10.00");
    }

    @Test
    void roundsUpPartialHoursForCar() {
        LocalDateTime checkInTime = LocalDateTime.of(2026, 7, 26, 8, 0, 0);
        LocalDateTime checkOutTime = LocalDateTime.of(2026, 7, 26, 10, 5, 0);

        assertThat(calculator.calculate(VehicleType.CAR, checkInTime, checkOutTime))
                .isEqualByComparingTo("60.00");
    }

    @Test
    void calculatesExactHoursForBus() {
        LocalDateTime checkInTime = LocalDateTime.of(2026, 7, 26, 8, 0, 0);
        LocalDateTime checkOutTime = LocalDateTime.of(2026, 7, 26, 11, 0, 0);

        assertThat(calculator.calculate(VehicleType.BUS, checkInTime, checkOutTime))
                .isEqualByComparingTo("150.00");
    }

    @Test
    void rejectsCheckOutBeforeCheckIn() {
        LocalDateTime checkInTime = LocalDateTime.of(2026, 7, 26, 10, 0, 0);
        LocalDateTime checkOutTime = LocalDateTime.of(2026, 7, 26, 9, 59, 0);

        assertThatThrownBy(() -> calculator.calculate(VehicleType.BUS, checkInTime, checkOutTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Check-out time cannot be before check-in time");
    }

    @Test
    void rejectsNullVehicleType() {
        LocalDateTime checkInTime = LocalDateTime.of(2026, 7, 26, 10, 0, 0);
        LocalDateTime checkOutTime = LocalDateTime.of(2026, 7, 26, 11, 0, 0);

        assertThatThrownBy(() -> calculator.calculate(null, checkInTime, checkOutTime))
                .isInstanceOf(NullPointerException.class);
    }
}