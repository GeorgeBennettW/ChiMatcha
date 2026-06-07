package com.chimatcha.app.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "branches")
public class Branch {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String address;
    public String distance;
    public String hours;
    public String queueStatus;
    public String queueColorType; // "success", "gold", "error"
    public String imageResName;
    public double lat;
    public double lng;

    public Branch(String name, String address, String distance, String hours,
                  String queueStatus, String queueColorType, String imageResName,
                  double lat, double lng) {
        this.name = name;
        this.address = address;
        this.distance = distance;
        this.hours = hours;
        this.queueStatus = queueStatus;
        this.queueColorType = queueColorType;
        this.imageResName = imageResName;
        this.lat = lat;
        this.lng = lng;
    }
}
