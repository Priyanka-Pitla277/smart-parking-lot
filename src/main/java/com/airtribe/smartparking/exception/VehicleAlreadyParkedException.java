package com.airtribe.smartparking.exception;

public class VehicleAlreadyParkedException extends RuntimeException {

    public VehicleAlreadyParkedException(String registrationNumber) {
        super("Vehicle is already parked: " + registrationNumber);
    }
}