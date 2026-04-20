package com.example.sanojtodoapp;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private Context context;
    private OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onTaskChecked(Task task, boolean isChecked);
        void onTaskEdit(Task task);
        void onTaskDelete(Task task);
    }

    public TaskAdapter(Context context, List<Task> taskList, OnTaskActionListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.titleTv.setText(task.getTitle());
        holder.descTv.setText(task.getDescription());
        holder.categoryTv.setText(task.getCategory());
        holder.dateTv.setText(task.getDateCreated());

        // ── Prevent checkbox listener firing during rebind ──
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(task.isCompleted());

        // ── Priority text + color + LEFT STRIP ──
        switch (task.getPriority()) {

            case "High":
                holder.priorityTv.setText("● High");
                holder.priorityTv.setTextColor(context.getColor(R.color.priority_high));
                // Left strip — red
                holder.priorityStrip.setBackgroundColor(
                        context.getColor(R.color.priority_high));
                break;

            case "Medium":
                holder.priorityTv.setText("● Medium");
                holder.priorityTv.setTextColor(context.getColor(R.color.priority_medium));
                // Left strip — orange
                holder.priorityStrip.setBackgroundColor(
                        context.getColor(R.color.priority_medium));
                break;

            default:
                holder.priorityTv.setText("● Low");
                holder.priorityTv.setTextColor(context.getColor(R.color.priority_low));
                // Left strip — green
                holder.priorityStrip.setBackgroundColor(
                        context.getColor(R.color.priority_low));
                break;
        }

        // ── Strikethrough + fade if completed ──
        if (task.isCompleted()) {
            holder.titleTv.setPaintFlags(
                    holder.titleTv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.titleTv.setAlpha(0.45f);
            holder.descTv.setAlpha(0.45f);
            holder.priorityTv.setAlpha(0.45f);
        } else {
            holder.titleTv.setPaintFlags(
                    holder.titleTv.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.titleTv.setAlpha(1f);
            holder.descTv.setAlpha(1f);
            holder.priorityTv.setAlpha(1f);
        }

        // ── Listeners ──
        holder.checkBox.setOnCheckedChangeListener((cb, isChecked) ->
                listener.onTaskChecked(task, isChecked));

        holder.editBtn.setOnClickListener(v -> listener.onTaskEdit(task));
        holder.deleteBtn.setOnClickListener(v -> listener.onTaskDelete(task));
    }

    @Override
    public int getItemCount() { return taskList.size(); }

    public void updateList(List<Task> newList) {
        taskList = newList;
        notifyDataSetChanged();
    }

    // ── ViewHolder ──
    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView titleTv, descTv, priorityTv, categoryTv, dateTv;
        CheckBox checkBox;
        ImageButton editBtn, deleteBtn;
        View priorityStrip;   // ← NEW

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTv       = itemView.findViewById(R.id.task_title);
            descTv        = itemView.findViewById(R.id.task_desc);
            priorityTv    = itemView.findViewById(R.id.task_priority);
            categoryTv    = itemView.findViewById(R.id.task_category);
            dateTv        = itemView.findViewById(R.id.task_date);
            checkBox      = itemView.findViewById(R.id.task_checkbox);
            editBtn       = itemView.findViewById(R.id.btn_edit);
            deleteBtn     = itemView.findViewById(R.id.btn_delete);
            priorityStrip = itemView.findViewById(R.id.priority_strip);  // ← NEW
        }
    }
}