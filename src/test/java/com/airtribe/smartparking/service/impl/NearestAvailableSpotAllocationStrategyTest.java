package com.airtribe.smartparking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NearestAvailableSpotAllocationStrategyTest {

    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @InjectMocks
    private NearestAvailableSpotAllocationStrategy strategy;

    @Test
    void allocatesCompactSpotForCarWhenAvailable() {
        ParkingSpot compactSpot = new ParkingSpot(1, "F1-C01", SpotType.COMPACT);
        when(parkingSpotRepository.findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType.COMPACT))
                .thenReturn(Optional.of(compactSpot));

        Optional<ParkingSpot> allocatedSpot = strategy.allocateSpot(VehicleType.CAR);

        assertThat(allocatedSpot).contains(compactSpot);
        verify(parkingSpotRepository, never())
                .findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType.LARGE);
    }

    @Test
    void fallsBackToLargeSpotWhenCompactSpotIsUnavailable() {
        ParkingSpot largeSpot = new ParkingSpot(2, "F2-L01", SpotType.LARGE);
        when(parkingSpotRepository.findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType.COMPACT))
                .thenReturn(Optional.empty());
        when(parkingSpotRepository.findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType.LARGE))
                .thenReturn(Optional.of(largeSpot));

        Optional<ParkingSpot> allocatedSpot = strategy.allocateSpot(VehicleType.CAR);

        assertThat(allocatedSpot).contains(largeSpot);
    }

    @Test
    void returnsEmptyWhenNoCompatibleSpotIsAvailable() {
        when(parkingSpotRepository.findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType.LARGE))
                .thenReturn(Optional.empty());

        Optional<ParkingSpot> allocatedSpot = strategy.allocateSpot(VehicleType.BUS);

        assertThat(allocatedSpot).isEmpty();
    }

    @Test
    void fallsBackAcrossMotorcycleCompatibleSpotTypes() {
        ParkingSpot largeSpot = new ParkingSpot(1, "F1-L01", SpotType.LARGE);
        when(parkingSpotRepository.findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType.MOTORCYCLE))
                .thenReturn(Optional.empty());
        when(parkingSpotRepository.findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType.COMPACT))
                .thenReturn(Optional.empty());
        when(parkingSpotRepository.findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType.LARGE))
                .thenReturn(Optional.of(largeSpot));

        Optional<ParkingSpot> allocatedSpot = strategy.allocateSpot(VehicleType.MOTORCYCLE);

        assertThat(allocatedSpot).contains(largeSpot);
    }

    @Test
    void throwsForNullVehicleType() {
        assertThatThrownBy(() -> strategy.allocateSpot(null))
                .isInstanceOf(NullPointerException.class);
        verify(parkingSpotRepository, never())
                .findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType.MOTORCYCLE);
    }
}