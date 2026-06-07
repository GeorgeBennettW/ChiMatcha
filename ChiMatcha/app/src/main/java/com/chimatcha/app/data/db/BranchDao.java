package com.chimatcha.app.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.chimatcha.app.data.entity.Branch;
import java.util.List;

@Dao
public interface BranchDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<Branch> branches);

    @Query("SELECT * FROM branches")
    LiveData<List<Branch>> getAll();

    @Query("SELECT * FROM branches WHERE id = :id LIMIT 1")
    Branch getById(int id);

    @Query("SELECT COUNT(*) FROM branches")
    int count();
}
