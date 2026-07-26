package com.airtribe.smartparking.service.impl;

import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingTicket;
import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.service.ParkingTicketFactory;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ParkingTicketFactoryImpl implements ParkingTicketFactory {

    @Autowired
    private Clock clock;

    @Override
    public ParkingTicket create(Vehicle vehicle, ParkingSpot parkingSpot) {
        return new ParkingTicket(vehicle, parkingSpot, LocalDateTime.now(clock));
    }
}