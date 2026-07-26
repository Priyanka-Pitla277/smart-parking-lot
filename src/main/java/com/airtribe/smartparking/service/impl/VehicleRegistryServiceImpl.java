package com.airtribe.smartparking.service.impl;

import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.repository.VehicleRepository;
import com.airtribe.smartparking.service.VehicleRegistryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VehicleRegistryServiceImpl implements VehicleRegistryService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Override
    public Vehicle findOrCreate(String registrationNumber, VehicleType vehicleType) {
        Vehicle vehicle = vehicleRepository.findByRegistrationNumber(registrationNumber)
                .orElseGet(()  -> new Vehicle(registrationNumber, vehicleType));
        vehicle.updateVehicleType(vehicleType);
        return vehicleRepository.save(vehicle);
    }
}