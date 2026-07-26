package com.airtribe.smartparking.dto;

import com.airtribe.smartparking.model.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CheckInRequest {

        @NotBlank(message = "Registration number is required")
        private String registrationNumber;

        @NotNull(message = "Vehicle type is required")
        private VehicleType vehicleType;

        public CheckInRequest() {
        }

        public CheckInRequest(String registrationNumber, VehicleType vehicleType) {
                this.registrationNumber = registrationNumber;
                this.vehicleType = vehicleType;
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
}