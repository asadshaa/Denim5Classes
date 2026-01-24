package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText emailInput = findViewById(R.id.email_input);
        EditText passwordInput = findViewById(R.id.password_input);
        Button loginButton = findViewById(R.id.button_login);
        Button skipButton = findViewById(R.id.button_skip);

        // Disable login fields and button (no backend yet)
        emailInput.setEnabled(false);
        passwordInput.setEnabled(false);
        loginButton.setEnabled(false);
        loginButton.setAlpha(0.5f);

        // Skip button navigates to main activity
        skipButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
