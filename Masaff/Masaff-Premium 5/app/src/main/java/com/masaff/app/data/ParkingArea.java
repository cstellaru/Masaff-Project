package com.masaff.app.data;

public class ParkingArea {
    public int id;
    public String name;
    public String locationLabel;
    public int totalSpaces;
    public int baseOccupancyPercent;
    public double latitude;
    public double longitude;

    public ParkingArea(int id, String name, String locationLabel, int totalSpaces,
                       int baseOccupancyPercent, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.locationLabel = locationLabel;
        this.totalSpaces = totalSpaces;
        this.baseOccupancyPercent = baseOccupancyPercent;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public int availableSpaces() {
        return Math.max(0, totalSpaces - Math.round(totalSpaces * baseOccupancyPercent / 100f));
    }
}
