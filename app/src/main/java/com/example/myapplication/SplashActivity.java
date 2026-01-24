package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3000; // 3 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.splash_logo);
        TextView appName = findViewById(R.id.splash_app_name);
        TextView tagline = findViewById(R.id.splash_tagline);

        // Load animations
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation logoAnim = AnimationUtils.loadAnimation(this, R.anim.logo_animation);

        // Start animations
        logo.startAnimation(logoAnim);
        appName.startAnimation(fadeIn);
        tagline.startAnimation(fadeIn);

        // Navigate after splash duration
        new Handler().postDelayed(() -> {
            Intent intent;
            
            // Check if this is the first run
            if (OnboardingActivity.isFirstRun(this)) {
                // First run: show onboarding
                intent = new Intent(SplashActivity.this, OnboardingActivity.class);
            } else {
                // Returning user: skip to login
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, SPLASH_DURATION);
    }
}

