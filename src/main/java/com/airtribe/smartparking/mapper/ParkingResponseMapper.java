package com.airtribe.smartparking.mapper;

import com.airtribe.smartparking.dto.CheckOutResponse;
import com.airtribe.smartparking.dto.ParkingTicketResponse;
import com.airtribe.smartparking.model.ParkingTicket;

public interface ParkingResponseMapper {

    ParkingTicketResponse toTicketResponse(ParkingTicket parkingTicket);

    CheckOutResponse toCheckOutResponse(ParkingTicket parkingTicket);
}