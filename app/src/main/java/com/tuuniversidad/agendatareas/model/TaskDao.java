package com.tuuniversidad.agendatareas.model;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;

@Dao
public interface TaskDao {
    @Insert
    long insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    LiveData<List<Task>> getAllTasks();

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    Task getTaskById(int taskId);

    @Query("SELECT * FROM tasks WHERE synced = 0")
    List<Task> getUnsyncedTasks();

    @Query("UPDATE tasks SET synced = 1 WHERE id = :taskId")
    void markAsSynced(int taskId);

    @Query("DELETE FROM tasks")
    void deleteAllTasks();
}
