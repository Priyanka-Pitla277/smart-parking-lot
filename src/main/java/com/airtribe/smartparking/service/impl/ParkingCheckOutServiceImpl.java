package com.airtribe.smartparking.service.impl;

import com.airtribe.smartparking.dto.CheckOutResponse;
import com.airtribe.smartparking.exception.ActiveTicketNotFoundException;
import com.airtribe.smartparking.mapper.ParkingResponseMapper;
import com.airtribe.smartparking.model.ParkingSpot;
import com.airtribe.smartparking.model.ParkingTicket;
import com.airtribe.smartparking.repository.ParkingSpotRepository;
import com.airtribe.smartparking.repository.ParkingTicketRepository;
import com.airtribe.smartparking.service.ParkingCheckOutService;
import com.airtribe.smartparking.service.ParkingFeeCalculator;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingCheckOutServiceImpl implements ParkingCheckOutService {

    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    @Autowired
    private ParkingTicketRepository parkingTicketRepository;

    @Autowired
    private ParkingFeeCalculator parkingFeeCalculator;

    @Autowired
    private Clock clock;

        @Autowired
        private ParkingResponseMapper parkingResponseMapper;

    public ParkingCheckOutServiceImpl() {
    }

    @Override
    @Transactional
    public CheckOutResponse checkOut(Long ticketId) {
        ParkingTicket parkingTicket = parkingTicketRepository.findByIdAndCheckOutTimeIsNull(ticketId)
                .orElseThrow(() -> new ActiveTicketNotFoundException(ticketId));

        LocalDateTime checkOutTime = LocalDateTime.now(clock);
        parkingTicket.completeCheckOut(
                checkOutTime,
                parkingFeeCalculator.calculate(
                parkingTicket.getVehicle().getVehicleType(),
                parkingTicket.getCheckInTime(),
                checkOutTime));

        ParkingSpot parkingSpot = parkingTicket.getParkingSpot();
        parkingSpot.release();
        parkingSpotRepository.save(parkingSpot);
        ParkingTicket savedTicket = parkingTicketRepository.save(parkingTicket);

        return parkingResponseMapper.toCheckOutResponse(savedTicket);
    }
}