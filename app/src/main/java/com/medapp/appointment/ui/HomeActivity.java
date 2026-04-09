package com.medapp.appointment.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medapp.appointment.R;
import com.medapp.appointment.model.Department;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        RecyclerView rvDepartments = findViewById(R.id.rv_departments);
        rvDepartments.setLayoutManager(new GridLayoutManager(this, 2));

        List<Department> departments = buildDepartmentList();
        DepartmentAdapter adapter = new DepartmentAdapter(departments, dept -> {
            Intent intent = new Intent(HomeActivity.this, DoctorListActivity.class);
            intent.putExtra(DoctorListActivity.EXTRA_DEPARTMENT, dept.getName());
            startActivity(intent);
        });
        rvDepartments.setAdapter(adapter);
    }

    private List<Department> buildDepartmentList() {
        List<Department> list = new ArrayList<>();
        list.add(new Department(1, "Orthopedics",   "Bones, joints & muscles",   "🦴"));
        list.add(new Department(2, "Dental",         "Teeth & oral health",        "🦷"));
        list.add(new Department(3, "Gynaecology",    "Women's health & obstetrics","🌸"));
        list.add(new Department(4, "Cardiology",     "Heart & vascular care",      "❤️"));
        list.add(new Department(5, "Dermatology",    "Skin, hair & nails",         "🧴"));
        list.add(new Department(6, "Neurology",      "Brain & nervous system",     "🧠"));
        list.add(new Department(7, "Paediatrics",    "Child healthcare",           "👶"));
        list.add(new Department(8, "ENT",            "Ear, nose & throat",         "👂"));
        list.add(new Department(9, "General Medicine", "Primary healthcare",         "💊"));
        list.add(new Department(10, "General Surgery", "Surgical procedures",         "🔪"));
        return list;
    }
}
