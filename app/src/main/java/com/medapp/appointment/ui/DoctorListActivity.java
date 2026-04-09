package com.medapp.appointment.ui;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonObject;
import com.medapp.appointment.R;
import com.medapp.appointment.data.ApiService;
import com.medapp.appointment.data.DoctorRepository;
import com.medapp.appointment.data.RetrofitClient;
import com.medapp.appointment.data.TokenManager;
import com.medapp.appointment.model.Doctor;

import java.util.Calendar;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DoctorListActivity extends AppCompatActivity {

    public static final String EXTRA_DEPARTMENT = "extra_department";

    private String departmentName;
    private RecyclerView rvDoctors;
    private TextView tvEmpty;
    private ApiService apiService;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_list);

        tokenManager = new TokenManager(this);
        apiService = RetrofitClient.getClient(tokenManager).create(ApiService.class);

        departmentName = getIntent().getStringExtra(EXTRA_DEPARTMENT);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(departmentName + " Doctors");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvDoctors = findViewById(R.id.rv_doctors);
        tvEmpty = findViewById(R.id.tv_empty_doctors);

        rvDoctors.setLayoutManager(new LinearLayoutManager(this));

        loadDoctors();
    }

    private void loadDoctors() {
        List<Doctor> doctors = DoctorRepository.getDoctorsForDepartment(departmentName);

        if (doctors == null || doctors.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvDoctors.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvDoctors.setVisibility(View.VISIBLE);
            DoctorAdapter adapter = new DoctorAdapter(doctors, doctor -> {
                // Pick Date First
                Calendar cal = Calendar.getInstance();
                new DatePickerDialog(this, (view, year, month, day) -> {
                    String pickedDate = String.format("%d-%02d-%02d", year, month + 1, day);
                    verifyAvailability(doctor, pickedDate);
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            });
            rvDoctors.setAdapter(adapter);
        }
    }

    private void verifyAvailability(Doctor doctor, String date) {
        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setMessage("Checking availability...");
        dialog.setCancelable(false);
        dialog.show();

        apiService.checkAvailability(doctor.getId(), date).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                dialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    boolean available = response.body().get("available").getAsBoolean();
                    if (available) {
                        Intent intent = new Intent(DoctorListActivity.this, BookingActivity.class);
                        intent.putExtra(BookingActivity.EXTRA_DEPARTMENT, departmentName);
                        intent.putExtra("EXTRA_DOCTOR_NAME", doctor.getName());
                        intent.putExtra("EXTRA_DOCTOR_ID", doctor.getId());
                        intent.putExtra("EXTRA_DATE", date);
                        startActivity(intent);
                    } else {
                        String reason = response.body().get("reason").getAsString();
                        String msg = "Doctor is not available on this date.";
                        if ("holiday".equals(reason)) msg = "Doctor is on holiday on this date.";
                        else if ("full".equals(reason)) msg = "Doctor has reached 10-patient limit for this date.";
                        Toast.makeText(DoctorListActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(DoctorListActivity.this, "Error checking availability", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                dialog.dismiss();
                Toast.makeText(DoctorListActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
