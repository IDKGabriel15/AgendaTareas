package com.example.agendatareas.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper; //Herramienta para gestionar la base de datos
import android.content.ContentValues; //Es como una caja para transportar los datos
import android.database.Cursor; //Un cursor que sirve como puntero para leer resultados
import java.util.ArrayList;
import java.util.List;
import com.example.agendatareas.model.Task;

//Nuestra clase principal hereda del helper los métodos que se necesitan
public class DatabaseHelper extends SQLiteOpenHelper {
    //Nombre del archivo fisico que se guardara en el dispositivo
    private static final String DATABASE_NAME = "agenda.db";
    //Versión de la base de datos, para hacer una app mantenible en el tiempo
    private static final int DATABASE_VERSION = 1;
    //Constantes para evitar errores de tipeo, hacerlo asi brinda Seguridad, Mantenimiento y Facilidad
    public static final String TABLE_TASKS = "tareas";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "titulo";
    public static final String COLUMN_DESCRIPTION = "descripcion";
    public static final String COLUMN_DATE = "fecha";
    public static final String COLUMN_COMPLETED = "completada";
    //String para crear la tabla
    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_TASKS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITLE + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_COMPLETED + " INTEGER DEFAULT 0" +
                    ");";
    //Se instancia el databaseHelper de la clase padre
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    // En caso de actualización, eliminamos la tabla anterior y la creamos de nuevo
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    // 1. CREAR (Create): Metodo para insertar una nueva tarea
    public long addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TITLE, task.getTitulo());
        values.put(COLUMN_DESCRIPTION, task.getDescripcion());
        values.put(COLUMN_DATE, task.getFecha());
        values.put(COLUMN_COMPLETED, task.getCompletada());

        // Insertar fila
        long id = db.insert(TABLE_TASKS, null, values);
        db.close();
        return id;
    }

    // 2. LEER (Read): Obtener todas las tareas para la listas
    public List<Task> getAllTasks() {
        List<Task> taskList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_TASKS + " ORDER BY " + COLUMN_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task();
                task.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                task.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
                task.setDescripcion(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
                task.setFecha(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                task.setCompletada(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)));

                taskList.add(task);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return taskList;
    }

    // 3. ACTUALIZAR (Update): Editar tarea o marcar como completada
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TITLE, task.getTitulo());
        values.put(COLUMN_DESCRIPTION, task.getDescripcion());
        values.put(COLUMN_DATE, task.getFecha());
        values.put(COLUMN_COMPLETED, task.getCompletada());

        return db.update(TABLE_TASKS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(task.getId())});
    }

    // 4. ELIMINAR (Delete): Borrar una tarea
    public void deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TASKS, COLUMN_ID + " = ?",
                new String[]{String.valueOf(taskId)});
        db.close();
    }
}