package com.airtribe.smartparking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.airtribe.smartparking.dto.CheckInRequest;
import com.airtribe.smartparking.dto.CheckOutResponse;
import com.airtribe.smartparking.dto.ParkingAvailabilityResponse;
import com.airtribe.smartparking.dto.ParkingTicketResponse;
import com.airtribe.smartparking.mapper.impl.ParkingResponseMapperImpl;
import com.airtribe.smartparking.model.ParkingFloor;
import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingTicket;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.repository.ParkingFloorRepository;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import com.airtribe.smartparking.repository.ParkingTicketRepository;
import com.airtribe.smartparking.repository.VehicleRepository;
import com.airtribe.smartparking.service.impl.ParkingTicketFactoryImpl;
import com.airtribe.smartparking.service.impl.ParkingAvailabilityServiceImpl;
import com.airtribe.smartparking.service.impl.ParkingCheckInServiceImpl;
import com.airtribe.smartparking.service.impl.ParkingCheckOutServiceImpl;
import com.airtribe.smartparking.service.impl.VehicleRegistryServiceImpl;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {

    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @Mock
    private ParkingFloorRepository parkingFloorRepository;

    @Mock
    private ParkingTicketRepository parkingTicketRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private SpotAllocationStrategy spotAllocationStrategy;

    @Mock
    private ParkingFeeCalculator parkingFeeCalculator;

    @Test
    void checkInAllocatesSpotAndCreatesTicket() {
        ParkingCheckInService parkingService = createCheckInService();
        CheckInRequest request = new CheckInRequest("KA01AA1234", VehicleType.CAR);
        ParkingSpot spot = new ParkingSpot(1, "F1-C01", SpotType.COMPACT);

        when(parkingTicketRepository.existsByVehicleRegistrationNumberAndCheckOutTimeIsNull("KA01AA1234"))
                .thenReturn(false);
        when(spotAllocationStrategy.allocateSpot(VehicleType.CAR)).thenReturn(Optional.of(spot));
        when(vehicleRepository.findByRegistrationNumber("KA01AA1234")).thenReturn(Optional.empty());
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(parkingSpotRepository.save(any(ParkingSpot.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(parkingTicketRepository.save(any(ParkingTicket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ParkingTicketResponse response = parkingService.checkIn(request);

        assertThat(response.getRegistrationNumber()).isEqualTo("KA01AA1234");
        assertThat(response.getVehicleType()).isEqualTo(VehicleType.CAR);
        assertThat(response.getSpotNumber()).isEqualTo("F1-C01");
        assertThat(response.getFloorNumber()).isEqualTo(1);
        assertThat(response.getCheckInTime()).isEqualTo(LocalDateTime.of(2026, 7, 26, 10, 15, 30));
        assertThat(spot.isOccupied()).isTrue();

        ArgumentCaptor<ParkingTicket> ticketCaptor = ArgumentCaptor.forClass(ParkingTicket.class);
        verify(parkingTicketRepository).save(ticketCaptor.capture());
        assertThat(ticketCaptor.getValue().getVehicle().getRegistrationNumber()).isEqualTo("KA01AA1234");
    }

    @Test
    void checkOutReleasesSpotAndCalculatesFee() {
        ParkingCheckOutService parkingService = createCheckOutService();
        Vehicle vehicle = new Vehicle("KA01AA1234", VehicleType.CAR);
        ParkingSpot spot = new ParkingSpot(1, "F1-C01", SpotType.COMPACT);
        spot.occupy();
        ParkingTicket ticket = new ParkingTicket(vehicle, spot, LocalDateTime.of(2026, 7, 26, 8, 0, 0));

        when(parkingTicketRepository.findByIdAndCheckOutTimeIsNull(7L)).thenReturn(Optional.of(ticket));
        when(parkingFeeCalculator.calculate(VehicleType.CAR, ticket.getCheckInTime(), LocalDateTime.of(2026, 7, 26, 10, 15, 30)))
                .thenReturn(new BigDecimal("60.00"));
        when(parkingSpotRepository.save(any(ParkingSpot.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(parkingTicketRepository.save(any(ParkingTicket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CheckOutResponse response = parkingService.checkOut(7L);

        assertThat(response.getRegistrationNumber()).isEqualTo("KA01AA1234");
        assertThat(response.getSpotNumber()).isEqualTo("F1-C01");
        assertThat(response.getParkingFee()).isEqualByComparingTo("60.00");
        assertThat(response.getCheckOutTime()).isEqualTo(LocalDateTime.of(2026, 7, 26, 10, 15, 30));
        assertThat(spot.isOccupied()).isFalse();
    }

    @Test
    void getAvailabilityReturnsOverallAndFloorLevelSummary() {
        ParkingAvailabilityService parkingService = createAvailabilityService();
        ParkingFloor floorOne = new ParkingFloor(1, "Ground Floor");
        ParkingFloor floorTwo = new ParkingFloor(2, "First Floor");

        when(parkingSpotRepository.countBySpotType(SpotType.MOTORCYCLE)).thenReturn(10L);
        when(parkingSpotRepository.countBySpotTypeAndOccupiedFalse(SpotType.MOTORCYCLE)).thenReturn(8L);
        when(parkingSpotRepository.countBySpotType(SpotType.COMPACT)).thenReturn(20L);
        when(parkingSpotRepository.countBySpotTypeAndOccupiedFalse(SpotType.COMPACT)).thenReturn(14L);
        when(parkingSpotRepository.countBySpotType(SpotType.LARGE)).thenReturn(6L);
        when(parkingSpotRepository.countBySpotTypeAndOccupiedFalse(SpotType.LARGE)).thenReturn(3L);

        when(parkingFloorRepository.findAllByOrderByFloorNumberAsc()).thenReturn(List.of(floorOne, floorTwo));

        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(1, SpotType.MOTORCYCLE)).thenReturn(5L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(1, SpotType.MOTORCYCLE)).thenReturn(4L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(1, SpotType.COMPACT)).thenReturn(10L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(1, SpotType.COMPACT)).thenReturn(7L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(1, SpotType.LARGE)).thenReturn(3L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(1, SpotType.LARGE)).thenReturn(2L);

        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(2, SpotType.MOTORCYCLE)).thenReturn(5L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(2, SpotType.MOTORCYCLE)).thenReturn(4L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(2, SpotType.COMPACT)).thenReturn(10L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(2, SpotType.COMPACT)).thenReturn(7L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(2, SpotType.LARGE)).thenReturn(3L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(2, SpotType.LARGE)).thenReturn(1L);

        ParkingAvailabilityResponse response = parkingService.getAvailability();

        assertThat(response.getOverallAvailability()).hasSize(3);
        assertThat(response.getFloorAvailability()).hasSize(2);
        assertThat(response.getFloorAvailability().get(0).getFloorNumber()).isEqualTo(1);
        assertThat(response.getFloorAvailability().get(0).getFloorName()).isEqualTo("Ground Floor");
        assertThat(response.getFloorAvailability().get(0).getAvailability()).hasSize(3);
    }

    private ParkingCheckInService createCheckInService() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-07-26T10:15:30Z"), ZoneOffset.UTC);
        ParkingCheckInServiceImpl parkingService = new ParkingCheckInServiceImpl();
        ReflectionTestUtils.setField(parkingService, "parkingSpotRepository", parkingSpotRepository);
        ReflectionTestUtils.setField(parkingService, "parkingTicketRepository", parkingTicketRepository);
        ReflectionTestUtils.setField(parkingService, "spotAllocationStrategy", spotAllocationStrategy);
        ReflectionTestUtils.setField(parkingService, "vehicleRegistryService", createVehicleRegistryService());
        ReflectionTestUtils.setField(parkingService, "parkingTicketFactory", createParkingTicketFactory(fixedClock));
        ReflectionTestUtils.setField(parkingService, "parkingResponseMapper", new ParkingResponseMapperImpl());
        return parkingService;
    }

    private ParkingCheckOutService createCheckOutService() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-07-26T10:15:30Z"), ZoneOffset.UTC);
        ParkingCheckOutServiceImpl parkingService = new ParkingCheckOutServiceImpl();
        ReflectionTestUtils.setField(parkingService, "parkingSpotRepository", parkingSpotRepository);
        ReflectionTestUtils.setField(parkingService, "parkingTicketRepository", parkingTicketRepository);
        ReflectionTestUtils.setField(parkingService, "parkingFeeCalculator", parkingFeeCalculator);
        ReflectionTestUtils.setField(parkingService, "clock", fixedClock);
        ReflectionTestUtils.setField(parkingService, "parkingResponseMapper", new ParkingResponseMapperImpl());
        return parkingService;
    }

    private ParkingAvailabilityService createAvailabilityService() {
        ParkingAvailabilityServiceImpl parkingService = new ParkingAvailabilityServiceImpl();
        ReflectionTestUtils.setField(parkingService, "parkingSpotRepository", parkingSpotRepository);
        ReflectionTestUtils.setField(parkingService, "parkingFloorRepository", parkingFloorRepository);
        return parkingService;
    }

    private VehicleRegistryServiceImpl createVehicleRegistryService() {
        VehicleRegistryServiceImpl vehicleRegistryService = new VehicleRegistryServiceImpl();
        ReflectionTestUtils.setField(vehicleRegistryService, "vehicleRepository", vehicleRepository);
        return vehicleRegistryService;
    }

    private ParkingTicketFactoryImpl createParkingTicketFactory(Clock fixedClock) {
        ParkingTicketFactoryImpl parkingTicketFactory = new ParkingTicketFactoryImpl();
        ReflectionTestUtils.setField(parkingTicketFactory, "clock", fixedClock);
        return parkingTicketFactory;
    }
}