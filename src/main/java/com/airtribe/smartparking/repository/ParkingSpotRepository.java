package com.airtribe.smartparking.repository;

import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.SpotType;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ParkingSpot> findFirstBySpotTypeAndOccupiedFalseOrderByParkingFloorFloorNumberAscSpotNumberAsc(SpotType spotType);

    long countBySpotType(SpotType spotType);

    long countBySpotTypeAndOccupiedFalse(SpotType spotType);

    long countByParkingFloorFloorNumberAndSpotType(int floorNumber, SpotType spotType);

    long countByParkingFloorFloorNumberAndSpotTypeAndOccupiedFalse(int floorNumber, SpotType spotType);
}