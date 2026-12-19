package com.example.acn4bv_andreani_parcial_2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acn4bv_andreani_parcial_2.data.DataCallback;
import com.example.acn4bv_andreani_parcial_2.data.HabitRepository;
import com.example.acn4bv_andreani_parcial_2.model.Habit;

import java.util.List;

/**
 * Catálogo de hábitos: trae la colección "habits" de Firestore y la muestra en un RecyclerView.
 */
public class HabitsActivity extends AppCompatActivity implements HabitsAdapter.OnHabitClickListener {

    private HabitsAdapter adapter;
    private ProgressBar progressHabits;
    private LinearLayout layoutError;
    private TextView tvError;

    private HabitRepository habitRepository;
    private String selectedDate;

    // Si el usuario agrega un hábito desde el detalle, avisamos a la Agenda al volver
    private final ActivityResultLauncher<Intent> detailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    setResult(RESULT_OK);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habits);

        habitRepository = new HabitRepository();
        selectedDate = getIntent().getStringExtra(IntentKeys.EXTRA_SELECTED_DATE);

        ImageButton btnBack = findViewById(R.id.btn_habits_back);
        RecyclerView rvHabits = findViewById(R.id.rv_habits);
        progressHabits = findViewById(R.id.progress_habits);
        layoutError = findViewById(R.id.layout_habits_error);
        tvError = findViewById(R.id.tv_habits_error);
        Button btnRetry = findViewById(R.id.btn_habits_retry);

        adapter = new HabitsAdapter(this);
        rvHabits.setLayoutManager(new LinearLayoutManager(this));
        rvHabits.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnRetry.setOnClickListener(v -> loadHabits());

        loadHabits();
    }

    private void loadHabits() {
        progressHabits.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);

        habitRepository.getHabits(new DataCallback<List<Habit>>() {
            @Override
            public void onSuccess(List<Habit> habits) {
                progressHabits.setVisibility(View.GONE);
                if (habits.isEmpty()) {
                    showError(getString(R.string.habits_empty));
                    return;
                }
                adapter.setHabits(habits);
                Toast.makeText(HabitsActivity.this,
                        getString(R.string.habits_loaded, habits.size()), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                progressHabits.setVisibility(View.GONE);
                String detail = message != null ? message : getString(R.string.generic_error);
                String text = getString(R.string.habits_load_error, detail);
                showError(text);
                Toast.makeText(HabitsActivity.this, text, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showError(String message) {
        tvError.setText(message);
        layoutError.setVisibility(View.VISIBLE);
    }

    @Override
    public void onHabitClick(Habit habit) {
        // El hábito viaja completo como Parcelable dentro de un Bundle
        Bundle bundle = new Bundle();
        bundle.putParcelable(IntentKeys.EXTRA_HABIT, habit);
        bundle.putString(IntentKeys.EXTRA_SELECTED_DATE, selectedDate);

        Intent intent = new Intent(this, HabitDetailActivity.class);
        intent.putExtras(bundle);
        detailLauncher.launch(intent);
    }
}
