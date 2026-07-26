package com.airtribe.smartparking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.airtribe.smartparking.dto.ParkingAvailabilityResponse;
import com.airtribe.smartparking.model.ParkingFloor;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.repository.ParkingFloorRepository;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ParkingAvailabilityServiceImplTest {

    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @Mock
    private ParkingFloorRepository parkingFloorRepository;

    @InjectMocks
    private ParkingAvailabilityServiceImpl parkingAvailabilityService;

    @Test
    void getAvailabilityReturnsCountsForAllSpotTypes() {
        ParkingFloor floor = new ParkingFloor(1, "Ground Floor");
        when(parkingFloorRepository.findAllByOrderByFloorNumberAsc()).thenReturn(List.of(floor));
        when(parkingSpotRepository.countBySpotType(SpotType.MOTORCYCLE)).thenReturn(5L);
        when(parkingSpotRepository.countBySpotTypeAndOccupiedFalse(SpotType.MOTORCYCLE)).thenReturn(2L);
        when(parkingSpotRepository.countBySpotType(SpotType.COMPACT)).thenReturn(8L);
        when(parkingSpotRepository.countBySpotTypeAndOccupiedFalse(SpotType.COMPACT)).thenReturn(6L);
        when(parkingSpotRepository.countBySpotType(SpotType.LARGE)).thenReturn(3L);
        when(parkingSpotRepository.countBySpotTypeAndOccupiedFalse(SpotType.LARGE)).thenReturn(1L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(1, SpotType.MOTORCYCLE)).thenReturn(2L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(1, SpotType.MOTORCYCLE)).thenReturn(1L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(1, SpotType.COMPACT)).thenReturn(4L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(1, SpotType.COMPACT)).thenReturn(3L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(1, SpotType.LARGE)).thenReturn(1L);
        when(parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(1, SpotType.LARGE)).thenReturn(0L);

        ParkingAvailabilityResponse response = parkingAvailabilityService.getAvailability();

        assertThat(response.getOverallAvailability()).hasSize(3);
        assertThat(response.getFloorAvailability()).hasSize(1);
        assertThat(response.getFloorAvailability().get(0).getAvailability()).hasSize(3);
    }

    @Test
    void getAvailabilityReturnsEmptyFloorSummaryWhenNoFloorsConfigured() {
        when(parkingFloorRepository.findAllByOrderByFloorNumberAsc()).thenReturn(Collections.emptyList());
        for (SpotType spotType : SpotType.values()) {
            when(parkingSpotRepository.countBySpotType(spotType)).thenReturn(0L);
            when(parkingSpotRepository.countBySpotTypeAndOccupiedFalse(spotType)).thenReturn(0L);
        }

        ParkingAvailabilityResponse response = parkingAvailabilityService.getAvailability();

        assertThat(response.getOverallAvailability()).hasSize(3);
        assertThat(response.getOverallAvailability())
                .allSatisfy(summary -> assertThat(summary.getAvailableSpots()).isZero());
        assertThat(response.getFloorAvailability()).isEmpty();
    }
}
