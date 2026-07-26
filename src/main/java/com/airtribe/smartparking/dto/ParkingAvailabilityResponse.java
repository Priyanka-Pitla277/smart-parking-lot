package com.airtribe.smartparking.dto;

import java.util.List;

public class ParkingAvailabilityResponse {

	private List<AvailabilitySummary> overallAvailability;
	private List<FloorAvailabilitySummary> floorAvailability;

	public ParkingAvailabilityResponse() {
	}

	public ParkingAvailabilityResponse(List<AvailabilitySummary> overallAvailability, List<FloorAvailabilitySummary> floorAvailability) {
		this.overallAvailability = overallAvailability;
		this.floorAvailability = floorAvailability;
	}

	public List<AvailabilitySummary> getOverallAvailability() {
		return overallAvailability;
	}

	public void setOverallAvailability(List<AvailabilitySummary> overallAvailability) {
		this.overallAvailability = overallAvailability;
	}

	public List<FloorAvailabilitySummary> getFloorAvailability() {
		return floorAvailability;
	}

	public void setFloorAvailability(List<FloorAvailabilitySummary> floorAvailability) {
		this.floorAvailability = floorAvailability;
	}
}