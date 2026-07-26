# Parking System

## Overview

Parking System is a sample Spring Boot backend for a smart parking lot. It demonstrates a low-level design for managing vehicle entry and exit, automatic parking spot allocation, parking fee calculation, and real-time parking availability tracking.

The project is designed around a multi-floor parking lot where vehicles are assigned spots based on vehicle size and current availability. It also records check-in and check-out times and calculates fees based on vehicle type and parking duration.

## Features

- Automatic parking spot allocation for motorcycle, car, and bus vehicles
- Vehicle check-in and check-out workflow
- Parking fee calculation based on stay duration and vehicle type
- Hourly price lookup by vehicle type
- Real-time availability summary by parking spot type
- H2 in-memory database for quick local development
- Unit tests using JUnit 5 and Mockito

## Tech Stack

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database
- JUnit 5
- Mockito

## Current Design

The application currently includes:

- REST endpoints for check-in, check-out, and availability
- REST endpoint for hourly price lookup by vehicle type
- Domain models for parking floors, vehicles, parking spots, and parking tickets
- Segregated service interfaces for check-in, check-out, and availability
- Dedicated helper services for vehicle registration and parking ticket creation
- Centralized response mapping for ticket and checkout DTOs
- Spot allocation strategy based on compatible spot types
- Parking fee calculator with hourly billing
- Seed data for sample parking spots across multiple floors
- Repository-level locking support for safer concurrent spot allocation
- Floor-wise and overall availability summaries

## Class Diagram

```mermaid
classDiagram
	class ParkingController {
		-ParkingCheckInService parkingCheckInService
		-ParkingCheckOutService parkingCheckOutService
		-ParkingAvailabilityService parkingAvailabilityService
		-HourlyPricingService hourlyPricingService
		+checkIn(CheckInRequest) ParkingTicketResponse
		+checkOut(Long) CheckOutResponse
		+getAvailability() ParkingAvailabilityResponse
		+getHourlyPrice(VehicleType) HourlyPriceResponse
	}

	class ParkingCheckInService {
		<<interface>>
		+checkIn(CheckInRequest) ParkingTicketResponse
	}

	class ParkingCheckOutService {
		<<interface>>
		+checkOut(Long) CheckOutResponse
	}

	class ParkingAvailabilityService {
		<<interface>>
		+getAvailability() ParkingAvailabilityResponse
	}

	class HourlyPricingService {
		<<interface>>
		+getHourlyPrice(VehicleType) BigDecimal
	}

	class ParkingCheckInServiceImpl {
		-ParkingSpotRepository parkingSpotRepository
		-ParkingTicketRepository parkingTicketRepository
		-VehicleRegistryService vehicleRegistryService
		-SpotAllocationStrategy spotAllocationStrategy
		-ParkingTicketFactory parkingTicketFactory
		-ParkingResponseMapper parkingResponseMapper
		+checkIn(CheckInRequest) ParkingTicketResponse
	}

	class ParkingCheckOutServiceImpl {
		-ParkingSpotRepository parkingSpotRepository
		-ParkingTicketRepository parkingTicketRepository
		-ParkingFeeCalculator parkingFeeCalculator
		-ParkingResponseMapper parkingResponseMapper
		+checkOut(Long) CheckOutResponse
	}

	class ParkingAvailabilityServiceImpl {
		-ParkingSpotRepository parkingSpotRepository
		-ParkingFloorRepository parkingFloorRepository
		+getAvailability() ParkingAvailabilityResponse
	}

	class HourlyPricingServiceImpl {
		+getHourlyPrice(VehicleType) BigDecimal
	}

	class SpotAllocationStrategy {
		<<interface>>
		+allocateSpot(VehicleType) Optional~ParkingSpot~
	}

	class NearestAvailableSpotAllocationStrategy {
		-ParkingSpotRepository parkingSpotRepository
		+allocateSpot(VehicleType) Optional~ParkingSpot~
	}

	class ParkingFeeCalculator {
		<<interface>>
		+calculate(VehicleType, LocalDateTime, LocalDateTime) BigDecimal
	}

	class VehicleRegistryService {
		<<interface>>
		+findOrCreate(String, VehicleType) Vehicle
	}

	class ParkingTicketFactory {
		<<interface>>
		+create(Vehicle, ParkingSpot) ParkingTicket
	}

	class ParkingResponseMapper {
		<<interface>>
		+toTicketResponse(ParkingTicket) ParkingTicketResponse
		+toCheckOutResponse(ParkingTicket) CheckOutResponse
	}

	class StandardParkingFeeCalculator {
		+calculate(VehicleType, LocalDateTime, LocalDateTime) BigDecimal
	}

	class VehicleRegistryServiceImpl {
		-VehicleRepository vehicleRepository
		+findOrCreate(String, VehicleType) Vehicle
	}

	class ParkingTicketFactoryImpl {
		-Clock clock
		+create(Vehicle, ParkingSpot) ParkingTicket
	}

	class ParkingResponseMapperImpl {
		+toTicketResponse(ParkingTicket) ParkingTicketResponse
		+toCheckOutResponse(ParkingTicket) CheckOutResponse
	}

	class ParkingFloor {
		-Long id
		-int floorNumber
		-String name
	}

	class ParkingSpot {
		-Long id
		-ParkingFloor parkingFloor
		-String spotNumber
		-SpotType spotType
		-boolean occupied
	}

	class ParkingTicket {
		-Long id
		-Vehicle vehicle
		-ParkingSpot parkingSpot
		-LocalDateTime checkInTime
		-LocalDateTime checkOutTime
		-BigDecimal parkingFee
	}

	class Vehicle {
		-Long id
		-String registrationNumber
		-VehicleType vehicleType
	}

	class ParkingAvailabilityResponse {
		-List~AvailabilitySummary~ overallAvailability
		-List~FloorAvailabilitySummary~ floorAvailability
	}

	class HourlyPriceResponse {
		-VehicleType vehicleType
		-BigDecimal hourlyPrice
	}

	class AvailabilitySummary {
		-SpotType spotType
		-long totalSpots
		-long availableSpots
	}

	class FloorAvailabilitySummary {
		-int floorNumber
		-String floorName
		-List~AvailabilitySummary~ availability
	}

	ParkingController --> ParkingCheckInService
	ParkingController --> ParkingCheckOutService
	ParkingController --> ParkingAvailabilityService
	ParkingController --> HourlyPricingService
	ParkingCheckInServiceImpl ..|> ParkingCheckInService
	ParkingCheckOutServiceImpl ..|> ParkingCheckOutService
	ParkingAvailabilityServiceImpl ..|> ParkingAvailabilityService
	HourlyPricingServiceImpl ..|> HourlyPricingService
	VehicleRegistryServiceImpl ..|> VehicleRegistryService
	ParkingTicketFactoryImpl ..|> ParkingTicketFactory
	ParkingResponseMapperImpl ..|> ParkingResponseMapper
	ParkingCheckInServiceImpl --> SpotAllocationStrategy
	ParkingCheckInServiceImpl --> VehicleRegistryService
	ParkingCheckInServiceImpl --> ParkingTicketFactory
	ParkingCheckInServiceImpl --> ParkingResponseMapper
	ParkingCheckOutServiceImpl --> ParkingFeeCalculator
	ParkingCheckOutServiceImpl --> ParkingResponseMapper
	ParkingCheckInServiceImpl --> ParkingSpotRepository
	ParkingCheckInServiceImpl --> ParkingTicketRepository
	ParkingCheckOutServiceImpl --> ParkingSpotRepository
	ParkingCheckOutServiceImpl --> ParkingTicketRepository
	ParkingAvailabilityServiceImpl --> ParkingSpotRepository
	ParkingAvailabilityServiceImpl --> ParkingFloorRepository
	NearestAvailableSpotAllocationStrategy ..|> SpotAllocationStrategy
	StandardParkingFeeCalculator ..|> ParkingFeeCalculator
	ParkingFloor "1" --> "many" ParkingSpot
	Vehicle "1" --> "many" ParkingTicket
	ParkingSpot "1" --> "many" ParkingTicket
	ParkingAvailabilityResponse --> AvailabilitySummary
	ParkingAvailabilityResponse --> FloorAvailabilitySummary
	FloorAvailabilitySummary --> AvailabilitySummary
```

