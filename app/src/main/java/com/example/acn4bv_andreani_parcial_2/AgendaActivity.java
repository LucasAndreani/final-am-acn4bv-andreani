package com.example.acn4bv_andreani_parcial_2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.acn4bv_andreani_parcial_2.data.UserRepository;

public class AgendaActivity extends AppCompatActivity {

    private static final String TAG_TASKS_FRAGMENT = "tasks_fragment";

    private TasksListFragment tasksListFragment;
    private TextView tvToolbarTitle;

    private UserRepository userRepository;
    private String userName;
    private String userEmail;

    // Al volver del perfil recibimos el nombre actualizado
    private final ActivityResultLauncher<Intent> profileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String updatedName = result.getData().getStringExtra(IntentKeys.EXTRA_USER_NAME);
                    if (updatedName != null) {
                        userName = updatedName;
                        showGreeting();
                    }
                }
            });

    // Al volver del catálogo, si se agregó un hábito recargamos la lista del día
    private final ActivityResultLauncher<Intent> habitsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && tasksListFragment != null) {
                    tasksListFragment.reloadTasks();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences(IntentKeys.PREF_NAME, MODE_PRIVATE);
        boolean isDarkModeEnabled = prefs.getBoolean(IntentKeys.PREF_DARK_MODE, false);
        AppCompatDelegate.setDefaultNightMode(isDarkModeEnabled
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agenda);

        userRepository = new UserRepository();

        // Datos recibidos desde el login / registro
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            userName = extras.getString(IntentKeys.EXTRA_USER_NAME);
            userEmail = extras.getString(IntentKeys.EXTRA_USER_EMAIL);
        }
        if (userName == null) {
            userName = prefs.getString(IntentKeys.PREF_USER_NAME, getString(R.string.default_user_name));
        }

        tvToolbarTitle = findViewById(R.id.toolbar_title);
        ImageView btnSearch = findViewById(R.id.btn_search);
        ImageView btnHelp = findViewById(R.id.btn_help);
        ImageView btnExplore = findViewById(R.id.btn_explore);
        ImageButton btnProfile = findViewById(R.id.btn_profile);
        ImageButton btnLogout = findViewById(R.id.btn_logout);

        showGreeting();

        if (savedInstanceState == null) {
            tasksListFragment = new TasksListFragment();
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, tasksListFragment, TAG_TASKS_FRAGMENT)
                    .commit();
        } else {
            tasksListFragment = (TasksListFragment) getSupportFragmentManager()
                    .findFragmentByTag(TAG_TASKS_FRAGMENT);
        }

        btnHelp.setOnClickListener(v -> startActivity(new Intent(this, HelpActivity.class)));
        btnProfile.setOnClickListener(v -> openProfile());
        btnExplore.setOnClickListener(v -> openHabits());
        btnSearch.setOnClickListener(v -> showSearchDialog());
        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void showGreeting() {
        tvToolbarTitle.setText(getString(R.string.agenda_greeting, userName));
    }

    private void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra(IntentKeys.EXTRA_USER_NAME, userName);
        intent.putExtra(IntentKeys.EXTRA_USER_EMAIL, userEmail);
        profileLauncher.launch(intent);
    }

    private void openHabits() {
        Intent intent = new Intent(this, HabitsActivity.class);
        if (tasksListFragment != null) {
            intent.putExtra(IntentKeys.EXTRA_SELECTED_DATE, tasksListFragment.getSelectedDate());
        }
        habitsLauncher.launch(intent);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setPositiveButton(R.string.yes_button_text, (dialog, which) -> {
                    userRepository.logout();
                    Toast.makeText(this, R.string.logout_success, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.no_button_text, null)
                .show();
    }

    private void showSearchDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_search, null);
        EditText editTextSearch = dialogView.findViewById(R.id.editTextSearch);

        new AlertDialog.Builder(this)
                .setTitle(R.string.search_dialog_title)
                .setView(dialogView)
                .setPositiveButton(R.string.search_button_text, (dialog, id) -> {
                    String searchText = editTextSearch.getText().toString().trim();
                    if (!searchText.isEmpty()) {
                        tasksListFragment.filterTasksByText(searchText);
                        Toast.makeText(this, getString(R.string.searching_for, searchText), Toast.LENGTH_SHORT).show();
                    } else {
                        tasksListFragment.clearSearchFilter();
                        Toast.makeText(this, R.string.search_cleared, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel_button_text, (dialog, id) -> {
                    tasksListFragment.clearSearchFilter();
                    Toast.makeText(this, R.string.search_cancelled, Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
