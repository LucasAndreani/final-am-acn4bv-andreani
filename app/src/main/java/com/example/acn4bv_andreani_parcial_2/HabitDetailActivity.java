package com.example.acn4bv_andreani_parcial_2;

import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.acn4bv_andreani_parcial_2.data.DataCallback;
import com.example.acn4bv_andreani_parcial_2.data.DatabaseHelper;
import com.example.acn4bv_andreani_parcial_2.data.UserRepository;
import com.example.acn4bv_andreani_parcial_2.model.Habit;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Detalle de un hábito recibido como Parcelable. Permite sumarlo a la agenda del día
 * seleccionado (SQLite) y registra la acción en el perfil del usuario (Firestore).
 */
public class HabitDetailActivity extends AppCompatActivity {

    private Habit habit;
    private String targetDate;
    private Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habit_detail);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            habit = readHabit(extras);
            targetDate = extras.getString(IntentKeys.EXTRA_SELECTED_DATE);
        }
        if (habit == null) {
            Toast.makeText(this, R.string.generic_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (targetDate == null) {
            targetDate = new SimpleDateFormat(IntentKeys.DB_DATE_PATTERN, Locale.getDefault()).format(new Date());
        }

        ImageView ivImage = findViewById(R.id.iv_habit_detail_image);
        ImageButton btnBack = findViewById(R.id.btn_habit_detail_back);
        TextView tvCategory = findViewById(R.id.tv_habit_detail_category);
        TextView tvTitle = findViewById(R.id.tv_habit_detail_title);
        TextView tvTime = findViewById(R.id.tv_habit_detail_time);
        TextView tvDescription = findViewById(R.id.tv_habit_detail_description);
        TextView tvTargetDate = findViewById(R.id.tv_habit_detail_target_date);
        btnAdd = findViewById(R.id.btn_add_habit);

        tvCategory.setText(habit.getCategory());
        tvTitle.setText(habit.getTitle());
        tvTime.setText(getString(R.string.habit_time_duration_template,
                habit.getSuggestedTime(), habit.getDurationMinutes()));
        tvDescription.setText(habit.getDescription());
        tvTargetDate.setText(getString(R.string.habit_target_date_template, formatDisplayDate(targetDate)));

        Glide.with(this)
                .load(habit.getImageUrl())
                .placeholder(R.drawable.bg_image_placeholder)
                .error(R.drawable.ic_task_default)
                .centerCrop()
                .into(ivImage);

        btnBack.setOnClickListener(v -> finish());
        btnAdd.setOnClickListener(v -> addHabitToAgenda());
    }

    @SuppressWarnings("deprecation")
    private Habit readHabit(Bundle extras) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return extras.getParcelable(IntentKeys.EXTRA_HABIT, Habit.class);
        }
        return extras.getParcelable(IntentKeys.EXTRA_HABIT);
    }

    private void addHabitToAgenda() {
        btnAdd.setEnabled(false);

        DatabaseHelper db = new DatabaseHelper(this);
        boolean saved = db.insertTask(habit.toTask(targetDate));
        if (!saved) {
            btnAdd.setEnabled(true);
            Toast.makeText(this, R.string.habit_add_error, Toast.LENGTH_SHORT).show();
            return;
        }

        // Registramos en Firestore que el usuario sumó este hábito (contador + lista de ids)
        new UserRepository().registerHabitAdded(habit.getId(), new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
            }

            @Override
            public void onError(String message) {
            }
        });

        Toast.makeText(this,
                getString(R.string.habit_added, habit.getTitle(), formatDisplayDate(targetDate)),
                Toast.LENGTH_LONG).show();
        setResult(RESULT_OK);
        finish();
    }

    private String formatDisplayDate(String dateString) {
        try {
            Date date = new SimpleDateFormat(IntentKeys.DB_DATE_PATTERN, Locale.getDefault()).parse(dateString);
            SimpleDateFormat displayFormat = new SimpleDateFormat("EEEE d 'de' MMMM", new Locale("es", "ES"));
            return date != null ? displayFormat.format(date) : dateString;
        } catch (ParseException e) {
            return dateString;
        }
    }
}
