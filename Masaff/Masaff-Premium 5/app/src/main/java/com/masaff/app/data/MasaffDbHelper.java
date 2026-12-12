package com.masaff.app.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Creates and upgrades the Masaff SQLite database.
 */
public class MasaffDbHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "masaff.db";
    public static final int DATABASE_VERSION = 1;

    // Table names
    public static final String TABLE_PARKING_AREAS = "parking_areas";
    public static final String TABLE_PARKING_SESSIONS = "parking_sessions";
    public static final String TABLE_FAVORITES = "favorites";
    public static final String TABLE_PARKING_HISTORY = "parking_history";
    public static final String TABLE_INCIDENT_REPORTS = "incident_reports";

    // Shared column names
    public static final String COL_ID = "id";
    public static final String COL_PARKING_AREA_ID = "parkingAreaId";
    public static final String COL_PARKING_AREA_NAME = "parkingAreaName";
    public static final String COL_PARKED_LOCATION = "parkedLocation";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";
    public static final String COL_START_TIME = "startTime";

    // parking_areas columns
    public static final String COL_NAME = "name";
    public static final String COL_LOCATION_LABEL = "locationLabel";
    public static final String COL_TOTAL_SPACES = "totalSpaces";
    public static final String COL_OCCUPANCY = "baseOccupancyPercent";

    // favorites columns
    public static final String COL_SAVED_AT = "savedAt";

    // parking_history columns
    public static final String COL_END_TIME = "endTime";

    // incident_reports columns
    public static final String COL_TYPE = "type";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_LOCATION = "location";
    public static final String COL_REPORT_TIME = "reportTime";

    private static final String CREATE_PARKING_AREAS = "CREATE TABLE " + TABLE_PARKING_AREAS + " ("
            + COL_ID + " INTEGER PRIMARY KEY, "
            + COL_NAME + " TEXT NOT NULL, "
            + COL_LOCATION_LABEL + " TEXT, "
            + COL_TOTAL_SPACES + " INTEGER NOT NULL, "
            + COL_OCCUPANCY + " INTEGER NOT NULL, "
            + COL_LATITUDE + " REAL, "
            + COL_LONGITUDE + " REAL)";

    private static final String CREATE_PARKING_SESSIONS = "CREATE TABLE " + TABLE_PARKING_SESSIONS + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_PARKING_AREA_ID + " INTEGER NOT NULL, "
            + COL_PARKING_AREA_NAME + " TEXT, "
            + COL_PARKED_LOCATION + " TEXT, "
            + COL_LATITUDE + " REAL, "
            + COL_LONGITUDE + " REAL, "
            + COL_START_TIME + " INTEGER NOT NULL)";

    private static final String CREATE_FAVORITES = "CREATE TABLE " + TABLE_FAVORITES + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_PARKING_AREA_ID + " INTEGER NOT NULL UNIQUE, "
            + COL_SAVED_AT + " INTEGER NOT NULL)";

    private static final String CREATE_PARKING_HISTORY = "CREATE TABLE " + TABLE_PARKING_HISTORY + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_PARKING_AREA_ID + " INTEGER NOT NULL, "
            + COL_PARKING_AREA_NAME + " TEXT, "
            + COL_PARKED_LOCATION + " TEXT, "
            + COL_START_TIME + " INTEGER NOT NULL, "
            + COL_END_TIME + " INTEGER NOT NULL)";

    private static final String CREATE_INCIDENT_REPORTS = "CREATE TABLE " + TABLE_INCIDENT_REPORTS + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_PARKING_AREA_ID + " INTEGER NOT NULL, "
            + COL_PARKING_AREA_NAME + " TEXT, "
            + COL_TYPE + " TEXT NOT NULL, "
            + COL_DESCRIPTION + " TEXT NOT NULL, "
            + COL_LOCATION + " TEXT NOT NULL, "
            + COL_REPORT_TIME + " INTEGER NOT NULL)";

    public MasaffDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_PARKING_AREAS);
        db.execSQL(CREATE_PARKING_SESSIONS);
        db.execSQL(CREATE_FAVORITES);
        db.execSQL(CREATE_PARKING_HISTORY);
        db.execSQL(CREATE_INCIDENT_REPORTS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INCIDENT_REPORTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PARKING_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PARKING_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PARKING_AREAS);
        onCreate(db);
    }
}
