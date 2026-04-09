package com.medapp.appointment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.medapp.appointment.R;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 2500L;
    private static final String TAG = "SplashActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate called");
        try {
            setContentView(R.layout.activity_splash);
            Log.d(TAG, "Splash layout set successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to set splash layout", e);
            // Abort if layout cannot be set
            finish();
            return;
        }
        Log.d(TAG, "Splash onCreate - starting delay");

        // Use Handler with fallback to view.postDelayed
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Log.d(TAG, "Delay finished - attempting to launch LoginActivity");
            try {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                Log.d(TAG, "LoginActivity launched successfully");
            } catch (Exception e) {
                Log.e(TAG, "Failed to launch LoginActivity", e);
            }
            finish();
        }, SPLASH_DELAY);
    }
}
