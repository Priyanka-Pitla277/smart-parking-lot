package com.airtribe.smartparking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "parking_spots",
    uniqueConstraints = @UniqueConstraint(columnNames = {"parking_floor_id", "spot_number"}))
public class ParkingSpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "parking_floor_id", nullable = false)
    private ParkingFloor parkingFloor;

    @Column(name = "spot_number", nullable = false, length = 20)
    private String spotNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SpotType spotType;

    @Column(nullable = false)
    private boolean occupied;

    protected ParkingSpot() {
    }

    public ParkingSpot(ParkingFloor parkingFloor, String spotNumber, SpotType spotType) {
        this.parkingFloor = parkingFloor;
        this.spotNumber = spotNumber;
        this.spotType = spotType;
        this.occupied = false;
    }

    public ParkingSpot(int floorNumber, String spotNumber, SpotType spotType) {
        this(new ParkingFloor(floorNumber, "Floor " + floorNumber), spotNumber, spotType);
    }

    public Long getId() {
        return id;
    }

    public int getFloorNumber() {
        return parkingFloor.getFloorNumber();
    }

    public ParkingFloor getParkingFloor() {
        return parkingFloor;
    }

    public String getSpotNumber() {
        return spotNumber;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public boolean isAvailable() {
        return !occupied;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void occupy() {
        this.occupied = true;
    }

    public void release() {
        this.occupied = false;
    }
}