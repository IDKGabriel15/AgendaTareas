package com.example.agendatareas.controller;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.agendatareas.R;
import com.example.agendatareas.database.DatabaseHelper;
import com.example.agendatareas.model.Task;

import java.util.Calendar;

public class AddEditTaskActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etDate;
    private Button btnSave;
    private DatabaseHelper dbHelper;
    private int taskId = -1; // -1 indica modo insertar (nuevo)
    private int isCompleted = 0; // Nueva variable para rastrear el estado

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        // Inicializar vistas
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        btnSave = findViewById(R.id.btnSave);

        dbHelper = new DatabaseHelper(this);

        // Configurar selector de fecha
        etDate.setOnClickListener(v -> showDatePicker());

        // Verificar si venimos a editar (recibimos datos del Intent)
        if (getIntent().hasExtra("taskId")) {
            taskId = getIntent().getIntExtra("taskId", -1);
            etTitle.setText(getIntent().getStringExtra("title"));
            etDescription.setText(getIntent().getStringExtra("desc"));
            etDate.setText(getIntent().getStringExtra("date"));
            isCompleted = getIntent().getIntExtra("completed", 0);
            setTitle("Editar Tarea"); // Cambiar título de la barra
        } else {
            setTitle("Nueva Tarea");
        }

        // Configurar botón guardar
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
            }
        });
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    // Formato simple: DD/MM/AAAA
                    String date = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                    etDate.setText(date);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        // Validación: No permitir campos vacíos
        if (title.isEmpty()) {
            etTitle.setError("El título es obligatorio");
            etTitle.requestFocus();
            return;
        }
        if (date.isEmpty()) {
            Toast.makeText(this, "Por favor seleccione una fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        Task task = new Task();
        task.setTitulo(title);
        task.setDescripcion(desc);
        task.setFecha(date);
        task.setCompletada(isCompleted);
        if (taskId != -1) {
            // Modo Actualizar
            task.setId(taskId);
            // Preservar el estado de "completada" si estuviéramos editando una tarea ya hecha
            // (Opcional, pero buena práctica. Aquí simplificamos reseteando o manteniendo lógica simple)
            dbHelper.updateTask(task);
            Toast.makeText(this, "Tarea actualizada", Toast.LENGTH_SHORT).show();
        } else {
            // Modo Insertar
            dbHelper.addTask(task);
            Toast.makeText(this, "Tarea guardada", Toast.LENGTH_SHORT).show();
        }

        finish(); // Cierra la actividad y vuelve a la lista
    }
}