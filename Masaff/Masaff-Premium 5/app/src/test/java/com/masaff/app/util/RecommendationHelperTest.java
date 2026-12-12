package com.masaff.app.util;

import static org.junit.Assert.assertEquals;

import com.masaff.app.data.ParkingArea;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;

public class RecommendationHelperTest {
    @Test
    public void recommendsLowestAdjustedDemoOccupancy() {
        ParkingArea library = new ParkingArea(1, "Library Parking", "Library", 100, 35, 0, 0);
        ParkingArea gate = new ParkingArea(2, "Gate Parking", "Gate", 100, 70, 0, 0);
        Calendar morning = Calendar.getInstance();
        morning.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        morning.set(Calendar.HOUR_OF_DAY, 9);

        assertEquals(library, RecommendationHelper.recommend(Arrays.asList(gate, library), morning));
    }
}
