package com.rvsolution.qrcodegenerator.roomdb.myqr;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {

    @Query("SELECT * FROM task")
    List<Task> getAll();

    @Insert
    void insert(Task task);

    @Query("DELETE FROM task")
    void delete();

    @Update
    void update(Task task);

}
