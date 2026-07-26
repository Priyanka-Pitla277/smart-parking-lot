# Parking System Test Cases And Workflow Guide

## Purpose

This document explains how the parking system works, what logic is used internally, how parking fees are calculated, and how to test the main scenarios step by step.

## System Summary

The project is a Spring Boot backend for a smart parking lot. It manages:

- vehicle check-in
- automatic parking spot allocation
- vehicle check-out
- parking fee calculation
- real-time parking availability
- floor-wise availability reporting

## Initial Parking Layout

When the application starts, seed data is inserted automatically if no parking spots exist.

### Floors

- Floor 1: Ground Floor
- Floor 2: First Floor

### Spots Per Floor

Each floor contains:

- 5 `MOTORCYCLE` spots
- 10 `COMPACT` spots
- 3 `LARGE` spots

### Total Spots In The System

- `MOTORCYCLE`: 10
- `COMPACT`: 20
- `LARGE`: 6

Total parking spots: 36

## Vehicle Types And Billing Rates

The system supports these vehicle types:

- `MOTORCYCLE`: `10.00` per hour
- `CAR`: `20.00` per hour
- `BUS`: `50.00` per hour

## Spot Allocation Logic

The allocation strategy is implemented in the nearest available spot strategy.

### Compatibility Rules

- `MOTORCYCLE` can park in: `MOTORCYCLE`, then `COMPACT`, then `LARGE`
- `CAR` can park in: `COMPACT`, then `LARGE`
- `BUS` can park only in: `LARGE`

### Selection Order

If multiple spots are available, the system selects:

1. the smallest compatible spot type first
2. the lowest floor number first
3. then the lowest spot number in that floor

Example:

- If a car enters, the system first looks for the earliest free `COMPACT` spot.
- If no `COMPACT` spot is free, it tries the earliest free `LARGE` spot.
- If neither exists, the system throws a parking lot full error for that vehicle type.

## Check-In Workflow

When `POST /parking/check-in` is called:

1. The system validates the request body.
2. It checks if the same registration number already has an active parking ticket.
3. It finds a compatible free parking spot.
4. It either reuses the existing vehicle record or creates a new one.
5. It marks the selected parking spot as occupied.
6. It creates a parking ticket with the current check-in time.
7. It returns ticket details including ticket id, floor number, spot number, and check-in time.

## Check-Out Workflow

When `POST /parking/check-out/{ticketId}` is called:

1. The system looks for an active ticket by id.
2. It records the current check-out time.
3. It calculates the parking fee using vehicle type and parking duration.
4. It marks the assigned parking spot as free again.
5. It saves the updated parking ticket.
6. It returns check-out details including fee, check-in time, check-out time, and spot number.

## Availability Workflow

When `GET /parking/availability` is called:

1. The system calculates overall availability for each spot type.
2. It loads all parking floors in ascending floor order.
3. For each floor, it calculates total and free spots per spot type.
4. It returns both overall availability and floor-wise availability.

## Hourly Price Workflow

When `GET /parking/hourly-price/{vehicleType}` is called:

1. The system validates the `vehicleType` path value.
2. It resolves the hourly rate from the configured vehicle type definition.
3. It returns `vehicleType` and `hourlyPrice` in the response.

## Fee Calculation Logic

The fee calculation is implemented as hourly billing with round-up.

### Rules Used

1. If check-out time is before check-in time, the request is invalid.
2. Parking duration is measured in minutes.
3. Minimum billable duration is 1 minute.
4. Any partial hour is rounded up to the next full hour.
5. Final fee = hourly rate × billed hours.

### Formula

Let:

- parked minutes = total minutes between check-in and check-out
- billed hours = `(parkedMinutes + 59) / 60`

Then:

$$
\text{Fee} = \text{Hourly Rate} \times \text{Billed Hours}
$$

### Fee Examples

#### Example 1: Motorcycle parked for 0 minutes

- parked minutes becomes `1`
- billed hours = `1`
- fee = `10.00 × 1 = 10.00`

#### Example 2: Car parked for 125 minutes

- parked minutes = `125`
- billed hours = `(125 + 59) / 60 = 184 / 60 = 3`
- fee = `20.00 × 3 = 60.00`

#### Example 3: Bus parked for 61 minutes

- parked minutes = `61`
- billed hours = `(61 + 59) / 60 = 120 / 60 = 2`
- fee = `50.00 × 2 = 100.00`

## Example Test Cases

### Test Case 1: Check In A Car Successfully

Input:

```json
{
  "registrationNumber": "KA01AA1234",
  "vehicleType": "CAR"
}
```

Expected behavior:

- request is accepted
- first available `COMPACT` spot is assigned
- spot is marked occupied
- a parking ticket is created
- response status is `201`

Expected response shape:

```json
{
  "ticketId": 1,
  "registrationNumber": "KA01AA1234",
  "vehicleType": "CAR",
  "spotNumber": "F1-C01",
  "floorNumber": 1,
  "checkInTime": "2026-07-26T10:15:30"
}
```

### Test Case 2: Prevent Duplicate Active Parking

Steps:

