package com.airtribe.smartparking.dto;

import com.airtribe.smartparking.model.VehicleType;
import java.time.LocalDateTime;

public class ParkingTicketResponse {

        private Long ticketId;
        private String registrationNumber;
        private VehicleType vehicleType;
        private String spotNumber;
        private int floorNumber;
        private LocalDateTime checkInTime;

        public ParkingTicketResponse() {
        }

        public ParkingTicketResponse(
                        Long ticketId,
                        String registrationNumber,
                        VehicleType vehicleType,
                        String spotNumber,
                        int floorNumber,
                        LocalDateTime checkInTime) {
                this.ticketId = ticketId;
                this.registrationNumber = registrationNumber;
                this.vehicleType = vehicleType;
                this.spotNumber = spotNumber;
                this.floorNumber = floorNumber;
                this.checkInTime = checkInTime;
        }

        public Long getTicketId() {
                return ticketId;
        }

        public void setTicketId(Long ticketId) {
                this.ticketId = ticketId;
        }

        public String getRegistrationNumber() {
                return registrationNumber;
        }

        public void setRegistrationNumber(String registrationNumber) {
                this.registrationNumber = registrationNumber;
        }

        public VehicleType getVehicleType() {
                return vehicleType;
        }

        public void setVehicleType(VehicleType vehicleType) {
                this.vehicleType = vehicleType;
        }

        public String getSpotNumber() {
                return spotNumber;
        }

        public void setSpotNumber(String spotNumber) {
                this.spotNumber = spotNumber;
        }

        public int getFloorNumber() {
                return floorNumber;
        }

        public void setFloorNumber(int floorNumber) {
                this.floorNumber = floorNumber;
        }

        public LocalDateTime getCheckInTime() {
                return checkInTime;
        }

        public void setCheckInTime(LocalDateTime checkInTime) {
                this.checkInTime = checkInTime;
        }
}