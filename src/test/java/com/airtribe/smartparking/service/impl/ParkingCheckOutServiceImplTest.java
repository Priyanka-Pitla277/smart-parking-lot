package com.airtribe.smartparking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.airtribe.smartparking.dto.CheckOutResponse;
import com.airtribe.smartparking.exception.ActiveTicketNotFoundException;
import com.airtribe.smartparking.mapper.ParkingResponseMapper;
import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingTicket;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import com.airtribe.smartparking.repository.ParkingTicketRepository;
import com.airtribe.smartparking.service.ParkingFeeCalculator;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ParkingCheckOutServiceImplTest {

    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @Mock
    private ParkingTicketRepository parkingTicketRepository;

    @Mock
    private ParkingFeeCalculator parkingFeeCalculator;

    @Mock
    private ParkingResponseMapper parkingResponseMapper;

    @Mock
    private Clock clock;

    @InjectMocks
    private ParkingCheckOutServiceImpl parkingCheckOutService;

    @Test
    void checkOutCompletesTicketAndReleasesSpot() {
        Vehicle vehicle = new Vehicle("KA01AA1234", VehicleType.CAR);
        ParkingSpot spot = new ParkingSpot(1, "F1-C01", SpotType.COMPACT);
        spot.occupy();
        ParkingTicket ticket = new ParkingTicket(vehicle, spot, LocalDateTime.of(2026, 7, 26, 8, 0));

        when(clock.instant()).thenReturn(Instant.parse("2026-07-26T10:15:30Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        CheckOutResponse expectedResponse = new CheckOutResponse(
                null,
                "KA01AA1234",
                ticket.getCheckInTime(),
                LocalDateTime.of(2026, 7, 26, 10, 15, 30),
                new BigDecimal("60.00"),
                "F1-C01");

        when(parkingTicketRepository.findByIdAndCheckOutTimeIsNull(7L)).thenReturn(Optional.of(ticket));
        when(parkingFeeCalculator.calculate(VehicleType.CAR, ticket.getCheckInTime(), LocalDateTime.of(2026, 7, 26, 10, 15, 30)))
                .thenReturn(new BigDecimal("60.00"));
        when(parkingSpotRepository.save(spot)).thenReturn(spot);
        when(parkingTicketRepository.save(ticket)).thenReturn(ticket);
        when(parkingResponseMapper.toCheckOutResponse(ticket)).thenReturn(expectedResponse);

        CheckOutResponse actualResponse = parkingCheckOutService.checkOut(7L);

        assertThat(actualResponse).isSameAs(expectedResponse);
        assertThat(spot.isOccupied()).isFalse();
        assertThat(ticket.getCheckOutTime()).isEqualTo(LocalDateTime.of(2026, 7, 26, 10, 15, 30));
        assertThat(ticket.getParkingFee()).isEqualByComparingTo("60.00");
    }

    @Test
    void checkOutThrowsWhenActiveTicketIsMissing() {
        when(parkingTicketRepository.findByIdAndCheckOutTimeIsNull(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parkingCheckOutService.checkOut(7L))
                .isInstanceOf(ActiveTicketNotFoundException.class)
                .hasMessage("No active parking ticket found for id: 7");

        verify(parkingFeeCalculator, never()).calculate(any(), any(), any());
        verify(parkingSpotRepository, never()).save(any(ParkingSpot.class));
    }

    @Test
    void checkOutPropagatesFeeCalculationErrors() {
        Vehicle vehicle = new Vehicle("KA01AA1234", VehicleType.CAR);
        ParkingSpot spot = new ParkingSpot(1, "F1-C01", SpotType.COMPACT);
        ParkingTicket ticket = new ParkingTicket(vehicle, spot, LocalDateTime.of(2026, 7, 26, 8, 0));

        when(clock.instant()).thenReturn(Instant.parse("2026-07-26T10:15:30Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
        when(parkingTicketRepository.findByIdAndCheckOutTimeIsNull(9L)).thenReturn(Optional.of(ticket));
        when(parkingFeeCalculator.calculate(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("Check-out time cannot be before check-in time"));

        assertThatThrownBy(() -> parkingCheckOutService.checkOut(9L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Check-out time cannot be before check-in time");

        verify(parkingSpotRepository, never()).save(any(ParkingSpot.class));
    }
}
