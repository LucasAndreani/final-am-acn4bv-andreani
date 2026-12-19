package com.example.acn4bv_andreani_parcial_2;

import android.os.Bundle;
import com.example.acn4bv_andreani_parcial_2.data.DatabaseHelper;
import com.example.acn4bv_andreani_parcial_2.model.Task;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class TasksListFragment extends Fragment implements TasksAdapter.OnTaskActionListener {

    private static final Pattern TIME_PATTERN = Pattern.compile("^(0[0-9]|1[0-9]|2[0-3]):[0-5][0-9]$");

    private TextView tvMonthYear;
    private TextView tvDayOfWeekDate;
    private TextView tvTasksCount;
    private TextView tvEmptyState;

    private String currentSearchQuery = "";

    private List<Task> tasksList;
    private TasksAdapter tasksAdapter;
    private DatabaseHelper db;
    private Calendar currentCalendar;

    public TasksListFragment() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new DatabaseHelper(requireContext());
        currentCalendar = Calendar.getInstance();
        tasksList = new ArrayList<>();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_tasks_list, container, false);

        tvMonthYear = v.findViewById(R.id.tv_month_year);
        tvDayOfWeekDate = v.findViewById(R.id.tv_day_of_week_date);
        tvTasksCount = v.findViewById(R.id.tv_tasks_count);
        tvEmptyState = v.findViewById(R.id.tv_empty_state);
        RecyclerView rvTasks = v.findViewById(R.id.rv_tasks);
        FloatingActionButton fabAddTask = v.findViewById(R.id.fab_add_task);
        ImageView btnPreviousDay = v.findViewById(R.id.btn_prev_day);
        ImageView btnNextDay = v.findViewById(R.id.btn_next_day);

        rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        tasksAdapter = new TasksAdapter(requireContext(), tasksList, this);
        rvTasks.setAdapter(tasksAdapter);

        updateDateDisplay();
        loadTasks();

        fabAddTask.setOnClickListener(view -> showAddTaskDialog(null));
        btnPreviousDay.setOnClickListener(view -> changeDay(-1));
        btnNextDay.setOnClickListener(view -> changeDay(1));

        return v;
    }

    /** Fecha del día que se está viendo, en el formato de la base local. */
    public String getSelectedDate() {
        return new SimpleDateFormat(IntentKeys.DB_DATE_PATTERN, Locale.getDefault())
                .format(currentCalendar.getTime());
    }

    public void reloadTasks() {
        if (tasksAdapter != null) {
            loadTasks();
        }
    }

    private void updateDateDisplay() {
        Locale spanish = new Locale("es", "ES");
        tvMonthYear.setText(new SimpleDateFormat("MMMM yyyy", spanish).format(currentCalendar.getTime()));
        tvDayOfWeekDate.setText(new SimpleDateFormat("EEEE, d", spanish).format(currentCalendar.getTime()));
    }

    private void loadTasks() {
        List<Task> allTasksForDate = db.getTasksForDate(getSelectedDate());
        List<Task> filteredTasks = new ArrayList<>();

        if (!currentSearchQuery.isEmpty()) {
            String query = currentSearchQuery.toLowerCase();
            for (Task task : allTasksForDate) {
                String description = task.getDescription() != null ? task.getDescription() : "";
                if (task.getTitle().toLowerCase().contains(query)
                        || description.toLowerCase().contains(query)) {
                    filteredTasks.add(task);
                }
            }
        } else {
            filteredTasks.addAll(allTasksForDate);
        }

        // Ordenamos los bloques por horario para que el día se lea de arriba hacia abajo
        filteredTasks.sort((a, b) -> a.getTime().compareTo(b.getTime()));

        tasksList = filteredTasks;
        tasksAdapter.setTasks(tasksList);

        tvTasksCount.setText(getString(R.string.tasks_count_template, tasksList.size()));
        tvEmptyState.setVisibility(tasksList.isEmpty() ? View.VISIBLE : View.GONE);

        if (tasksList.isEmpty() && !currentSearchQuery.isEmpty()) {
            Toast.makeText(requireContext(),
                    getString(R.string.no_tasks_found_for_search, currentSearchQuery),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void changeDay(int daysToAdd) {
        currentCalendar.add(Calendar.DAY_OF_YEAR, daysToAdd);
        updateDateDisplay();
        currentSearchQuery = "";
        loadTasks();
    }

    private void showAddTaskDialog(@Nullable Task taskToEdit) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_task, null);

        final EditText inputTitle = dialogView.findViewById(R.id.editTextTaskTitle);
        final EditText inputDescription = dialogView.findViewById(R.id.editTextTaskDescription);
        final EditText inputTime = dialogView.findViewById(R.id.editTextTaskTime);

        int dialogTitle = R.string.add_task_dialog_title;
        int positiveText = R.string.save_button_text;
        if (taskToEdit != null) {
            dialogTitle = R.string.edit_task_dialog_title;
            positiveText = R.string.update_button_text;
            inputTitle.setText(taskToEdit.getTitle());
            inputDescription.setText(taskToEdit.getDescription());
            inputTime.setText(taskToEdit.getTime());
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(dialogTitle)
                .setView(dialogView)
                .setPositiveButton(positiveText, null)
                .setNegativeButton(R.string.cancel_button_text, null)
                .create();

        // Sobrescribimos el click para que el diálogo no se cierre si hay errores de validación
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String title = inputTitle.getText().toString().trim();
            String description = inputDescription.getText().toString().trim();
            String time = inputTime.getText().toString().trim();

            if (title.isEmpty()) {
                inputTitle.setError(getString(R.string.task_title_cannot_be_empty));
                showToast(R.string.task_title_cannot_be_empty);
                return;
            }
            if (time.isEmpty()) {
                inputTime.setError(getString(R.string.task_time_cannot_be_empty));
                showToast(R.string.task_time_cannot_be_empty);
                return;
            }
            if (!TIME_PATTERN.matcher(time).matches()) {
                inputTime.setError(getString(R.string.task_time_invalid_format));
                showToast(R.string.task_time_invalid_format);
                return;
            }

            if (taskToEdit == null) {
                boolean ok = db.insertTask(new Task(title, description, time, getSelectedDate()));
                showToast(ok ? R.string.task_added_successfully : R.string.error_adding_task);
            } else {
                taskToEdit.setTitle(title);
                taskToEdit.setDescription(description);
                taskToEdit.setTime(time);
                boolean ok = db.updateTask(taskToEdit);
                showToast(ok ? R.string.task_updated_successfully : R.string.error_updating_task);
            }
            loadTasks();
            dialog.dismiss();
        }));

        dialog.show();
    }

    @Override
    public void onEditClick(Task task) {
        showAddTaskDialog(task);
    }

    @Override
    public void onDeleteClick(Task task) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_task_confirm_title)
                .setMessage(getString(R.string.delete_task_confirm_message, task.getTitle()))
                .setPositiveButton(R.string.delete_button_text, (dialog, which) -> {
                    boolean ok = db.deleteTask(task.getId());
                    showToast(ok ? R.string.task_deleted_successfully : R.string.error_deleting_task);
                    if (ok) {
                        loadTasks();
                    }
                })
                .setNegativeButton(R.string.cancel_button_text, null)
                .show();
    }

    public void filterTasksByText(String query) {
        this.currentSearchQuery = query;
        loadTasks();
    }

    public void clearSearchFilter() {
        this.currentSearchQuery = "";
        loadTasks();
    }

    private void showToast(@StringRes int messageRes) {
        Toast.makeText(requireContext(), messageRes, Toast.LENGTH_SHORT).show();
    }
}
