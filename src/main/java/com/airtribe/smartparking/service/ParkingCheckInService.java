package com.airtribe.smartparking.service;

import com.airtribe.smartparking.dto.CheckInRequest;
import com.airtribe.smartparking.dto.ParkingTicketResponse;

public interface ParkingCheckInService {

    ParkingTicketResponse checkIn(CheckInRequest request);
}