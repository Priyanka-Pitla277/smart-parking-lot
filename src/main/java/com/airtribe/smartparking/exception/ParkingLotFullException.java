package com.airtribe.smartparking.exception;

import com.airtribe.smartparking.model.VehicleType;

public class ParkingLotFullException extends RuntimeException {

    public ParkingLotFullException(VehicleType vehicleType) {
        super("No parking spot available for vehicle type: " + vehicleType);
    }
}