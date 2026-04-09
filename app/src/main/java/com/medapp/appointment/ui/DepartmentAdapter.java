package com.medapp.appointment.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medapp.appointment.R;
import com.medapp.appointment.model.Department;

import java.util.List;

public class DepartmentAdapter extends RecyclerView.Adapter<DepartmentAdapter.DeptViewHolder> {

    public interface OnDepartmentClickListener {
        void onDepartmentClick(Department department);
    }

    private final List<Department> departments;
    private final OnDepartmentClickListener listener;

    public DepartmentAdapter(List<Department> departments, OnDepartmentClickListener listener) {
        this.departments = departments;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DeptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_department, parent, false);
        return new DeptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeptViewHolder holder, int position) {
        Department dept = departments.get(position);
        holder.tvEmoji.setText(dept.getEmoji());
        holder.tvName.setText(dept.getName());
        holder.tvDesc.setText(dept.getDescription());
        holder.itemView.setOnClickListener(v -> listener.onDepartmentClick(dept));
    }

    @Override
    public int getItemCount() {
        return departments.size();
    }

    static class DeptViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvName, tvDesc;

        DeptViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tv_dept_emoji);
            tvName  = itemView.findViewById(R.id.tv_dept_name);
            tvDesc  = itemView.findViewById(R.id.tv_dept_desc);
        }
    }
}