## API Endpoints

### Application APIs

| Method | Endpoint | Purpose | Success Status |
| --- | --- | --- | --- |
| `POST` | `/parking/check-in` | Check in a vehicle and allocate a spot | `200 OK` |
| `POST` | `/parking/check-out/{ticketId}` | Check out by active ticket id and calculate fee | `200 OK` |
| `GET` | `/parking/availability` | Get overall and floor-wise spot availability | `200 OK` |
| `GET` | `/parking/hourly-price/{vehicleType}` | Get hourly rate for `MOTORCYCLE`, `CAR`, or `BUS` | `200 OK` |


### Request And Response Samples

#### 1. Check-In

`POST /parking/check-in`

```json
{
  "registrationNumber": "KA01AB1234",
  "vehicleType": "CAR"
}
```

#### 2. Check-Out

`POST /parking/check-out/1`

#### 3. Availability

`GET /parking/availability`

#### 4. Hourly Price

`GET /parking/hourly-price/CAR`

Response:

```json
{
  "vehicleType": "CAR",
  "hourlyPrice": 20.00
}
```

### Optional Manual Testing With cURL

Check in a vehicle:

```bash
curl -X POST http://localhost:8080/parking/check-in \
	-H "Content-Type: application/json" \
	-d '{"registrationNumber":"KA01AB1234","vehicleType":"CAR"}'
```

Check availability:

```bash
curl http://localhost:8080/parking/availability
```

Check out a vehicle:

```bash
curl -X POST http://localhost:8080/parking/check-out/1
```

Get hourly price for car:

```bash
curl http://localhost:8080/parking/hourly-price/CAR
```

## Local Configuration

The application uses an H2 in-memory database with the H2 console enabled.

- H2 console path: `/h2-console`
- JDBC URL: `jdbc:h2:mem:parkingdb`

## Project Goal

This project is intended as a learning-focused backend design example for a smart parking system. It is suitable for understanding entity modeling, service-layer design, allocation strategies, fee calculation logic, and testable Spring Boot application structure.
