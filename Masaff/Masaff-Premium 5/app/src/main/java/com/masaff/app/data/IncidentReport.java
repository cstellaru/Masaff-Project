package com.masaff.app.data;

public class IncidentReport {
    public long id;
    public int parkingAreaId;
    public String parkingAreaName;
    public String type;
    public String description;
    public String location;
    public long reportTime;

    public IncidentReport(int parkingAreaId, String parkingAreaName, String type,
                          String description, String location, long reportTime) {
        this.parkingAreaId = parkingAreaId;
        this.parkingAreaName = parkingAreaName;
        this.type = type;
        this.description = description;
        this.location = location;
        this.reportTime = reportTime;
    }
}
