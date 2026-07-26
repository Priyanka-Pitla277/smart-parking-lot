package com.airtribe.smartparking.service;

import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.VehicleType;
import java.util.Optional;

public interface SpotAllocationStrategy {

    Optional<ParkingSpot> allocateSpot(VehicleType vehicleType);
}