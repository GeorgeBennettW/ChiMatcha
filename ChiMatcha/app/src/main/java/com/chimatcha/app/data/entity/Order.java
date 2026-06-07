package com.chimatcha.app.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "orders")
public class Order {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String orderNumber;
    public int branchId;
    public String branchName;
    public String status;        // "Preparing","Completed","Cancelled"
    public int currentStep;      // 1-4
    public String pickupType;    // "ASAP","Schedule"
    public long pickupTimeMillis;
    public String paymentMethod; // "Cash","E-Wallet","Card"
    public int subtotalIdr;
    public int discountIdr;
    public int taxIdr;
    public int totalIdr;
    public String itemsJson;
    public String primaryProductName;
    public String primaryProductImageResName;
    public String primaryItemCustomization;
    public int primaryItemPriceIdr;
    public int itemCount;
    public String etaText;
    public String itemsDetailJson;
    public long createdAt;
}
