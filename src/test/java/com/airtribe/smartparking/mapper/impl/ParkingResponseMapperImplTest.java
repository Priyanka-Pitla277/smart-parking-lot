package com.airtribe.smartparking.mapper.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.airtribe.smartparking.dto.CheckOutResponse;
import com.airtribe.smartparking.dto.ParkingTicketResponse;
import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingTicket;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.model.VehicleType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ParkingResponseMapperImplTest {

    private final ParkingResponseMapperImpl parkingResponseMapper = new ParkingResponseMapperImpl();

    @Test
    void toTicketResponseMapsAllFields() {
        ParkingTicket ticket = buildTicket();

        ParkingTicketResponse response = parkingResponseMapper.toTicketResponse(ticket);

        assertThat(response.getRegistrationNumber()).isEqualTo("KA01AA1234");
        assertThat(response.getVehicleType()).isEqualTo(VehicleType.CAR);
        assertThat(response.getSpotNumber()).isEqualTo("F1-C01");
        assertThat(response.getFloorNumber()).isEqualTo(1);
        assertThat(response.getCheckInTime()).isEqualTo(LocalDateTime.of(2026, 7, 26, 8, 0));
    }

    @Test
    void toCheckOutResponseMapsAllFields() {
        ParkingTicket ticket = buildTicket();
        ticket.completeCheckOut(LocalDateTime.of(2026, 7, 26, 10, 0), new BigDecimal("40.00"));

        CheckOutResponse response = parkingResponseMapper.toCheckOutResponse(ticket);

        assertThat(response.getRegistrationNumber()).isEqualTo("KA01AA1234");
        assertThat(response.getCheckInTime()).isEqualTo(LocalDateTime.of(2026, 7, 26, 8, 0));
        assertThat(response.getCheckOutTime()).isEqualTo(LocalDateTime.of(2026, 7, 26, 10, 0));
        assertThat(response.getParkingFee()).isEqualByComparingTo("40.00");
        assertThat(response.getSpotNumber()).isEqualTo("F1-C01");
    }

    @Test
    void toTicketResponseThrowsForNullTicket() {
        assertThatThrownBy(() -> parkingResponseMapper.toTicketResponse(null))
                .isInstanceOf(NullPointerException.class);
    }

    private ParkingTicket buildTicket() {
        Vehicle vehicle = new Vehicle("KA01AA1234", VehicleType.CAR);
        ParkingSpot spot = new ParkingSpot(1, "F1-C01", SpotType.COMPACT);
        return new ParkingTicket(vehicle, spot, LocalDateTime.of(2026, 7, 26, 8, 0));
    }
}
