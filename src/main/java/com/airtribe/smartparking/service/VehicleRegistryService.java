package com.airtribe.smartparking.service;

import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.model.VehicleType;

public interface VehicleRegistryService {

    Vehicle findOrCreate(String registrationNumber, VehicleType vehicleType);
}