1. Check in vehicle `KA01AA1234`
2. Try to check in the same vehicle again before check-out

Expected behavior:

- second request is rejected
- error indicates vehicle is already parked
- response status is `409`

### Test Case 3: Motorcycle Falls Back To Compact Spot

Setup:

- all `MOTORCYCLE` spots are occupied
- at least one `COMPACT` spot is free

Input:

```json
{
  "registrationNumber": "KA09MM1111",
  "vehicleType": "MOTORCYCLE"
}
```

Expected behavior:

- motorcycle does not fail immediately
- first free `COMPACT` spot is assigned

### Test Case 4: Car Falls Back To Large Spot

Setup:

- all `COMPACT` spots are occupied
- at least one `LARGE` spot is free

Expected behavior:

- car gets the first free `LARGE` spot

### Test Case 5: Bus Can Only Use Large Spot

Setup:

- at least one `LARGE` spot is free

Input:

```json
{
  "registrationNumber": "KA10BUS01",
  "vehicleType": "BUS"
}
```

Expected behavior:

- bus is assigned a `LARGE` spot only
- bus is never assigned a `COMPACT` or `MOTORCYCLE` spot

### Test Case 6: No Compatible Spot Available

Setup:

- all compatible spots for the vehicle type are occupied

Expected behavior:

- system throws no parking spot available error
- response status is `409`

### Test Case 7: Check Out And Fee Calculation For Car

Setup:

- a car has already checked in
- duration between check-in and check-out is 2 hours 5 minutes

Expected calculation:

- parked minutes = `125`
- billed hours = `3`
- fee = `20.00 × 3 = 60.00`

Expected behavior:

- ticket is updated with check-out time
- fee is saved as `60.00`
- occupied spot becomes available again

### Test Case 8: Invalid Check-Out Ticket

Input:

- check out using a non-existing or already closed ticket id

Expected behavior:

- system returns active ticket not found
- response status is `404`

### Test Case 9: Verify Overall Availability

Steps:

1. Start the system with fresh data
2. Call `GET /parking/availability`

Expected overall values before any check-in:

- `MOTORCYCLE`: total `10`, available `10`
- `COMPACT`: total `20`, available `20`
- `LARGE`: total `6`, available `6`

### Test Case 10: Verify Floor-Wise Availability After One Car Check-In

Steps:

1. Start the system with fresh data
2. Check in one `CAR`
3. Call `GET /parking/availability`

Expected behavior:

- `F1-C01` should become occupied first
- Floor 1 compact availability decreases by 1
- overall compact availability decreases by 1

Example expected effect:

- Floor 1 `COMPACT`: total `10`, available `9`
- Overall `COMPACT`: total `20`, available `19`

### Test Case 11: Get Hourly Price For Valid Vehicle Type

Request:

```http
GET /parking/hourly-price/CAR
```

Expected behavior:

- request is accepted
- response includes:
  - `vehicleType = CAR`
  - `hourlyPrice = 20.00`

### Test Case 12: Reject Invalid Vehicle Type For Hourly Price

Request:

```http
GET /parking/hourly-price/PLANE
```

Expected behavior:

- request is rejected with invalid vehicle type detail
- response status is `400`

## Suggested Manual API Test Sequence

### Step 1: Check Initial Availability

Request:

```http
GET /parking/availability
```

Verify:

- all totals match the seeded layout
- all spots are free initially

### Step 2: Check In A Car

Request:

```http
POST /parking/check-in
Content-Type: application/json

{
  "registrationNumber": "KA01AA1234",
  "vehicleType": "CAR"
}
```

Verify:

- returned spot should be `F1-C01`
- returned floor should be `1`

### Step 3: Check Availability Again

Request:

```http
GET /parking/availability
```

Verify:

- compact availability reduces by 1

### Step 4: Check Out The Same Ticket

Request:

```http
POST /parking/check-out/{ticketId}
```

Verify:

- parking fee is present
- spot becomes available again

### Step 5: Check Availability Again

Verify:

- availability returns back to original values if no other vehicles are parked

### Step 6: Get Hourly Price By Vehicle Type

Request:

```http
GET /parking/hourly-price/BUS
```

Verify:

- response contains `BUS`
- response contains `50.00` as hourly price

## Concurrency Handling Used

The system uses pessimistic locking when selecting an available parking spot.

Why this matters:

- if two vehicles try to check in at the same time, the system reduces the chance of assigning the same spot twice
- one request locks the selected row while the other waits for a valid next result

## Important Business Rules

- a vehicle cannot have two active parking tickets at the same time
- a parking spot can be either free or occupied
- check-out is only valid for an active ticket
- fees are always rounded up to the next full hour
- vehicle-to-spot compatibility rules are enforced before assignment
- availability is visible both overall and floor-wise

## Good Candidates For Automated Tests

- allocation priority by vehicle type
- fallback allocation behavior
- duplicate vehicle check-in rejection
- successful check-out and fee persistence
- minimum one-hour charge behavior
- hourly round-up calculation
- floor-wise availability response
- invalid ticket handling
- hourly price lookup for valid and invalid vehicle types
