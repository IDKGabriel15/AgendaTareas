package com.example.agendatareas.adapter;

import android.graphics.Paint;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendatareas.R;
import com.example.agendatareas.model.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private OnTaskClickListener listener;

    // Interfaz para comunicar eventos (Click normal y Checkbox) a la Activity
    public interface OnTaskClickListener {
        void onTaskClick(Task task);         // Para editar
        void onTaskCheck(Task task);         // Para marcar completada
    }

    public TaskAdapter(List<Task> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el diseño XML que acabamos de crear
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.tvTitle.setText(task.getTitulo());
        holder.tvDescription.setText(task.getDescripcion());
        holder.tvDate.setText(task.getFecha());

        // Evitamos que el listener se dispare durante el reciclaje de vistas
        holder.cbCompleted.setOnCheckedChangeListener(null);
        holder.cbCompleted.setChecked(task.isCompleted());

        // Efecto visual: Tachado si está completada
        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // Click en toda la fila para editar [cite: 53]
        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));

        // Click en el checkbox para marcar completada
        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompletada(isChecked ? 1 : 0);

            // Actualizar visualmente el tachado inmediatamente
            if (isChecked) {
                holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }

            listener.onTaskCheck(task);
        });

        // Guardamos la posición actual para usarla en el menú contextual
        holder.itemView.setTag(position);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    // Método para obtener una tarea por su posición (útil para eliminar)
    public Task getTaskAt(int position) {
        return taskList.get(position);
    }

    // ViewHolder: Mantiene las referencias a las vistas y el menú contextual
    // Implementa OnCreateContextMenuListener para cumplir con "Eliminar tarea: Opción en menú contextual"
    public static class TaskViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        TextView tvTitle, tvDescription, tvDate;
        CheckBox cbCompleted;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDate = itemView.findViewById(R.id.tvDate);
            cbCompleted = itemView.findViewById(R.id.cbCompleted);

            // Registrar el menú contextual en esta vista
            itemView.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            // Creamos la opción "Eliminar" en el menú flotante
            // menu.add(Grupo, ID, Orden, Texto)
            menu.add(this.getAdapterPosition(), 121, 0, "Eliminar");
        }
    }
}