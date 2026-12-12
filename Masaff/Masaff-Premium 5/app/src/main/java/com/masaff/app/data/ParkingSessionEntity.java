package com.masaff.app.data;

public class ParkingSessionEntity {
    public long id;
    public int parkingAreaId;
    public String parkingAreaName;
    public String parkedLocation;
    public double latitude;
    public double longitude;
    public long startTime;

    public ParkingSessionEntity(int parkingAreaId, String parkingAreaName, String parkedLocation,
                                double latitude, double longitude, long startTime) {
        this.parkingAreaId = parkingAreaId;
        this.parkingAreaName = parkingAreaName;
        this.parkedLocation = parkedLocation;
        this.latitude = latitude;
        this.longitude = longitude;
        this.startTime = startTime;
    }
}
