package com.chimatcha.app.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class Product {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String description;
    public int priceIdr;
    public String imageResName;
    public String category;
    public float rating;
    public int reviewCount;

    public Product(String name, String description, int priceIdr,
                   String imageResName, String category, float rating, int reviewCount) {
        this.name = name;
        this.description = description;
        this.priceIdr = priceIdr;
        this.imageResName = imageResName;
        this.category = category;
        this.rating = rating;
        this.reviewCount = reviewCount;
    }
}
