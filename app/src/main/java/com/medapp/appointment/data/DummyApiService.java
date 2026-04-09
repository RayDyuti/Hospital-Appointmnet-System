package com.medapp.appointment.data;

import android.os.Handler;
import android.os.Looper;

import com.medapp.appointment.model.Doctor;

import java.util.List;
import java.util.Random;

/**
 * DummyApiService simulates a REST backend with a 2-second delay,
 * then returns a randomly assigned available doctor for the given department.
 */
public class DummyApiService {

    public interface Callback {
        void onSuccess(Doctor doctor);
        void onFailure(String errorMessage);
    }

    public static void bookAppointment(String department, final Callback callback) {
        final Handler handler = new Handler(Looper.getMainLooper());

        // Simulate 2-second network delay
        handler.postDelayed(() -> {
            try {
                List<Doctor> doctors = DoctorRepository.getDoctorsForDepartment(department);
                if (doctors.isEmpty()) {
                    callback.onFailure("No doctors available for " + department + " at the moment.");
                    return;
                }
                // Randomly assign one of the available doctors
                Random random = new Random();
                Doctor assignedDoctor = doctors.get(random.nextInt(doctors.size()));
                callback.onSuccess(assignedDoctor);
            } catch (Exception e) {
                callback.onFailure("Something went wrong. Please try again.");
            }
        }, 2000);
    }
}
