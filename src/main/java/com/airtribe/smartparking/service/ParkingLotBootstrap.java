package com.airtribe.smartparking.service;

import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingFloor;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.repository.ParkingFloorRepository;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ParkingLotBootstrap implements CommandLineRunner {

    @Autowired
    private ParkingFloorRepository parkingFloorRepository;

    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    @Override
    public void run(String... args) {
        if (parkingSpotRepository.count() > 0) {
            return;
        }

        List<ParkingSpot> spots = new ArrayList<>();
        createFloor(spots, new ParkingFloor(1, "Ground Floor"), 5, 10, 3);
        createFloor(spots, new ParkingFloor(2, "First Floor"), 5, 10, 3);
        parkingSpotRepository.saveAll(spots);
    }

    private void createFloor(List<ParkingSpot> spots, ParkingFloor parkingFloor, int motorcycleCount, int compactCount, int largeCount) {
        ParkingFloor savedFloor = parkingFloorRepository.save(parkingFloor);
        addSpots(spots, savedFloor, SpotType.MOTORCYCLE, motorcycleCount, "M");
        addSpots(spots, savedFloor, SpotType.COMPACT, compactCount, "C");
        addSpots(spots, savedFloor, SpotType.LARGE, largeCount, "L");
    }

    private void addSpots(List<ParkingSpot> spots, ParkingFloor parkingFloor, SpotType spotType, int count, String prefix) {
        for (int index = 1; index <= count; index++) {
            String spotNumber = "F" + parkingFloor.getFloorNumber() + "-" + prefix + String.format("%02d", index);
            spots.add(new ParkingSpot(parkingFloor, spotNumber, spotType));
        }
    }
}