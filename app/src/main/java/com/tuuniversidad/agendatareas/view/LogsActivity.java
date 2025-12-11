package com.tuuniversidad.agendatareas.view;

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
import com.tuuniversidad.agendatareas.R;
import com.tuuniversidad.agendatareas.viewmodel.TaskViewModel;

public class LogsActivity extends AppCompatActivity {
    private TaskViewModel taskViewModel;
    private LogAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logs);

        setTitle("Registro de Eventos");

        RecyclerView recyclerView = findViewById(R.id.recyclerViewLogs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new LogAdapter();
        recyclerView.setAdapter(adapter);

        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        taskViewModel.getAllLogs().observe(this, logs -> {
            adapter.setLogs(logs);
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_logs, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_clear_logs) {
            showClearLogsDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showClearLogsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Limpiar Logs")
                .setMessage("¿Desea eliminar todos los registros de eventos?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    taskViewModel.clearAllLogs();
                    Toast.makeText(this, "Logs eliminados", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

