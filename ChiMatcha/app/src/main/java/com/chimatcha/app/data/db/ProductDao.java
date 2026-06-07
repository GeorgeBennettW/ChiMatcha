package com.chimatcha.app.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.chimatcha.app.data.entity.Product;
import java.util.List;

@Dao
public interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<Product> products);

    @Query("SELECT * FROM products")
    LiveData<List<Product>> getAll();

    @Query("SELECT * FROM products WHERE category = :category")
    LiveData<List<Product>> getByCategory(String category);

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    Product getById(int id);

    @Query("SELECT COUNT(*) FROM products")
    int count();

    @Query("SELECT * FROM products WHERE name LIKE '%' || :q || '%'")
    LiveData<List<Product>> search(String q);
}
