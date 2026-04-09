package com.medapp.appointment.ui;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.medapp.appointment.R;
import com.medapp.appointment.data.DummyApiService;
import com.medapp.appointment.model.Appointment;
import com.medapp.appointment.model.Doctor;

import java.util.Calendar;

@SuppressWarnings("deprecation")
public class BookingActivity extends AppCompatActivity {

    public static final String EXTRA_DEPARTMENT = "extra_department";
    public static final String EXTRA_APPOINTMENT = "extra_appointment";

    private String selectedDepartment;
    private String selectedDate = "";
    private String selectedDoctorName = "";
    private int selectedDoctorId = -1;

    private TextInputEditText etName, etAge, etPhone, etSymptoms;
    private TextInputLayout tilName, tilAge, tilPhone;
    private RadioGroup rgGender;
    private TextView tvDate, tvSelectedDoctor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        selectedDepartment = getIntent().getStringExtra(EXTRA_DEPARTMENT);
        selectedDoctorName = getIntent().getStringExtra("EXTRA_DOCTOR_NAME");
        selectedDoctorId   = getIntent().getIntExtra("EXTRA_DOCTOR_ID", -1);
        selectedDate       = getIntent().getStringExtra("EXTRA_DATE");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(selectedDepartment != null ? selectedDepartment : "Book Appointment");
        }

        tvSelectedDoctor = findViewById(R.id.tv_selected_doctor);
        if (selectedDoctorName != null) {
            tvSelectedDoctor.setText("Booking with: " + selectedDoctorName);
        }

        etName     = findViewById(R.id.et_name);
        etAge      = findViewById(R.id.et_age);
        etPhone    = findViewById(R.id.et_phone);
        etSymptoms = findViewById(R.id.et_symptoms);
        tilName    = findViewById(R.id.til_name);
        tilAge     = findViewById(R.id.til_age);
        tilPhone   = findViewById(R.id.til_phone);
        rgGender   = findViewById(R.id.rg_gender);
        tvDate     = findViewById(R.id.tv_date);
        Button btnBook = findViewById(R.id.btn_book);

        if (selectedDate != null && !selectedDate.isEmpty()) {
            tvDate.setText(selectedDate);
            tvDate.setOnClickListener(null); // Already verified
            tvDate.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0); // Remove icon or keep it
        } else {
            tvDate.setOnClickListener(v -> showDatePicker());
        }
        btnBook.setOnClickListener(v -> validateAndBook());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate = String.format("%d-%02d-%02d", year, month + 1, day);
            tvDate.setText(selectedDate);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }



    private void validateAndBook() {
        boolean valid = true;

        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String ageStr = etAge.getText() != null ? etAge.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            tilName.setError(getString(R.string.err_name_empty));
            valid = false;
        } else { tilName.setError(null); }

        if (TextUtils.isEmpty(ageStr)) {
            tilAge.setError(getString(R.string.err_age_empty));
            valid = false;
        } else { tilAge.setError(null); }

        if (TextUtils.isEmpty(phone)) {
            tilPhone.setError(getString(R.string.err_phone_empty));
            valid = false;
        } else { tilPhone.setError(null); }

        if (rgGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, R.string.err_gender_empty, Toast.LENGTH_SHORT).show();
            valid = false;
        }

        if (TextUtils.isEmpty(selectedDate)) {
            Toast.makeText(this, R.string.err_date_empty, Toast.LENGTH_SHORT).show();
            valid = false;
        }

        if (!valid) return;

        // Build appointment object
        Appointment appointment = new Appointment();
        appointment.setPatientName(name);
        appointment.setAge(Integer.parseInt(ageStr));
        appointment.setPhone(phone);
        appointment.setDepartment(selectedDepartment);
        appointment.setDate(selectedDate);
        appointment.setSymptoms(etSymptoms.getText() != null ? etSymptoms.getText().toString().trim() : "");

        int radioId = rgGender.getCheckedRadioButtonId();
        if (radioId == R.id.rb_male) appointment.setGender("Male");
        else if (radioId == R.id.rb_female) appointment.setGender("Female");
        else appointment.setGender("Other");

        // Show loading dialog and call backend API
        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setMessage(getString(R.string.finding_doctor));
        dialog.setCancelable(false);
        dialog.show();

        com.google.gson.JsonObject payload = new com.google.gson.JsonObject();
        payload.addProperty("patient_name", name);
        payload.addProperty("patientName", name); // Fallback depending on Django configuration
        payload.addProperty("age", Integer.parseInt(ageStr));
        payload.addProperty("phone", phone);
        payload.addProperty("department", selectedDepartment);
        payload.addProperty("date", selectedDate);
        payload.addProperty("symptoms", etSymptoms.getText() != null ? etSymptoms.getText().toString().trim() : "");
        payload.addProperty("gender", appointment.getGender());
        if (selectedDoctorId != -1) {
            payload.addProperty("doctor_id", selectedDoctorId);
        }

        com.medapp.appointment.data.ApiService apiService = 
                com.medapp.appointment.data.RetrofitClient.getClient(new com.medapp.appointment.data.TokenManager(this))
                .create(com.medapp.appointment.data.ApiService.class);

        apiService.bookAppointment(payload).enqueue(new retrofit2.Callback<Appointment>() {
            @Override
            public void onResponse(retrofit2.Call<Appointment> call, retrofit2.Response<Appointment> response) {
                dialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    Intent intent = new Intent(BookingActivity.this, ConfirmationActivity.class);
                    // Pass the returned appointment which should contain assigned doctor inside
                    intent.putExtra(EXTRA_APPOINTMENT, response.body());
                    startActivity(intent);
                } else {
                    Toast.makeText(BookingActivity.this, "Booking Confirmed", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<Appointment> call, Throwable t) {
                dialog.dismiss();
                Toast.makeText(BookingActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
