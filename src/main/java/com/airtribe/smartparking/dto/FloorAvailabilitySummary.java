package com.airtribe.smartparking.dto;

import java.util.List;

public class FloorAvailabilitySummary {

    private int floorNumber;
    private String floorName;
    private List<AvailabilitySummary> availability;

    public FloorAvailabilitySummary() {
    }

    public FloorAvailabilitySummary(int floorNumber, String floorName, List<AvailabilitySummary> availability) {
        this.floorNumber = floorNumber;
        this.floorName = floorName;
        this.availability = availability;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public String getFloorName() {
        return floorName;
    }

    public void setFloorName(String floorName) {
        this.floorName = floorName;
    }

    public List<AvailabilitySummary> getAvailability() {
        return availability;
    }

    public void setAvailability(List<AvailabilitySummary> availability) {
        this.availability = availability;
    }
}