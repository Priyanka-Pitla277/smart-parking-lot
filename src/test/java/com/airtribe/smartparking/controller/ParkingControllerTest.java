package com.airtribe.smartparking.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.airtribe.smartparking.dto.AvailabilitySummary;
import com.airtribe.smartparking.dto.CheckOutResponse;
import com.airtribe.smartparking.dto.FloorAvailabilitySummary;
import com.airtribe.smartparking.dto.ParkingAvailabilityResponse;
import com.airtribe.smartparking.dto.ParkingTicketResponse;
import com.airtribe.smartparking.exception.ActiveTicketNotFoundException;
import com.airtribe.smartparking.exception.RestExceptionHandler;
import com.airtribe.smartparking.exception.VehicleAlreadyParkedException;
import com.airtribe.smartparking.model.SpotType;
import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.service.HourlyPricingService;
import com.airtribe.smartparking.service.ParkingAvailabilityService;
import com.airtribe.smartparking.service.ParkingCheckInService;
import com.airtribe.smartparking.service.ParkingCheckOutService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ParkingController.class)
@Import(RestExceptionHandler.class)
class ParkingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ParkingCheckInService parkingCheckInService;

    @MockBean
    private ParkingCheckOutService parkingCheckOutService;

    @MockBean
    private ParkingAvailabilityService parkingAvailabilityService;

    @MockBean
    private HourlyPricingService hourlyPricingService;

    @Test
    void checkInReturnsTicketResponse() throws Exception {
        ParkingTicketResponse response = new ParkingTicketResponse(
                1L,
                "KA01AA1234",
                VehicleType.CAR,
                "F1-C01",
                1,
                LocalDateTime.of(2026, 7, 26, 10, 15, 30));
        when(parkingCheckInService.checkIn(any())).thenReturn(response);

        mockMvc.perform(post("/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationNumber": "KA01AA1234",
                                  "vehicleType": "CAR"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketId").value(1))
                .andExpect(jsonPath("$.registrationNumber").value("KA01AA1234"))
                .andExpect(jsonPath("$.vehicleType").value("CAR"))
                .andExpect(jsonPath("$.spotNumber").value("F1-C01"))
                .andExpect(jsonPath("$.floorNumber").value(1));
    }

    @Test
    void checkOutReturnsResponse() throws Exception {
        CheckOutResponse response = new CheckOutResponse(
                9L,
                "KA01AA1234",
                LocalDateTime.of(2026, 7, 26, 8, 0, 0),
                LocalDateTime.of(2026, 7, 26, 10, 0, 0),
                new BigDecimal("40.00"),
                "F1-C01");
        when(parkingCheckOutService.checkOut(9L)).thenReturn(response);

        mockMvc.perform(post("/parking/check-out/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketId").value(9))
                .andExpect(jsonPath("$.registrationNumber").value("KA01AA1234"))
                .andExpect(jsonPath("$.parkingFee").value(40.00))
                .andExpect(jsonPath("$.spotNumber").value("F1-C01"));
    }

    @Test
    void getAvailabilityReturnsSummary() throws Exception {
        AvailabilitySummary overall = new AvailabilitySummary(SpotType.COMPACT, 10, 6);
        FloorAvailabilitySummary floor = new FloorAvailabilitySummary(1, "Ground Floor", List.of(overall));
        ParkingAvailabilityResponse response = new ParkingAvailabilityResponse(List.of(overall), List.of(floor));
        when(parkingAvailabilityService.getAvailability()).thenReturn(response);

        mockMvc.perform(get("/parking/availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallAvailability[0].spotType").value("COMPACT"))
                .andExpect(jsonPath("$.overallAvailability[0].totalSpots").value(10))
                .andExpect(jsonPath("$.floorAvailability[0].floorName").value("Ground Floor"));
    }

    @Test
    void checkInReturnsValidationErrorForInvalidRequest() throws Exception {
        mockMvc.perform(post("/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationNumber": "",
                                  "vehicleType": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("required")));
    }

    @Test
    void checkInReturnsConflictWhenVehicleAlreadyParked() throws Exception {
        when(parkingCheckInService.checkIn(any())).thenThrow(new VehicleAlreadyParkedException("KA01AA1234"));

        mockMvc.perform(post("/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new com.airtribe.smartparking.dto.CheckInRequest("KA01AA1234", VehicleType.CAR))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Vehicle is already parked: KA01AA1234"));
    }

    @Test
    void checkOutReturnsNotFoundForUnknownTicket() throws Exception {
        when(parkingCheckOutService.checkOut(101L)).thenThrow(new ActiveTicketNotFoundException(101L));

        mockMvc.perform(post("/parking/check-out/101"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No active parking ticket found for id: 101"));
    }

    @Test
    void getHourlyPriceReturnsVehicleRate() throws Exception {
        when(hourlyPricingService.getHourlyPrice(VehicleType.CAR)).thenReturn(new BigDecimal("20.00"));

        mockMvc.perform(get("/parking/hourly-price/CAR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleType").value("CAR"))
                .andExpect(jsonPath("$.hourlyPrice").value(20.00));
    }

    @Test
    void getHourlyPriceReturnsBadRequestForInvalidVehicleType() throws Exception {
        mockMvc.perform(get("/parking/hourly-price/PLANE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("Invalid value 'PLANE' for 'vehicleType'"));
    }
}
