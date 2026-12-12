package com.masaff.app.data;

import java.util.ArrayList;
import java.util.List;

public final class DemoParkingData {
    private DemoParkingData() {}

    public static List<ParkingArea> create() {
        List<ParkingArea> areas = new ArrayList<>();
        areas.add(new ParkingArea(1, "Library Parking", "Near the Central Library", 180, 42, 26.3924, 50.1927));
        areas.add(new ParkingArea(2, "College of Computer Science", "North entrance", 120, 58, 26.3950, 50.1905));
        areas.add(new ParkingArea(3, "Administration Parking", "Main administration building", 95, 74, 26.3935, 50.1889));
        areas.add(new ParkingArea(4, "Sports Center Parking", "West campus", 210, 35, 26.3901, 50.1868));
        areas.add(new ParkingArea(5, "Gate 3 Parking", "Gate 3 shuttle stop", 150, 86, 26.3971, 50.1952));
        return areas;
    }
}
