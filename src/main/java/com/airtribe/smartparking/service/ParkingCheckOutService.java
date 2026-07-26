package com.airtribe.smartparking.service;

import com.airtribe.smartparking.dto.CheckOutResponse;

public interface ParkingCheckOutService {

    CheckOutResponse checkOut(Long ticketId);
}