package com.airtribe.smartparking.service.impl;

import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import com.airtribe.smartparking.service.SpotAllocationStrategy;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NearestAvailableSpotAllocationStrategy implements SpotAllocationStrategy {

    private static final Map<VehicleType, List<SpotType>> COMPATIBLE_SPOT_TYPES = Map.of(
            VehicleType.MOTORCYCLE, List.of(SpotType.MOTORCYCLE, SpotType.COMPACT, SpotType.LARGE),
            VehicleType.CAR, List.of(SpotType.COMPACT, SpotType.LARGE),
            VehicleType.BUS, List.of(SpotType.LARGE));

    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    @Override
    public Optional<ParkingSpot> allocateSpot(VehicleType vehicleType) {
        for (SpotType spotType : COMPATIBLE_SPOT_TYPES.getOrDefault(vehicleType, List.of())) {
            Optional<ParkingSpot> parkingSpot = parkingSpotRepository
                    .findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(spotType);
            if (parkingSpot.isPresent()) {
                return parkingSpot;
            }
        }
        return Optional.empty();
    }
}