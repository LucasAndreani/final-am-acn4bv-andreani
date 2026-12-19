package com.example.acn4bv_andreani_parcial_2;

import android.content.Context;
import android.content.Intent;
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
import com.google.firebase.auth.FirebaseUser;

/**
 * Registro de usuario: crea la cuenta en Firebase Auth y el documento users/{uid} en Firestore.
 */
public class RegisterActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private EditText editTextName;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private EditText editTextPasswordConfirm;
    private Button btnRegister;
    private ProgressBar progressRegister;

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userRepository = new UserRepository();

        editTextName = findViewById(R.id.editTextRegisterName);
        editTextEmail = findViewById(R.id.editTextRegisterEmail);
        editTextPassword = findViewById(R.id.editTextRegisterPassword);
        editTextPasswordConfirm = findViewById(R.id.editTextRegisterPasswordConfirm);
        btnRegister = findViewById(R.id.btn_register);
        progressRegister = findViewById(R.id.progress_register);
        TextView tvGoLogin = findViewById(R.id.tv_go_login);

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString();
        String passwordConfirm = editTextPasswordConfirm.getText().toString();

        if (name.isEmpty()) {
            showFieldError(editTextName, R.string.register_error_name);
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showFieldError(editTextEmail, R.string.register_error_email);
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            showFieldError(editTextPassword, R.string.register_error_password_length);
            return;
        }
        if (!password.equals(passwordConfirm)) {
            showFieldError(editTextPasswordConfirm, R.string.register_error_password_match);
            return;
        }

        setLoading(true);
        userRepository.register(name, email, password, new DataCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser user) {
                Toast.makeText(RegisterActivity.this, R.string.register_success, Toast.LENGTH_LONG).show();

                getSharedPreferences(IntentKeys.PREF_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putString(IntentKeys.PREF_USER_NAME, name)
                        .apply();

                Intent intent = new Intent(RegisterActivity.this, AgendaActivity.class);
                intent.putExtra(IntentKeys.EXTRA_USER_NAME, name);
                intent.putExtra(IntentKeys.EXTRA_USER_EMAIL, email);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                String detail = message != null ? message : getString(R.string.generic_error);
                Toast.makeText(RegisterActivity.this,
                        getString(R.string.register_error, detail), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showFieldError(EditText field, int messageRes) {
        field.setError(getString(messageRes));
        field.requestFocus();
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
    }

    private void setLoading(boolean loading) {
        progressRegister.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }
}
