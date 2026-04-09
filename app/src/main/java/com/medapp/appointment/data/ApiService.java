package com.medapp.appointment.data;

import com.google.gson.JsonObject;
import com.medapp.appointment.model.Appointment;
import com.medapp.appointment.model.Department;
import com.medapp.appointment.model.Doctor;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    // Auth
    @POST("api/auth/login/")
    Call<JsonObject> login(@Body JsonObject credentials);

    @POST("api/auth/register/")
    Call<JsonObject> register(@Body JsonObject userData);

    // Departments & Doctors
    @GET("api/departments/")
    Call<List<Department>> getDepartments();

    @GET("api/doctors/")
    Call<List<Doctor>> getDoctors(@Query("department") int departmentId);

    @GET("api/doctors/{id}/check_availability/")
    Call<JsonObject> checkAvailability(@retrofit2.http.Path("id") int doctorId, @Query("date") String date);

    // Appointments
    @GET("api/appointments/")
    Call<List<Appointment>> getAppointments();

    @POST("api/appointments/")
    Call<Appointment> bookAppointment(@Body JsonObject appointmentData);

    // Doctor specific
    @GET("api/holidays/")
    Call<List<JsonObject>> getHolidays();

    @POST("api/holidays/")
    Call<JsonObject> requestHoliday(@Body JsonObject holidayData);
}
