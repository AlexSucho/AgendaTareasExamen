package com.tuuniversidad.agendatareas.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.tuuniversidad.agendatareas.api.RetrofitClient;
import com.tuuniversidad.agendatareas.model.*;
import com.tuuniversidad.agendatareas.utils.LogManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {
    private TaskDao taskDao;
    private LogDao logDao;
    private LiveData<List<Task>> allTasks;
    private LiveData<List<LogEntry>> allLogs;
    private ExecutorService executorService;
    private LogManager logManager;

    public TaskRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        taskDao = database.taskDao();
        logDao = database.logDao();
        allTasks = taskDao.getAllTasks();
        allLogs = logDao.getAllLogs();
        executorService = Executors.newFixedThreadPool(4);
        logManager = new LogManager(application);
    }

    public LiveData<List<Task>> getAllTasks() {
        return allTasks;
    }

    public LiveData<List<LogEntry>> getAllLogs() {
        return allLogs;
    }

    public void insert(Task task) {
        executorService.execute(() -> {
            long id = taskDao.insert(task);
            logManager.log("TAREA_CREADA", "ID: " + id + " | Título: " + task.getTitle());
        });
    }

    public void update(Task task) {
        executorService.execute(() -> {
            task.setUpdatedAt(System.currentTimeMillis());
            taskDao.update(task);
            logManager.log("TAREA_MODIFICADA", "ID: " + task.getId() + " | Título: " + task.getTitle());
        });
    }

    public void delete(Task task) {
        executorService.execute(() -> {
            taskDao.delete(task);
            logManager.log("TAREA_ELIMINADA", "ID: " + task.getId() + " | Título: " + task.getTitle());
        });
    }

    public void syncTask(Task task, SyncCallback callback) {
        logManager.log("INICIANDO_SINCRONIZACION", "ID: " + task.getId());

        RetrofitClient.getApiService().syncTask(task).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    executorService.execute(() -> {
                        taskDao.markAsSynced(task.getId());
                        logManager.log("SINCRONIZACION_EXITOSA",
                                "ID: " + task.getId() + " | Código: " + response.code());
                    });
                    callback.onSuccess();
                } else {
                    logManager.log("ERROR_SINCRONIZACION",
                            "ID: " + task.getId() + " | Código: " + response.code());
                    callback.onError("Error HTTP: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                logManager.log("ERROR_SINCRONIZACION",
                        "ID: " + task.getId() + " | Error: " + t.getMessage());
                callback.onError("Error de red: " + t.getMessage());
            }
        });
    }

    public void syncAllPendingTasks(SyncCallback callback) {
        executorService.execute(() -> {
            List<Task> unsyncedTasks = taskDao.getUnsyncedTasks();

            if (unsyncedTasks.isEmpty()) {
                logManager.log("SINCRONIZACION_MASIVA", "No hay tareas pendientes");
                callback.onSuccess();
                return;
            }

            logManager.log("SINCRONIZACION_MASIVA", "Sincronizando " + unsyncedTasks.size() + " tareas");

            final int[] completedCount = {0};
            final int totalTasks = unsyncedTasks.size();

            for (Task task : unsyncedTasks) {
                syncTask(task, new SyncCallback() {
                    @Override
                    public void onSuccess() {
                        completedCount[0]++;
                        if (completedCount[0] == totalTasks) {
                            callback.onSuccess();
                        }
                    }

                    @Override
                    public void onError(String error) {
                        completedCount[0]++;
                        if (completedCount[0] == totalTasks) {
                            callback.onSuccess();
                        }
                    }
                });
            }
        });
    }

    public void clearAllLogs() {
        executorService.execute(() -> {
            logDao.deleteAllLogs();
            logManager.log("LOGS_ELIMINADOS", "Todos los logs han sido eliminados");
        });
    }

    public interface SyncCallback {
        void onSuccess();
        void onError(String error);
    }
}

