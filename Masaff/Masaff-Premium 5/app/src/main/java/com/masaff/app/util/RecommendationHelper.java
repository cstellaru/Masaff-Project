package com.masaff.app.util;

import com.masaff.app.data.ParkingArea;

import java.util.Calendar;
import java.util.List;

public final class RecommendationHelper {
    private RecommendationHelper() {}

    public static ParkingArea recommend(List<ParkingArea> areas, Calendar now) {
        if (areas == null || areas.isEmpty()) return null;
        ParkingArea best = areas.get(0);
        for (ParkingArea area : areas) {
            if (score(area, now) < score(best, now)) best = area;
        }
        return best;
    }

    public static int score(ParkingArea area, Calendar now) {
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int day = now.get(Calendar.DAY_OF_WEEK);
        int score = area.baseOccupancyPercent;

        boolean weekday = day >= Calendar.SUNDAY && day <= Calendar.THURSDAY;
        if (weekday && hour >= 8 && hour < 11) {
            score += area.name.contains("Computer") ? 14 : 7;
        } else if (weekday && hour >= 11 && hour < 14) {
            score += area.name.contains("Library") ? 10 : 4;
        } else if (!weekday) {
            score -= area.name.contains("Sports") ? 8 : 3;
        }
        return Math.max(0, Math.min(100, score));
    }

    public static String explanation(ParkingArea area, Calendar now) {
        if (area == null) return "No recommendation is available.";
        int hour = now.get(Calendar.HOUR_OF_DAY);
        String period = hour < 11 ? "morning" : hour < 15 ? "midday" : "later today";
        return area.name + " is recommended for this " + period
                + " because it is expected to be the least crowded.";
    }
}
