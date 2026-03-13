package com.example.sentinel_eye_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    TextInputEditText etEmail, etPassword;
    MaterialButton btnLogin;
    TextView tvForgot, tvSignup;

    AppDatabase db;
    ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgot = findViewById(R.id.tvForgot);
        tvSignup = findViewById(R.id.tvSignup);

        db = AppDatabase.getDatabase(this);

        // Insert demo user (first time)
        executor.execute(() -> {
            UserEntity user = db.userDao().getUserByEmail("admin@gmail.com");
            if (user == null) {
                db.userDao().insertUser(new UserEntity("admin@gmail.com", "1234"));
            }
        });

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            executor.execute(() -> {
                boolean isValid = db.userDao().checkLogin(email, pass);

                runOnUiThread(() -> {
                    if (isValid) {
                        Toast.makeText(this, "Login Successful ✅", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish();

                    } else {
                        Toast.makeText(this, "Invalid Email or Password ❌", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        tvForgot.setOnClickListener(v ->
                Toast.makeText(this, "Forgot Password clicked", Toast.LENGTH_SHORT).show()
        );

        tvSignup.setOnClickListener(v ->
                Toast.makeText(this, "Sign Up clicked", Toast.LENGTH_SHORT).show()
        );
    }
}
