package com.tuuniversidad.agendatareas.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tuuniversidad.agendatareas.R;
import com.tuuniversidad.agendatareas.model.LogEntry;
import java.util.ArrayList;
import java.util.List;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {
    private List<LogEntry> logs = new ArrayList<>();

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_log, parent, false);
        return new LogViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        LogEntry currentLog = logs.get(position);

        holder.tvEvent.setText(currentLog.getEvent());
        holder.tvDetails.setText(currentLog.getDetails());
        holder.tvTimestamp.setText(currentLog.getFormattedTimestamp());

        int color = getColorForEvent(currentLog.getEvent());
        holder.tvEvent.setTextColor(color);
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    public void setLogs(List<LogEntry> logs) {
        this.logs = logs;
        notifyDataSetChanged();
    }

    private int getColorForEvent(String event) {
        if (event.contains("EXITOSA") || event.contains("CREADA")) {
            return Color.parseColor("#4CAF50");
        } else if (event.contains("ERROR")) {
            return Color.parseColor("#F44336");
        } else if (event.contains("MODIFICADA") || event.contains("ELIMINADA")) {
            return Color.parseColor("#FF9800");
        } else {
            return Color.parseColor("#2196F3");
        }
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvEvent, tvDetails, tvTimestamp;

        LogViewHolder(View itemView) {
            super(itemView);
            tvEvent = itemView.findViewById(R.id.tvEvent);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }
    }
}