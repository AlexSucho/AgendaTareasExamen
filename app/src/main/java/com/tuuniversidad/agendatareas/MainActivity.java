package com.tuuniversidad.agendatareas.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tuuniversidad.agendatareas.R;
import com.tuuniversidad.agendatareas.repository.TaskRepository;
import com.tuuniversidad.agendatareas.viewmodel.TaskViewModel;

public class MainActivity extends AppCompatActivity {
    private TaskViewModel taskViewModel;
    private TaskAdapter adapter;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adapter = new TaskAdapter();
        recyclerView.setAdapter(adapter);

        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        taskViewModel.getAllTasks().observe(this, tasks -> {
            adapter.setTasks(tasks);
        });

        adapter.setOnItemClickListener(task -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            intent.putExtra("TASK_ID", task.getId());
            intent.putExtra("TASK_TITLE", task.getTitle());
            intent.putExtra("TASK_DESCRIPTION", task.getDescription());
            intent.putExtra("TASK_IMAGE", task.getImagePath());
            startActivity(intent);
        });

        adapter.setOnDeleteClickListener(task -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar eliminación")
                    .setMessage("¿Desea eliminar la tarea '" + task.getTitle() + "'?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        taskViewModel.delete(task);
                        Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        adapter.setOnSyncClickListener(task -> {
            Toast.makeText(this, "Sincronizando...", Toast.LENGTH_SHORT).show();
            taskViewModel.syncTask(task, new TaskRepository.SyncCallback() {
                @Override
                public void onSuccess() {
                    runOnUiThread(() ->
                            Toast.makeText(MainActivity.this, "✓ Tarea sincronizada", Toast.LENGTH_SHORT).show()
                    );
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() ->
                            Toast.makeText(MainActivity.this, "✗ Error: " + error, Toast.LENGTH_LONG).show()
                    );
                }
            });
        });

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_sync_all) {
            syncAllTasks();
            return true;
        } else if (id == R.id.action_view_logs) {
            startActivity(new Intent(this, LogsActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void syncAllTasks() {
        Toast.makeText(this, "Sincronizando todas las tareas...", Toast.LENGTH_SHORT).show();

        taskViewModel.syncAllPendingTasks(new TaskRepository.SyncCallback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "✓ Sincronización completa", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Sincronización finalizada con errores", Toast.LENGTH_LONG).show()
                );
            }
        });
    }
}