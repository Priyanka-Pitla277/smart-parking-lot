package com.airtribe.smartparking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingTicket;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.model.VehicleType;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ParkingTicketFactoryImplTest {

    @Test
    void createBuildsTicketUsingClockTime() {
        ParkingTicketFactoryImpl parkingTicketFactory = new ParkingTicketFactoryImpl();
        Clock fixedClock = Clock.fixed(Instant.parse("2026-07-26T10:15:30Z"), ZoneOffset.UTC);
        ReflectionTestUtils.setField(parkingTicketFactory, "clock", fixedClock);

        Vehicle vehicle = new Vehicle("KA01AA1234", VehicleType.CAR);
        ParkingSpot spot = new ParkingSpot(2, "F2-C01", SpotType.COMPACT);

        ParkingTicket ticket = parkingTicketFactory.create(vehicle, spot);

        assertThat(ticket.getVehicle()).isEqualTo(vehicle);
        assertThat(ticket.getParkingSpot()).isEqualTo(spot);
        assertThat(ticket.getCheckInTime()).isEqualTo(LocalDateTime.of(2026, 7, 26, 10, 15, 30));
        assertThat(ticket.getParkingFee()).isEqualByComparingTo("0");
    }
}
