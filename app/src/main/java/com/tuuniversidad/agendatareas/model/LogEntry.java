package com.tuuniversidad.agendatareas.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@Entity(tableName = "logs")
public class LogEntry {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String event;
    private String details;
    private long timestamp;

    public LogEntry(String event, String details) {
        this.event = event;
        this.details = details;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters
    public int getId() { return id; }
    public String getEvent() { return event; }
    public String getDetails() { return details; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setEvent(String event) { this.event = event; }
    public void setDetails(String details) { this.details = details; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    // Helper method
    public String getFormattedTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}
