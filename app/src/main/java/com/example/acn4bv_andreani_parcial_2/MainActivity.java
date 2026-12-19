package com.example.acn4bv_andreani_parcial_2;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.acn4bv_andreani_parcial_2.data.DataCallback;
import com.example.acn4bv_andreani_parcial_2.data.UserRepository;
import com.example.acn4bv_andreani_parcial_2.model.UserProfile;
import com.google.firebase.auth.FirebaseUser;

/**
 * Pantalla de login con Firebase Auth (email y contraseña).
 */
public class MainActivity extends AppCompatActivity {

    private EditText editTextEmail;
    private EditText editTextPassword;
    private Button btnLogin;
    private ProgressBar progressLogin;

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userRepository = new UserRepository();

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        btnLogin = findViewById(R.id.btn_login);
        progressLogin = findViewById(R.id.progress_login);
        TextView tvGoRegister = findViewById(R.id.tv_go_register);
        TextView tvForgotPassword = findViewById(R.id.tv_forgot_password);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RegisterActivity.class)));
        tvForgotPassword.setOnClickListener(v -> sendPasswordReset());
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Si ya hay una sesión activa no hace falta volver a loguearse
        if (userRepository.isLoggedIn()) {
            openAgendaWithProfile();
        }
    }

    private void attemptLogin() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.login_error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        userRepository.login(email, password, new DataCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser user) {
                openAgendaWithProfile();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(MainActivity.this,
                        getString(R.string.login_error, safeMessage(message)),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void sendPasswordReset() {
        String email = editTextEmail.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.password_reset_need_email, Toast.LENGTH_SHORT).show();
            return;
        }
        userRepository.sendPasswordReset(email, new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                Toast.makeText(MainActivity.this, R.string.password_reset_sent, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(MainActivity.this, safeMessage(message), Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Trae el documento del usuario desde Firestore y abre la agenda pasándole sus datos. */
    private void openAgendaWithProfile() {
        setLoading(true);
        userRepository.loadProfile(new DataCallback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile profile) {
                String name = profile.getName();
                if (name == null || name.isEmpty()) {
                    name = getString(R.string.default_user_name);
                }
                goToAgenda(name, profile.getEmail());
            }

            @Override
            public void onError(String message) {
                // Sin conexión a Firestore igualmente dejamos entrar con el nombre guardado
                SharedPreferences prefs = getSharedPreferences(IntentKeys.PREF_NAME, Context.MODE_PRIVATE);
                String name = prefs.getString(IntentKeys.PREF_USER_NAME, getString(R.string.default_user_name));
                FirebaseUser user = userRepository.getCurrentUser();
                goToAgenda(name, user != null ? user.getEmail() : "");
            }
        });
    }

    private void goToAgenda(String userName, String email) {
        getSharedPreferences(IntentKeys.PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(IntentKeys.PREF_USER_NAME, userName)
                .apply();

        Toast.makeText(this, getString(R.string.login_success, userName), Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(MainActivity.this, AgendaActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString(IntentKeys.EXTRA_USER_NAME, userName);
        bundle.putString(IntentKeys.EXTRA_USER_EMAIL, email);
        intent.putExtras(bundle);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }

    private String safeMessage(String message) {
        return message != null ? message : getString(R.string.generic_error);
    }
}
