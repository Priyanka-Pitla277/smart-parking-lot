package com.airtribe.smartparking.mapper.impl;

import com.airtribe.smartparking.dto.CheckOutResponse;
import com.airtribe.smartparking.dto.ParkingTicketResponse;
import com.airtribe.smartparking.mapper.ParkingResponseMapper;
import com.airtribe.smartparking.model.ParkingTicket;
import org.springframework.stereotype.Component;

@Component
public class ParkingResponseMapperImpl implements ParkingResponseMapper {

    @Override
    public ParkingTicketResponse toTicketResponse(ParkingTicket parkingTicket) {
        return new ParkingTicketResponse(
                parkingTicket.getId(),
                parkingTicket.getVehicle().getRegistrationNumber(),
                parkingTicket.getVehicle().getVehicleType(),
                parkingTicket.getParkingSpot().getSpotNumber(),
                parkingTicket.getParkingSpot().getFloorNumber(),
                parkingTicket.getCheckInTime());
    }

    @Override
    public CheckOutResponse toCheckOutResponse(ParkingTicket parkingTicket) {
        return new CheckOutResponse(
                parkingTicket.getId(),
                parkingTicket.getVehicle().getRegistrationNumber(),
                parkingTicket.getCheckInTime(),
                parkingTicket.getCheckOutTime(),
                parkingTicket.getParkingFee(),
                parkingTicket.getParkingSpot().getSpotNumber());
    }
}