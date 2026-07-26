package com.airtribe.smartparking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.airtribe.smartparking.dto.CheckInRequest;
import com.airtribe.smartparking.dto.ParkingTicketResponse;
import com.airtribe.smartparking.exception.ParkingLotFullException;
import com.airtribe.smartparking.exception.VehicleAlreadyParkedException;
import com.airtribe.smartparking.mapper.ParkingResponseMapper;
import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingTicket;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import com.airtribe.smartparking.repository.ParkingTicketRepository;
import com.airtribe.smartparking.service.ParkingTicketFactory;
import com.airtribe.smartparking.service.SpotAllocationStrategy;
import com.airtribe.smartparking.service.VehicleRegistryService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ParkingCheckInServiceImplTest {

    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @Mock
    private ParkingTicketRepository parkingTicketRepository;

    @Mock
    private VehicleRegistryService vehicleRegistryService;

    @Mock
    private SpotAllocationStrategy spotAllocationStrategy;

    @Mock
    private ParkingTicketFactory parkingTicketFactory;

    @Mock
    private ParkingResponseMapper parkingResponseMapper;

    @InjectMocks
    private ParkingCheckInServiceImpl parkingCheckInService;

    @Test
    void checkInCreatesTicketWhenSpotIsAvailable() {
        CheckInRequest request = new CheckInRequest("KA01AA1234", VehicleType.CAR);
        ParkingSpot spot = new ParkingSpot(1, "F1-C01", SpotType.COMPACT);
        Vehicle vehicle = new Vehicle("KA01AA1234", VehicleType.CAR);
        ParkingTicket ticket = new ParkingTicket(vehicle, spot, LocalDateTime.of(2026, 7, 26, 10, 15));
        ParkingTicketResponse expectedResponse = new ParkingTicketResponse(
                null,
                "KA01AA1234",
                VehicleType.CAR,
                "F1-C01",
                1,
                ticket.getCheckInTime());

        when(parkingTicketRepository.existsByVehicleRegistrationNumberAndCheckOutTimeIsNull("KA01AA1234"))
                .thenReturn(false);
        when(spotAllocationStrategy.allocateSpot(VehicleType.CAR)).thenReturn(Optional.of(spot));
        when(vehicleRegistryService.findOrCreate("KA01AA1234", VehicleType.CAR)).thenReturn(vehicle);
        when(parkingTicketFactory.create(vehicle, spot)).thenReturn(ticket);
        when(parkingTicketRepository.save(ticket)).thenReturn(ticket);
        when(parkingResponseMapper.toTicketResponse(ticket)).thenReturn(expectedResponse);

        ParkingTicketResponse actualResponse = parkingCheckInService.checkIn(request);

        assertThat(actualResponse).isSameAs(expectedResponse);
        assertThat(spot.isOccupied()).isTrue();
        verify(parkingSpotRepository).save(spot);
    }

    @Test
    void checkInRejectsVehicleThatAlreadyHasActiveTicket() {
        CheckInRequest request = new CheckInRequest("KA01AA1234", VehicleType.CAR);
        when(parkingTicketRepository.existsByVehicleRegistrationNumberAndCheckOutTimeIsNull("KA01AA1234"))
                .thenReturn(true);

        assertThatThrownBy(() -> parkingCheckInService.checkIn(request))
                .isInstanceOf(VehicleAlreadyParkedException.class)
                .hasMessage("Vehicle is already parked: KA01AA1234");

        verify(spotAllocationStrategy, never()).allocateSpot(VehicleType.CAR);
        verify(parkingSpotRepository, never()).save(any(ParkingSpot.class));
    }

    @Test
    void checkInThrowsWhenNoCompatibleSpotIsAvailable() {
        CheckInRequest request = new CheckInRequest("KA01AA1234", VehicleType.BUS);
        when(parkingTicketRepository.existsByVehicleRegistrationNumberAndCheckOutTimeIsNull("KA01AA1234"))
                .thenReturn(false);
        when(spotAllocationStrategy.allocateSpot(VehicleType.BUS)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parkingCheckInService.checkIn(request))
                .isInstanceOf(ParkingLotFullException.class)
                .hasMessage("No parking spot available for vehicle type: BUS");

        verify(vehicleRegistryService, never()).findOrCreate("KA01AA1234", VehicleType.BUS);
        verify(parkingSpotRepository, never()).save(any(ParkingSpot.class));
    }
}
