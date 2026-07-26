package com.airtribe.smartparking.repository;

import com.airtribe.smartparking.model.ParkingFloor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingFloorRepository extends JpaRepository<ParkingFloor, Long> {

    List<ParkingFloor> findAllByOrderByFloorNumberAsc();
}