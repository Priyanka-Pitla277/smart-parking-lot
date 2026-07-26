package com.airtribe.smartparking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "parking_floors")
public class ParkingFloor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "floor_number", nullable = false, unique = true)
    private int floorNumber;

    @Column(nullable = false, length = 50)
    private String name;

    protected ParkingFloor() {
    }

    public ParkingFloor(int floorNumber, String name) {
        this.floorNumber = floorNumber;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public String getName() {
        return name;
    }
}