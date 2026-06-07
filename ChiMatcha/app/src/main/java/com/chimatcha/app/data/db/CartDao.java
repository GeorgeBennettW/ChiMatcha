package com.chimatcha.app.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.chimatcha.app.data.entity.CartItem;
import java.util.List;

@Dao
public interface CartDao {
    @Insert
    void insert(CartItem item);

    @Insert
    void insertAll(List<CartItem> items);

    @Update
    void update(CartItem item);

    @Delete
    void delete(CartItem item);

    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    LiveData<List<CartItem>> getAll();

    @Query("SELECT * FROM cart_items WHERE id = :id LIMIT 1")
    CartItem fetchById(int id);

    @Query("SELECT SUM(priceTotalIdr) FROM cart_items")
    LiveData<Integer> getSubtotal();

    @Query("SELECT COUNT(*) FROM cart_items")
    LiveData<Integer> getCount();

    @Query("DELETE FROM cart_items")
    void clearAll();

    @Query("UPDATE cart_items SET qty = :qty, priceTotalIdr = :price WHERE id = :itemId")
    void updateQtyAndPrice(int itemId, int qty, int price);
}
