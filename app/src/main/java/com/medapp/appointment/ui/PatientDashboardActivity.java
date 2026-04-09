package com.medapp.appointment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.medapp.appointment.R;
import com.medapp.appointment.data.ApiService;
import com.medapp.appointment.data.RetrofitClient;
import com.medapp.appointment.data.TokenManager;
import com.medapp.appointment.model.Appointment;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientDashboardActivity extends AppCompatActivity {

    private RecyclerView rvAppointments;
    private ExtendedFloatingActionButton fabBook;
    private ApiService apiService;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_dashboard);

        tokenManager = new TokenManager(this);
        apiService = RetrofitClient.getClient(tokenManager).create(ApiService.class);

        rvAppointments = findViewById(R.id.rvAppointments);
        rvAppointments.setLayoutManager(new LinearLayoutManager(this));
        
        fabBook = findViewById(R.id.fabBook);
        fabBook.setOnClickListener(v -> {
            // Need to create Booking Selection Activity
            startActivity(new Intent(PatientDashboardActivity.this, HomeActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments();
    }

    private void loadAppointments() {
        apiService.getAppointments().enqueue(new Callback<List<Appointment>>() {
            @Override
            public void onResponse(Call<List<Appointment>> call, Response<List<Appointment>> response) {
                if(response.isSuccessful() && response.body() != null) {
                    // Populate adapter
                    List<Appointment> apps = response.body();
                    // We will bind an adapter here later
                } else {
                    Toast.makeText(PatientDashboardActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Appointment>> call, Throwable t) {
                Toast.makeText(PatientDashboardActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
