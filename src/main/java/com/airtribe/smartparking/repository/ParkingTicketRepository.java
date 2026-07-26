package com.airtribe.smartparking.repository;

import com.airtribe.smartparking.model.ParkingTicket;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {

    Optional<ParkingTicket> findByIdAndCheckOutTimeIsNull(Long id);

    boolean existsByVehicleRegistrationNumberAndCheckOutTimeIsNull(String registrationNumber);
}