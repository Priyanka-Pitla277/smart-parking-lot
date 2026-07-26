package com.airtribe.smartparking.controller;

import com.airtribe.smartparking.dto.CheckInRequest;
import com.airtribe.smartparking.dto.CheckOutResponse;
import com.airtribe.smartparking.dto.HourlyPriceResponse;
import com.airtribe.smartparking.dto.ParkingAvailabilityResponse;
import com.airtribe.smartparking.dto.ParkingTicketResponse;
import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.service.HourlyPricingService;
import com.airtribe.smartparking.service.ParkingAvailabilityService;
import com.airtribe.smartparking.service.ParkingCheckInService;
import com.airtribe.smartparking.service.ParkingCheckOutService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/parking")
public class ParkingController {

    @Autowired
    private ParkingCheckInService parkingCheckInService;

    @Autowired
    private ParkingCheckOutService parkingCheckOutService;

    @Autowired
    private ParkingAvailabilityService parkingAvailabilityService;

    @Autowired
    private HourlyPricingService hourlyPricingService;

    @PostMapping("/check-in")
    public ParkingTicketResponse checkIn(@Valid @RequestBody CheckInRequest request) {
        return parkingCheckInService.checkIn(request);
    }

    @PostMapping("/check-out/{ticketId}")
    public CheckOutResponse checkOut(@PathVariable Long ticketId) {
        return parkingCheckOutService.checkOut(ticketId);
    }

    @GetMapping("/availability")
    public ParkingAvailabilityResponse getAvailability() {
        return parkingAvailabilityService.getAvailability();
    }

    @GetMapping("/hourly-price/{vehicleType}")
    public HourlyPriceResponse getHourlyPrice(@PathVariable VehicleType vehicleType) {
        return new HourlyPriceResponse(vehicleType, hourlyPricingService.getHourlyPrice(vehicleType));
    }
}