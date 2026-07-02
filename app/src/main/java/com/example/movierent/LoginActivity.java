package com.example.movierent;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnRegister;
    private TextView tvError;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmailLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvError = findViewById(R.id.tvLoginError);
        progressBar = findViewById(R.id.progressBarLogin);

        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v -> register());
        findViewById(R.id.tvSkipLogin).setOnClickListener(v -> skipLogin());
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Completa todos los campos");
            return;
        }

        setLoading(true);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        clearSkipFlag();
                        goToMain();
                    } else {
                        String msg = task.getException() != null
                                ? task.getException().getMessage() : "Error al iniciar sesión";
                        showError(msg);
                    }
                });
    }

    private void register() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Completa todos los campos");
            return;
        }
        if (password.length() < 6) {
            showError("La contraseña debe tener al menos 6 caracteres");
            return;
        }

        setLoading(true);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        clearSkipFlag();
                        goToMain();
                    } else {
                        String msg = task.getException() != null
                                ? task.getException().getMessage() : "Error al crear cuenta";
                        showError(msg);
                    }
                });
    }

    private void skipLogin() {
        getPrefs().edit().putBoolean("skip_login", true).apply();
        goToMain();
    }

    private void clearSkipFlag() {
        getPrefs().edit().putBoolean("skip_login", false).apply();
    }

    public static boolean shouldSkip(Context context) {
        return context.getSharedPreferences("movierent", MODE_PRIVATE)
                .getBoolean("skip_login", false);
    }

    private SharedPreferences getPrefs() {
        return getSharedPreferences("movierent", MODE_PRIVATE);
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void showError(String msg) {
        tvError.setText(msg);
        tvError.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        btnRegister.setEnabled(!loading);
    }
}
