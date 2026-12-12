package com.masaff.app.data;

import static com.masaff.app.data.MasaffDbHelper.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

//here the app read and write the sqlite database
public class MasaffRepository {
    private static MasaffRepository INSTANCE;
    private final MasaffDbHelper dbHelper;

    private MasaffRepository(Context context) {
        dbHelper = new MasaffDbHelper(context);
    }

    public static synchronized MasaffRepository getInstance(Context context) {
        if (INSTANCE == null) INSTANCE = new MasaffRepository(context.getApplicationContext());
        return INSTANCE;
    }

    // ---------- Parking areas ----------

    public void seedDemoParkingAreasIfNeeded() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (DatabaseUtils.queryNumEntries(db, TABLE_PARKING_AREAS) > 0) return;
        db.beginTransaction();
        try {
            for (ParkingArea area : DemoParkingData.create()) {
                ContentValues values = new ContentValues();
                values.put(COL_ID, area.id);
                values.put(COL_NAME, area.name);
                values.put(COL_LOCATION_LABEL, area.locationLabel);
                values.put(COL_TOTAL_SPACES, area.totalSpaces);
                values.put(COL_OCCUPANCY, area.baseOccupancyPercent);
                values.put(COL_LATITUDE, area.latitude);
                values.put(COL_LONGITUDE, area.longitude);
                db.insertWithOnConflict(TABLE_PARKING_AREAS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<ParkingArea> getParkingAreas() {
        Cursor cursor = dbHelper.getReadableDatabase().query(TABLE_PARKING_AREAS,
                null, null, null, null, null, COL_OCCUPANCY + " ASC");
        return readParkingAreas(cursor);
    }

    public ParkingArea getParkingArea(int id) {
        Cursor cursor = dbHelper.getReadableDatabase().query(TABLE_PARKING_AREAS,
                null, COL_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null, "1");
        List<ParkingArea> result = readParkingAreas(cursor);
        return result.isEmpty() ? null : result.get(0);
    }

    private List<ParkingArea> readParkingAreas(Cursor cursor) {
        List<ParkingArea> areas = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                areas.add(new ParkingArea(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION_LABEL)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TOTAL_SPACES)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_OCCUPANCY)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE))));
            }
        } finally {
            cursor.close();
        }
        return areas;
    }

    // ---------- Parking session ----------

    public ParkingSessionEntity getActiveSession() {
        Cursor cursor = dbHelper.getReadableDatabase().query(TABLE_PARKING_SESSIONS,
                null, null, null, null, null, COL_START_TIME + " DESC", "1");
        try {
            if (!cursor.moveToFirst()) return null;
            ParkingSessionEntity session = new ParkingSessionEntity(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_PARKING_AREA_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_PARKING_AREA_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_PARKED_LOCATION)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COL_START_TIME)));
            session.id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
            return session;
        } finally {
            cursor.close();
        }
    }

    public long startSession(ParkingArea area, String parkedLocation) {
        return startSession(area, parkedLocation, area.latitude, area.longitude);
    }

    public long startSession(ParkingArea area, String parkedLocation, double latitude, double longitude) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(TABLE_PARKING_SESSIONS, null, null); // only one active session at a time
        ContentValues values = new ContentValues();
        values.put(COL_PARKING_AREA_ID, area.id);
        values.put(COL_PARKING_AREA_NAME, area.name);
        values.put(COL_PARKED_LOCATION, parkedLocation);
        values.put(COL_LATITUDE, latitude);
        values.put(COL_LONGITUDE, longitude);
        values.put(COL_START_TIME, System.currentTimeMillis());
        long id = db.insert(TABLE_PARKING_SESSIONS, null, values);
        updateParking(area.id, +1);
        return id;
    }

    /** Moves the active session into parking_history, then clears it. */
    public void endSession() {
        ParkingSessionEntity active = getActiveSession();
        if (active == null) return;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COL_PARKING_AREA_ID, active.parkingAreaId);
            values.put(COL_PARKING_AREA_NAME, active.parkingAreaName);
            values.put(COL_PARKED_LOCATION, active.parkedLocation);
            values.put(COL_START_TIME, active.startTime);
            values.put(COL_END_TIME, System.currentTimeMillis());
            db.insert(TABLE_PARKING_HISTORY, null, values);
            updateParking(active.parkingAreaId, -1);
            db.delete(TABLE_PARKING_SESSIONS, null, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // ---------- Favorites ----------

    public boolean isFavorite(int parkingAreaId) {
        return DatabaseUtils.queryNumEntries(dbHelper.getReadableDatabase(), TABLE_FAVORITES,
                COL_PARKING_AREA_ID + " = ?", new String[]{String.valueOf(parkingAreaId)}) > 0;
    }

    public void addFavorite(int parkingAreaId) {
        Favorite favorite = new Favorite(parkingAreaId, System.currentTimeMillis());
        ContentValues values = new ContentValues();
        values.put(COL_PARKING_AREA_ID, favorite.parkingAreaId);
        values.put(COL_SAVED_AT, favorite.savedAt);
        dbHelper.getWritableDatabase().insertWithOnConflict(TABLE_FAVORITES, null, values,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    public void removeFavorite(int parkingAreaId) {
        dbHelper.getWritableDatabase().delete(TABLE_FAVORITES,
                COL_PARKING_AREA_ID + " = ?", new String[]{String.valueOf(parkingAreaId)});
    }

    public List<ParkingArea> getFavorites() {
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT a.* FROM " + TABLE_PARKING_AREAS + " a INNER JOIN " + TABLE_FAVORITES
                        + " f ON a." + COL_ID + " = f." + COL_PARKING_AREA_ID
                        + " ORDER BY f." + COL_SAVED_AT + " DESC", null);
        return readParkingAreas(cursor);
    }

    // ---------- History ----------

    public List<ParkingHistory> getHistory() {
        List<ParkingHistory> history = new ArrayList<>();
        Cursor cursor = dbHelper.getReadableDatabase().query(TABLE_PARKING_HISTORY,
                null, null, null, null, null, COL_END_TIME + " DESC");
        try {
            while (cursor.moveToNext()) {
                ParkingHistory item = new ParkingHistory(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_PARKING_AREA_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PARKING_AREA_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PARKED_LOCATION)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_START_TIME)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_END_TIME)));
                item.id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
                history.add(item);
            }
        } finally {
            cursor.close();
        }
        return history;
    }

    public void clearHistory() {
        dbHelper.getWritableDatabase().delete(TABLE_PARKING_HISTORY, null, null);
    }

    // ---------- Incident reports ----------

    public long saveIncident(IncidentReport report) {
        ContentValues values = new ContentValues();
        values.put(COL_PARKING_AREA_ID, report.parkingAreaId);
        values.put(COL_PARKING_AREA_NAME, report.parkingAreaName);
        values.put(COL_TYPE, report.type);
        values.put(COL_DESCRIPTION, report.description);
        values.put(COL_LOCATION, report.location);
        values.put(COL_REPORT_TIME, report.reportTime);
        return dbHelper.getWritableDatabase().insert(TABLE_INCIDENT_REPORTS, null, values);
    }

    public int incidentCount() {
        return (int) DatabaseUtils.queryNumEntries(dbHelper.getReadableDatabase(), TABLE_INCIDENT_REPORTS);
    }

   //update the number of available parking
    private void updateParking(int areaId, int change){
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE parking_areas SET baseOccupancyPercent = "
                        + "MAX(0, MIN(100, baseOccupancyPercent + ?)) WHERE id = ?",
                new Object[]{change, areaId});
    }
}
