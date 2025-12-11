package com.tuuniversidad.agendatareas.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.tuuniversidad.agendatareas.R;
import com.tuuniversidad.agendatareas.model.Task;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private List<Task> tasks = new ArrayList<>();
    private OnItemClickListener listener;
    private OnDeleteClickListener deleteListener;
    private OnSyncClickListener syncListener;

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task currentTask = tasks.get(position);

        holder.tvTitle.setText(currentTask.getTitle());
        holder.tvDescription.setText(currentTask.getDescription());

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String dateText = "Creado: " + sdf.format(new Date(currentTask.getCreatedAt()));
        holder.tvDate.setText(dateText);

        if (currentTask.isSynced()) {
            holder.tvSyncStatus.setText("✓ Sincronizado");
            holder.tvSyncStatus.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            holder.tvSyncStatus.setText("○ Pendiente");
            holder.tvSyncStatus.setTextColor(Color.parseColor("#FF9800"));
        }

        if (currentTask.getImagePath() != null && !currentTask.getImagePath().isEmpty()) {
            holder.ivTaskImage.setVisibility(View.VISIBLE);
            Glide.with(holder.itemView.getContext())
                    .load(currentTask.getImagePath())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_error)
                    .centerCrop()
                    .into(holder.ivTaskImage);
        } else {
            holder.ivTaskImage.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvSyncStatus, tvDate;
        ImageView ivTaskImage;
        ImageButton btnDelete, btnSync;

        TaskViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvSyncStatus = itemView.findViewById(R.id.tvSyncStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            ivTaskImage = itemView.findViewById(R.id.ivTaskImage);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnSync = itemView.findViewById(R.id.btnSync);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(tasks.get(position));
                }
            });

            btnDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (deleteListener != null && position != RecyclerView.NO_POSITION) {
                    deleteListener.onDeleteClick(tasks.get(position));
                }
            });

            btnSync.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (syncListener != null && position != RecyclerView.NO_POSITION) {
                    syncListener.onSyncClick(tasks.get(position));
                }
            });
        }
    }

    public interface OnItemClickListener {
        void onItemClick(Task task);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Task task);
    }

    public interface OnSyncClickListener {
        void onSyncClick(Task task);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    public void setOnSyncClickListener(OnSyncClickListener listener) {
        this.syncListener = listener;
    }
}

