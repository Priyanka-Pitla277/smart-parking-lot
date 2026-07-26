package com.airtribe.smartparking.service.impl;

import com.airtribe.smartparking.dto.CheckInRequest;
import com.airtribe.smartparking.dto.ParkingTicketResponse;
import com.airtribe.smartparking.exception.ParkingLotFullException;
import com.airtribe.smartparking.exception.VehicleAlreadyParkedException;
import com.airtribe.smartparking.mapper.ParkingResponseMapper;
import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingTicket;
import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import com.airtribe.smartparking.repository.ParkingTicketRepository;
import com.airtribe.smartparking.service.ParkingCheckInService;
import com.airtribe.smartparking.service.ParkingTicketFactory;
import com.airtribe.smartparking.service.SpotAllocationStrategy;
import com.airtribe.smartparking.service.VehicleRegistryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingCheckInServiceImpl implements ParkingCheckInService {

    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    @Autowired
    private ParkingTicketRepository parkingTicketRepository;

    @Autowired
    private VehicleRegistryService vehicleRegistryService;

    @Autowired
    private SpotAllocationStrategy spotAllocationStrategy;

    @Autowired
    private ParkingTicketFactory parkingTicketFactory;

    @Autowired
    private ParkingResponseMapper parkingResponseMapper;

    public ParkingCheckInServiceImpl() {
    }

    @Override
    @Transactional
    public ParkingTicketResponse checkIn(CheckInRequest request) {
        if (parkingTicketRepository.existsByVehicleRegistrationNumberAndCheckOutTimeIsNull(request.getRegistrationNumber())) {
            throw new VehicleAlreadyParkedException(request.getRegistrationNumber());
        }

        ParkingSpot parkingSpot = spotAllocationStrategy.allocateSpot(request.getVehicleType())
                .orElseThrow(() -> new ParkingLotFullException(request.getVehicleType()));

        Vehicle savedVehicle = vehicleRegistryService.findOrCreate(request.getRegistrationNumber(), request.getVehicleType());
        parkingSpot.occupy();
        parkingSpotRepository.save(parkingSpot);

        ParkingTicket parkingTicket = parkingTicketRepository.save(parkingTicketFactory.create(savedVehicle, parkingSpot));

        return parkingResponseMapper.toTicketResponse(parkingTicket);
    }
}