package com.chimatcha.app.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.chimatcha.app.data.entity.Order;
import java.util.List;

@Dao
public interface OrderDao {
    @Insert
    long insert(Order order);

    @Update
    void update(Order order);

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createdAt DESC")
    LiveData<List<Order>> getByStatus(String status);

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    LiveData<List<Order>> getAll();

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    Order getById(int id);

    @Query("SELECT COUNT(*) FROM orders")
    int countAll();

    @Query("DELETE FROM orders WHERE status = :status")
    void deleteByStatus(String status);
}
