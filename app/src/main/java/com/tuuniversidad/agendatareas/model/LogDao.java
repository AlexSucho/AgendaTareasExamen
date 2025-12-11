package com.tuuniversidad.agendatareas.model;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;

@Dao
public interface LogDao {
    @Insert
    void insert(LogEntry logEntry);

    @Query("SELECT * FROM logs ORDER BY timestamp DESC LIMIT 100")
    LiveData<List<LogEntry>> getAllLogs();

    @Query("SELECT * FROM logs ORDER BY timestamp DESC")
    List<LogEntry> getAllLogsSync();

    @Query("DELETE FROM logs")
    void deleteAllLogs();

    @Query("SELECT COUNT(*) FROM logs")
    int getLogCount();
}
