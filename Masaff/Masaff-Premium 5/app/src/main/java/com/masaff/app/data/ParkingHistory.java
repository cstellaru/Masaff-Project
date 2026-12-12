package com.masaff.app.data;

public class ParkingHistory {
    public long id;
    public int parkingAreaId;
    public String parkingAreaName;
    public String parkedLocation;
    public long startTime;
    public long endTime;

    public ParkingHistory(int parkingAreaId, String parkingAreaName, String parkedLocation,
                          long startTime, long endTime) {
        this.parkingAreaId = parkingAreaId;
        this.parkingAreaName = parkingAreaName;
        this.parkedLocation = parkedLocation;
        this.startTime = startTime;
        this.endTime = endTime;
    }
}
