package com.example.agendatareas.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendatareas.R;
import com.example.agendatareas.adapter.TaskAdapter;
import com.example.agendatareas.database.DatabaseHelper;
import com.example.agendatareas.model.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private TaskAdapter adapter;
    private List<Task> taskList;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar vistas y BD
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        dbHelper = new DatabaseHelper(this);
        taskList = new ArrayList<>();

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Acción del botón flotante: Ir a pantalla de agregar
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            startActivity(intent);
        });
    }

    // Cargamos las tareas en onResume para que la lista se refresque
    // automáticamente al volver de la pantalla de "Agregar/Editar"
    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        taskList = dbHelper.getAllTasks();

        // Creamos el adaptador y definimos qué pasa al hacer click
        adapter = new TaskAdapter(taskList, new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onTaskClick(Task task) {
                Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
                intent.putExtra("taskId", task.getId());
                intent.putExtra("title", task.getTitulo());
                intent.putExtra("desc", task.getDescripcion());
                intent.putExtra("date", task.getFecha());
                intent.putExtra("completed", task.getCompletada());

                startActivity(intent);
            }

            @Override
            public void onTaskCheck(Task task) {
                // Al marcar el checkbox, actualizamos en BD
                dbHelper.updateTask(task);
            }
        });

        recyclerView.setAdapter(adapter);
    }

    // Manejo del menú contextual "Eliminar" (definido en el Adapter)
    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == 121) { // 121 es el ID que pusimos en el Adapter
            // El groupId contiene la posición en la lista (truco usado en el Adapter)
            int position = item.getGroupId();
            Task taskToDelete = adapter.getTaskAt(position);

            // Eliminar de BD
            dbHelper.deleteTask(taskToDelete.getId());

            // Recargar la lista
            loadTasks();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}