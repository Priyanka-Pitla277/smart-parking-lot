package com.airtribe.smartparking.service;

import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingTicket;
import com.airtribe.smartparking.model.Vehicle;

public interface ParkingTicketFactory {

    ParkingTicket create(Vehicle vehicle, ParkingSpot parkingSpot);
}