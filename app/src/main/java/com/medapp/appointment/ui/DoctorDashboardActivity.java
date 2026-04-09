package com.medapp.appointment.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.gson.JsonObject;
import com.medapp.appointment.R;
import com.medapp.appointment.data.ApiService;
import com.medapp.appointment.data.RetrofitClient;
import com.medapp.appointment.data.TokenManager;
import com.medapp.appointment.model.Appointment;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DoctorDashboardActivity extends AppCompatActivity {

    private RecyclerView rvDoctorQueue;
    private MaterialButton btnRequestHoliday, btnRefresh;
    private ApiService apiService;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        tokenManager = new TokenManager(this);
        apiService = RetrofitClient.getClient(tokenManager).create(ApiService.class);

        rvDoctorQueue = findViewById(R.id.rvDoctorQueue);
        rvDoctorQueue.setLayoutManager(new LinearLayoutManager(this));

        btnRequestHoliday = findViewById(R.id.btnRequestHoliday);
        btnRefresh = findViewById(R.id.btnRefresh);

        btnRefresh.setOnClickListener(v -> loadQueue());
        btnRequestHoliday.setOnClickListener(v -> requestHoliday("2026-12-25")); // Mock date for testing
        
        loadQueue();
    }

    private void loadQueue() {
        apiService.getAppointments().enqueue(new Callback<List<Appointment>>() {
            @Override
            public void onResponse(Call<List<Appointment>> call, Response<List<Appointment>> response) {
                if(response.isSuccessful() && response.body() != null) {
                    Toast.makeText(DoctorDashboardActivity.this, "Loaded " + response.body().size() + " patients", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(DoctorDashboardActivity.this, "Error loading queue", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Appointment>> call, Throwable t) {
                Toast.makeText(DoctorDashboardActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void requestHoliday(String date) {
        JsonObject payload = new JsonObject();
        payload.addProperty("date", date);

        apiService.requestHoliday(payload).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if(response.isSuccessful()) {
                    Toast.makeText(DoctorDashboardActivity.this, "Holiday Approved!", Toast.LENGTH_SHORT).show();
                } else if(response.code() == 406) {
                    Toast.makeText(DoctorDashboardActivity.this, "Denied: Min 2 doctors must be present.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(DoctorDashboardActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
