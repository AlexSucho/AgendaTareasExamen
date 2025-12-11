package com.tuuniversidad.agendatareas.utils;

import android.content.Context;
import android.util.Log;
import com.tuuniversidad.agendatareas.model.AppDatabase;
import com.tuuniversidad.agendatareas.model.LogEntry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LogManager {
    private static final String TAG = "TaskApp";
    private AppDatabase database;
    private ExecutorService executorService;

    public LogManager(Context context) {
        database = AppDatabase.getInstance(context);
        executorService = Executors.newSingleThreadExecutor();
    }

    public void log(String event, String details) {
        executorService.execute(() -> {
            LogEntry logEntry = new LogEntry(event, details);
            database.logDao().insert(logEntry);
            Log.d(TAG, event + ": " + details);
        });
    }

    public void logInfo(String message) {
        log("INFO", message);
    }

    public void logError(String message) {
        log("ERROR", message);
    }

    public void logWarning(String message) {
        log("WARNING", message);
    }
}
