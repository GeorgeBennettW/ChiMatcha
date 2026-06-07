package com.chimatcha.app.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cart_items")
public class CartItem {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int productId;
    public String productName;
    public String productImageResName;
    public int qty;
    public String size;        // "Regular", "Large"
    public String iceLevel;    // "No Ice", "Less Ice", "Regular Ice"
    public String sugarLevel;  // "0%","25%","50%","75%","100%"
    public String milkOption;  // "Oat Milk","Whole Milk","Almond Milk"
    public String addonsCsv;   // comma-separated addon names
    public String specialRequest;
    public int priceTotalIdr;
    public long addedAt;
}
