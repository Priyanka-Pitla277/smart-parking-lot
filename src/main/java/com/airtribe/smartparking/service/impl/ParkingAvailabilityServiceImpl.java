package com.airtribe.smartparking.service.impl;

import com.airtribe.smartparking.dto.AvailabilitySummary;
import com.airtribe.smartparking.dto.FloorAvailabilitySummary;
import com.airtribe.smartparking.dto.ParkingAvailabilityResponse;
import com.airtribe.smartparking.model.ParkingFloor;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.repository.ParkingFloorRepository;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import com.airtribe.smartparking.service.ParkingAvailabilityService;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingAvailabilityServiceImpl implements ParkingAvailabilityService {

    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    @Autowired
    private ParkingFloorRepository parkingFloorRepository;

    public ParkingAvailabilityServiceImpl() {
    }

    @Override
    @Transactional(readOnly = true)
    public ParkingAvailabilityResponse getAvailability() {
        List<AvailabilitySummary> overallAvailability = Arrays.stream(SpotType.values())
                .map(spotType -> new AvailabilitySummary(
                        spotType,
                        parkingSpotRepository.countBySpotType(spotType),
                        parkingSpotRepository.countBySpotTypeAndOccupiedFalse(spotType)))
                .toList();

        List<FloorAvailabilitySummary> floorAvailability = parkingFloorRepository.findAllByOrderByFloorNumberAsc()
                .stream()
                .map(this::toFloorAvailabilitySummary)
                .toList();

        return new ParkingAvailabilityResponse(overallAvailability, floorAvailability);
    }

    private FloorAvailabilitySummary toFloorAvailabilitySummary(ParkingFloor parkingFloor) {
        List<AvailabilitySummary> availability = Arrays.stream(SpotType.values())
                .map(spotType -> new AvailabilitySummary(
                        spotType,
                        parkingSpotRepository.countByParkingFloorFloorNumberAndSpotType(parkingFloor.getFloorNumber(), spotType),
                        parkingSpotRepository.countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(parkingFloor.getFloorNumber(), spotType)))
                .toList();

        return new FloorAvailabilitySummary(
                parkingFloor.getFloorNumber(),
                parkingFloor.getName(),
                availability);
    }
}