package com.example.agendatareas.model;

public class Task {
    private int id;
    private String titulo;
    private String descripcion;
    private String fecha;
    private int completada; // 0 = no, 1 = sí
    public Task() {
    }

    //Constructor para nuevas tareas
    public Task(String titulo, String descripcion, String fecha, int completada) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.completada = completada;
    }
    //Constructor para editar tareas
    public Task(int id, String titulo, String descripcion, String fecha, int completada) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.completada = completada;
    }

    //GETTERS y SETTERS
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getCompletada() {
        return completada;
    }

    public void setCompletada(int completada) {
        this.completada = completada;
    }
    public boolean isCompleted() {
        return completada == 1;
    }
}