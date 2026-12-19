package com.example.acn4bv_andreani_parcial_2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.acn4bv_andreani_parcial_2.data.DataCallback;
import com.example.acn4bv_andreani_parcial_2.data.DatabaseHelper;
import com.example.acn4bv_andreani_parcial_2.data.UserRepository;
import com.example.acn4bv_andreani_parcial_2.model.UserProfile;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Perfil del usuario: lee el documento users/{uid} de Firestore, permite actualizar
 * nombre y objetivo, y muestra estadísticas de la base local.
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvUserName;
    private TextView tvEmail;
    private TextView tvHabitsAdded;
    private EditText editTextName;
    private EditText editTextGoal;
    private Button btnSave;
    private ProgressBar progressProfile;

    private UserRepository userRepository;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userRepository = new UserRepository();
        db = new DatabaseHelper(this);

        ImageButton btnBack = findViewById(R.id.btn_custom_back);
        Button btnLogout = findViewById(R.id.btn_logout);
        tvUserName = findViewById(R.id.tv_profile_user_name);
        tvEmail = findViewById(R.id.tv_profile_email);
        tvHabitsAdded = findViewById(R.id.tv_profile_habits_added);
        editTextName = findViewById(R.id.editTextProfileName);
        editTextGoal = findViewById(R.id.editTextProfileGoal);
        btnSave = findViewById(R.id.btn_save_profile);
        progressProfile = findViewById(R.id.progress_profile);

        // Datos recibidos desde AgendaActivity: se muestran mientras carga Firestore
        String userName = getIntent().getStringExtra(IntentKeys.EXTRA_USER_NAME);
        String email = getIntent().getStringExtra(IntentKeys.EXTRA_USER_EMAIL);
        if (userName == null) {
            userName = getString(R.string.default_user_name);
        }
        showHeader(userName, email);
        editTextName.setText(userName);

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveProfile());
        btnLogout.setOnClickListener(v -> logout());

        loadLocalStats();
        loadProfile();
    }

    private void showHeader(String name, String email) {
        tvUserName.setText(getString(R.string.profile_welcome_template, name));
        tvEmail.setText(email != null ? email : "");
    }

    private void loadProfile() {
        setLoading(true);
        userRepository.loadProfile(new DataCallback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile profile) {
                setLoading(false);
                String name = profile.getName();
                if (name == null || name.isEmpty()) {
                    name = getString(R.string.default_user_name);
                }
                showHeader(name, profile.getEmail());
                editTextName.setText(name);
                editTextGoal.setText(profile.getGoal());
                tvHabitsAdded.setText(getString(R.string.profile_habits_added_template,
                        (int) profile.getHabitsAdded()));
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(ProfileActivity.this,
                        getString(R.string.profile_loading_error, safeMessage(message)),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveProfile() {
        String name = editTextName.getText().toString().trim();
        String goal = editTextGoal.getText().toString().trim();

        if (name.isEmpty()) {
            editTextName.setError(getString(R.string.profile_name_required));
            Toast.makeText(this, R.string.profile_name_required, Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        userRepository.updateProfile(name, goal, new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                setLoading(false);
                getSharedPreferences(IntentKeys.PREF_NAME, MODE_PRIVATE)
                        .edit()
                        .putString(IntentKeys.PREF_USER_NAME, name)
                        .apply();
                showHeader(name, tvEmail.getText().toString());

                // Devolvemos el nombre actualizado a la Agenda
                Intent result = new Intent();
                result.putExtra(IntentKeys.EXTRA_USER_NAME, name);
                setResult(RESULT_OK, result);

                Toast.makeText(ProfileActivity.this, R.string.profile_updated, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(ProfileActivity.this,
                        getString(R.string.profile_update_error, safeMessage(message)),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadLocalStats() {
        TextView tvTaskCount = findViewById(R.id.tv_profile_task_count);
        TextView tvFirstTaskDate = findViewById(R.id.tv_profile_first_task_date);

        int totalTasks = db.getAllTasksCount();
        if (totalTasks > 0) {
            tvTaskCount.setText(getString(R.string.profile_task_count_template, totalTasks));
            tvFirstTaskDate.setText(getString(R.string.profile_first_task_date_template,
                    formatDisplayDate(db.getFirstTaskDate())));
        } else {
            tvTaskCount.setText(R.string.profile_no_tasks_recorded);
            tvFirstTaskDate.setVisibility(View.GONE);
        }
    }

    private void logout() {
        userRepository.logout();
        Toast.makeText(this, R.string.logout_success, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String formatDisplayDate(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat dbFormat = new SimpleDateFormat(IntentKeys.DB_DATE_PATTERN, Locale.getDefault());
            Date date = dbFormat.parse(dateString);
            SimpleDateFormat displayFormat = new SimpleDateFormat("d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
            return date != null ? displayFormat.format(date) : dateString;
        } catch (ParseException e) {
            return dateString;
        }
    }

    private void setLoading(boolean loading) {
        progressProfile.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
    }

    private String safeMessage(String message) {
        return message != null ? message : getString(R.string.generic_error);
    }
}
