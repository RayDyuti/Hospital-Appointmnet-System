package com.medapp.appointment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.medapp.appointment.R;
import com.medapp.appointment.model.Appointment;
import com.medapp.appointment.model.Doctor;

public class ConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmation);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setTitle("Confirmed!");
        }

        Appointment appointment = (Appointment) getIntent().getSerializableExtra(BookingActivity.EXTRA_APPOINTMENT);
        if (appointment == null) { finish(); return; }

        Doctor doctor = appointment.getAssignedDoctor();

        // Doctor info
        ((TextView) findViewById(R.id.tv_doctor_name)).setText("Dr. " + removePrefix(doctor.getName()));
        ((TextView) findViewById(R.id.tv_doctor_spec)).setText(doctor.getSpecialization());
        ((TextView) findViewById(R.id.tv_doctor_qual)).setText(doctor.getQualification());
        ((TextView) findViewById(R.id.tv_doctor_exp)).setText(doctor.getExperienceYears() + " " + getString(R.string.years_exp));
        ((TextView) findViewById(R.id.tv_doctor_rating)).setText("⭐ " + doctor.getRating());
        ((TextView) findViewById(R.id.tv_doctor_avail)).setText("Available: " + doctor.getAvailability());

        // Appointment details
        ((TextView) findViewById(R.id.tv_patient_val)).setText(appointment.getPatientName());
        ((TextView) findViewById(R.id.tv_dept_val)).setText(appointment.getDepartment());
        ((TextView) findViewById(R.id.tv_date_val)).setText(appointment.getDate());
        ((TextView) findViewById(R.id.tv_time_val)).setText(appointment.getTime());

        Button btnHome = findViewById(R.id.btn_home);
        Button btnAnother = findViewById(R.id.btn_another);

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(ConfirmationActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        btnAnother.setOnClickListener(v -> {
            Intent intent = new Intent(ConfirmationActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    /** Remove "Dr. " prefix if accidentally duplicated */
    private String removePrefix(String name) {
        if (name.startsWith("Dr. ")) return name.substring(4);
        return name;
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
