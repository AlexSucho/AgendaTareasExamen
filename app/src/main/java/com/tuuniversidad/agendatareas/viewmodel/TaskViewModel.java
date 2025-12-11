package com.tuuniversidad.agendatareas.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.tuuniversidad.agendatareas.model.LogEntry;
import com.tuuniversidad.agendatareas.model.Task;
import com.tuuniversidad.agendatareas.repository.TaskRepository;
import java.util.List;

public class TaskViewModel extends AndroidViewModel {
    private TaskRepository repository;
    private LiveData<List<Task>> allTasks;
    private LiveData<List<LogEntry>> allLogs;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);
        allTasks = repository.getAllTasks();
        allLogs = repository.getAllLogs();
    }

    public LiveData<List<Task>> getAllTasks() {
        return allTasks;
    }

    public LiveData<List<LogEntry>> getAllLogs() {
        return allLogs;
    }

    public void insert(Task task) {
        repository.insert(task);
    }

    public void update(Task task) {
        repository.update(task);
    }

    public void delete(Task task) {
        repository.delete(task);
    }

    public void syncTask(Task task, TaskRepository.SyncCallback callback) {
        repository.syncTask(task, callback);
    }

    public void syncAllPendingTasks(TaskRepository.SyncCallback callback) {
        repository.syncAllPendingTasks(callback);
    }

    public void clearAllLogs() {
        repository.clearAllLogs();
    }
}
