package com.airtribe.smartparking.dto;

import com.airtribe.smartparking.model.SpotType;

public class AvailabilitySummary {

	private SpotType spotType;
	private long totalSpots;
	private long availableSpots;

	public AvailabilitySummary() {
	}

	public AvailabilitySummary(SpotType spotType, long totalSpots, long availableSpots) {
		this.spotType = spotType;
		this.totalSpots = totalSpots;
		this.availableSpots = availableSpots;
	}

	public SpotType getSpotType() {
		return spotType;
	}

	public void setSpotType(SpotType spotType) {
		this.spotType = spotType;
	}

	public long getTotalSpots() {
		return totalSpots;
	}

	public void setTotalSpots(long totalSpots) {
		this.totalSpots = totalSpots;
	}

	public long getAvailableSpots() {
		return availableSpots;
	}

	public void setAvailableSpots(long availableSpots) {
		this.availableSpots = availableSpots;
	}
}