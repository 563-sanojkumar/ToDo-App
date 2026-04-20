package com.example.sanojtodoapp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Window;
import android.widget.*;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    RecyclerView recyclerView;
    TaskAdapter adapter;
    DatabaseHelper db;
    List<Task> taskList;

    TextView totalTv, completedTv, pendingTv, emptyTv;
    EditText searchEt;
    FloatingActionButton fab;
    ChipGroup chipGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recycler_view);
        searchEt     = findViewById(R.id.search_et);
        fab          = findViewById(R.id.fab_add);
        totalTv      = findViewById(R.id.tv_total);
        completedTv  = findViewById(R.id.tv_completed);
        pendingTv    = findViewById(R.id.tv_pending);
        emptyTv      = findViewById(R.id.tv_empty);
        chipGroup    = findViewById(R.id.chip_group);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadTasks();

        // FAB — Add task
        fab.setOnClickListener(v -> showTaskDialog(null));

        // Search
        searchEt.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void onTextChanged(CharSequence s, int st, int b, int c) {
                if (s.toString().isEmpty()) loadTasks();
                else {
                    taskList = db.searchTasks(s.toString());
                    adapter.updateList(taskList);
                    toggleEmpty();
                }
            }
            public void afterTextChanged(Editable s) {}
        });

        // Category filter chips
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) { loadTasks(); return; }
            Chip chip = findViewById(checkedIds.get(0));
            if (chip == null) { loadTasks(); return; }
            String label = chip.getText().toString();
            if (label.equals("All")) loadTasks();
            else {
                taskList = db.getTasksByCategory(label);
                adapter.updateList(taskList);
                toggleEmpty();
            }
        });

        // Long press on title = clear completed
        findViewById(R.id.btn_clear_completed).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Clear Completed")
                    .setMessage("Delete all completed tasks?")
                    .setPositiveButton("Delete", (d, w) -> {
                        db.deleteCompletedTasks();
                        loadTasks();
                        Toast.makeText(this, "Completed tasks cleared!", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    void loadTasks() {
        taskList = db.getAllTasks();
        if (adapter == null) {
            adapter = new TaskAdapter(this, taskList, this);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateList(taskList);
        }
        updateStats();
        toggleEmpty();
    }

    void updateStats() {
        totalTv.setText(String.valueOf(db.getTotalCount()));
        completedTv.setText(String.valueOf(db.getCompletedCount()));
        pendingTv.setText(String.valueOf(db.getPendingCount()));
    }

    void toggleEmpty() {
        emptyTv.setVisibility(taskList.isEmpty() ? TextView.VISIBLE : TextView.GONE);
        recyclerView.setVisibility(taskList.isEmpty() ? RecyclerView.GONE : RecyclerView.VISIBLE);
    }

    // Add / Edit dialog
    void showTaskDialog(Task existingTask) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_task);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(
                (int)(getResources().getDisplayMetrics().widthPixels * 0.92f),
                LinearLayout.LayoutParams.WRAP_CONTENT);

        EditText titleEt    = dialog.findViewById(R.id.et_title);
        EditText descEt     = dialog.findViewById(R.id.et_desc);
        Spinner  prioritySp = dialog.findViewById(R.id.spinner_priority);
        Spinner  categorySp = dialog.findViewById(R.id.spinner_category);
        Button   saveBtn    = dialog.findViewById(R.id.btn_save);
        Button   cancelBtn  = dialog.findViewById(R.id.btn_cancel);
        TextView dialogTitle= dialog.findViewById(R.id.dialog_title);

        // Spinners
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"High", "Medium", "Low"});
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySp.setAdapter(priorityAdapter);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Work", "Personal", "Shopping", "Other"});
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySp.setAdapter(categoryAdapter);

        // Pre-fill if editing
        if (existingTask != null) {
            dialogTitle.setText("Edit Task");
            titleEt.setText(existingTask.getTitle());
            descEt.setText(existingTask.getDescription());
            prioritySp.setSelection(getPriorityIndex(existingTask.getPriority()));
            categorySp.setSelection(getCategoryIndex(existingTask.getCategory()));
        } else {
            dialogTitle.setText("New Task");
        }

        saveBtn.setOnClickListener(v -> {
            String title = titleEt.getText().toString().trim();
            if (title.isEmpty()) {
                titleEt.setError("Title is required");
                return;
            }
            String desc     = descEt.getText().toString().trim();
            String priority = prioritySp.getSelectedItem().toString();
            String category = categorySp.getSelectedItem().toString();
            String date     = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(new Date());

            if (existingTask != null) {
                existingTask.setTitle(title);
                existingTask.setDescription(desc);
                existingTask.setPriority(priority);
                existingTask.setCategory(category);
                db.updateTask(existingTask);
                Toast.makeText(this, "Task updated!", Toast.LENGTH_SHORT).show();
            } else {
                Task task = new Task(title, desc, priority, category, false, date);
                db.addTask(task);
                Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
            loadTasks();
        });

        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onTaskChecked(Task task, boolean isChecked) {
        task.setCompleted(isChecked);
        db.updateCompletion(task.getId(), isChecked);
        updateStats();
        // Refresh to re-sort
        loadTasks();
    }

    @Override
    public void onTaskEdit(Task task) {
        showTaskDialog(task);
    }

    @Override
    public void onTaskDelete(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete \"" + task.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteTask(task.getId());
                    loadTasks();
                    Toast.makeText(this, "Task deleted!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    int getPriorityIndex(String p) {
        switch (p) { case "High": return 0; case "Medium": return 1; default: return 2; }
    }
    int getCategoryIndex(String c) {
        switch (c) { case "Work": return 0; case "Personal": return 1;
            case "Shopping": return 2; default: return 3; }
    }
}