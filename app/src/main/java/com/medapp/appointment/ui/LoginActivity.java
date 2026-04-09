package com.medapp.appointment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;
import com.medapp.appointment.R;
import com.medapp.appointment.data.ApiService;
import com.medapp.appointment.data.RetrofitClient;
import com.medapp.appointment.data.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";

    private TextInputEditText etUsername, etPassword;
    private MaterialButton btnLogin;
    private MaterialButton btnRegister;
    private TokenManager tokenManager;
    private ApiService apiService;

    private boolean isLoggingIn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "LoginActivity onCreate start");
        try {
            setContentView(R.layout.activity_login);
            Log.d(TAG, "LoginActivity layout set");
        } catch (Exception e) {
            Log.e(TAG, "Failed to set login layout", e);
            finish();
            return;
        }
        try {
            tokenManager = new TokenManager(this);
            apiService = RetrofitClient.getClient(tokenManager).create(ApiService.class);
            Log.d(TAG, "TokenManager and ApiService initialized");
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize TokenManager or ApiService", e);
            // Optionally show error UI
        }

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        checkAutoFill(getIntent());

        btnLogin.setOnClickListener(v -> {
            Log.d(TAG, "Login button clicked");
            if (!isLoggingIn) {
                attemptLogin();
            }
        });

        btnRegister.setOnClickListener(v -> {
            Log.d(TAG, "Register button clicked");
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkAutoFill(intent);
    }

    private void checkAutoFill(Intent intent) {
        if (intent != null && intent.hasExtra("REGISTERED_USERNAME")) {
            String uname = intent.getStringExtra("REGISTERED_USERNAME");
            if (uname != null && !uname.isEmpty()) {
                etUsername.setText(uname);
                etPassword.requestFocus(); // Naturally move cursor to password directly
            }
        }
    }

    private void attemptLogin() {
        String user = etUsername.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Empty fields", Toast.LENGTH_SHORT).show();
            return;
        }

        isLoggingIn = true;
        btnLogin.setText("Logging in...");
        btnLogin.setEnabled(false);

        JsonObject creds = new JsonObject();
        creds.addProperty("username", user);
        creds.addProperty("password", pass);

        apiService.login(creds).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                isLoggingIn = false;
                btnLogin.setText("Log In");
                btnLogin.setEnabled(true);
                
                if(response.isSuccessful() && response.body() != null) {
                    String access = response.body().get("access").getAsString();
                    String refresh = response.body().get("refresh").getAsString();
                    tokenManager.saveTokens(access, refresh);
                    
                    Toast.makeText(LoginActivity.this, "Login Success!", Toast.LENGTH_SHORT).show();
                    
                    String role = "";
                    if (response.body().has("role")) {
                        role = response.body().get("role").getAsString();
                    } else {
                        try {
                            String[] split = access.split("\\.");
                            if (split.length > 1) {
                                String payload = new String(android.util.Base64.decode(split[1], android.util.Base64.URL_SAFE));
                                if (payload.contains("\"role\":\"DOCTOR\"") || payload.contains("\"role\": \"DOCTOR\"")) {
                                    role = "DOCTOR";
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    
                    if ("DOCTOR".equalsIgnoreCase(role)) {
                        startActivity(new Intent(LoginActivity.this, DoctorDashboardActivity.class));
                    } else {
                        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    }
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                isLoggingIn = false;
                btnLogin.setText("Log In");
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
