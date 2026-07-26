package com.airtribe.smartparking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CheckOutResponse {

        private Long ticketId;
        private String registrationNumber;
        private LocalDateTime checkInTime;
        private LocalDateTime checkOutTime;
        private BigDecimal parkingFee;
        private String spotNumber;

        public CheckOutResponse() {
        }

        public CheckOutResponse(
                        Long ticketId,
                        String registrationNumber,
                        LocalDateTime checkInTime,
                        LocalDateTime checkOutTime,
                        BigDecimal parkingFee,
                        String spotNumber) {
                this.ticketId = ticketId;
                this.registrationNumber = registrationNumber;
                this.checkInTime = checkInTime;
                this.checkOutTime = checkOutTime;
                this.parkingFee = parkingFee;
                this.spotNumber = spotNumber;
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

        public LocalDateTime getCheckInTime() {
                return checkInTime;
        }

        public void setCheckInTime(LocalDateTime checkInTime) {
                this.checkInTime = checkInTime;
        }

        public LocalDateTime getCheckOutTime() {
                return checkOutTime;
        }

        public void setCheckOutTime(LocalDateTime checkOutTime) {
                this.checkOutTime = checkOutTime;
        }

        public BigDecimal getParkingFee() {
                return parkingFee;
        }

        public void setParkingFee(BigDecimal parkingFee) {
                this.parkingFee = parkingFee;
        }

        public String getSpotNumber() {
                return spotNumber;
        }

        public void setSpotNumber(String spotNumber) {
                this.spotNumber = spotNumber;
        }
}