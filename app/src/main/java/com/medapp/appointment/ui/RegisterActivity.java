package com.medapp.appointment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;
import com.medapp.appointment.R;
import com.medapp.appointment.data.ApiService;
import com.medapp.appointment.data.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etEmail, etPassword, etVisitFee;
    private Spinner spnDepartment;
    private RadioGroup rgRole;
    private LinearLayout llDoctorFields;
    private MaterialButton btnRegisterSubmit;
    private ApiService apiService;

    private static final String[] DEPARTMENTS = {
        "Orthopedics", "Dental", "Gynaecology", "Cardiology",
        "Dermatology", "Neurology", "Paediatrics", "ENT",
        "General Medicine", "General Surgery"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        com.medapp.appointment.data.TokenManager tokenManager = new com.medapp.appointment.data.TokenManager(this);
        apiService = RetrofitClient.getClient(tokenManager).create(ApiService.class);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        spnDepartment = findViewById(R.id.spnDepartment);
        etVisitFee = findViewById(R.id.etVisitFee);
        rgRole = findViewById(R.id.rgRole);
        llDoctorFields = findViewById(R.id.llDoctorFields);
        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, DEPARTMENTS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnDepartment.setAdapter(adapter);

        rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbDoctor) {
                llDoctorFields.setVisibility(View.VISIBLE);
            } else {
                llDoctorFields.setVisibility(View.GONE);
            }
        });

        btnRegisterSubmit.setOnClickListener(v -> submitRegistration());
    }

    private void submitRegistration() {
        String role = (rgRole.getCheckedRadioButtonId() == R.id.rbDoctor) ? "doctor" : "patient";
        
        JsonObject payload = new JsonObject();
        payload.addProperty("username", etUsername.getText().toString());
        payload.addProperty("email", etEmail.getText().toString());
        payload.addProperty("password", etPassword.getText().toString());
        payload.addProperty("role", role);

        if(role.equals("doctor")) {
            try {
                // Map name to ID (1-indexed for simplicity matching repo/backend)
                int deptId = spnDepartment.getSelectedItemPosition() + 1;
                payload.addProperty("department_id", deptId);
                payload.addProperty("visit_fee", Double.parseDouble(etVisitFee.getText().toString()));
            } catch (Exception e) {
                Toast.makeText(this, "Check Visit Fee", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        apiService.register(payload).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if(response.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this, "Registration Successful! Please login.", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(RegisterActivity.this, LoginActivity.class);
                    i.putExtra("REGISTERED_USERNAME", etUsername.getText().toString().trim());
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
