package com.masaff.app.data;

public class Favorite {
    public long id;
    public int parkingAreaId;
    public long savedAt;

    public Favorite(int parkingAreaId, long savedAt) {
        this.parkingAreaId = parkingAreaId;
        this.savedAt = savedAt;
    }
}
