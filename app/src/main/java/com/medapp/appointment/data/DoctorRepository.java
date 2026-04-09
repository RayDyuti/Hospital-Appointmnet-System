package com.medapp.appointment.data;

import com.medapp.appointment.model.Doctor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DoctorRepository {

    private static final Map<String, List<Doctor>> DOCTORS = new HashMap<>();

    static {
        // Orthopedics
        List<Doctor> ortho = new ArrayList<>();
        ortho.add(new Doctor(1, "Dr. Rajesh Sharma", "Orthopedics", 14, 4.8f, "MS Ortho, AIIMS Delhi", "Mon-Sat"));
        ortho.add(new Doctor(2, "Dr. Priya Menon", "Orthopedics", 10, 4.6f, "MS Ortho, CMC Vellore", "Mon-Fri"));
        ortho.add(new Doctor(3, "Dr. Anil Kumar", "Orthopedics", 18, 4.9f, "MS Ortho, PGI Chandigarh", "Tue-Sun"));
        DOCTORS.put("Orthopedics", ortho);

        // Dental
        List<Doctor> dental = new ArrayList<>();
        dental.add(new Doctor(4, "Dr. Sunita Jain", "Dental Surgery", 9, 4.7f, "MDS, Maulana Azad Dental", "Mon-Sat"));
        dental.add(new Doctor(5, "Dr. Rohit Verma", "Orthodontics", 7, 4.5f, "MDS Ortho, KMC Manipal", "Mon-Fri"));
        dental.add(new Doctor(6, "Dr. Kavitha Reddy", "Periodontics", 12, 4.8f, "MDS, Nair Hospital Mumbai", "Wed-Sun"));
        DOCTORS.put("Dental", dental);

        // Gynaecology
        List<Doctor> gynaeco = new ArrayList<>();
        gynaeco.add(new Doctor(7, "Dr. Deepa Nair", "Gynaecology & Obstetrics", 15, 4.9f, "MD OBG, AIIMS, Delhi", "Mon-Sat"));
        gynaeco.add(new Doctor(8, "Dr. Ananya Bose", "Gynaecology", 11, 4.7f, "MD, Calcutta Medical College", "Tue-Sat"));
        gynaeco.add(new Doctor(9, "Dr. Meena Pillai", "High-Risk Obstetrics", 20, 4.9f, "MD, Amrita Hospital", "Mon-Fri"));
        DOCTORS.put("Gynaecology", gynaeco);

        // Cardiology
        List<Doctor> cardio = new ArrayList<>();
        cardio.add(new Doctor(10, "Dr. Vikram Singh", "Interventional Cardiology", 16, 4.9f, "DM Cardiology, SGPGI", "Mon-Fri"));
        cardio.add(new Doctor(11, "Dr. Ritu Agarwal", "Cardiology", 12, 4.7f, "DM, AIIMS Delhi", "Mon-Sat"));
        cardio.add(new Doctor(12, "Dr. Samuel Mathew", "Cardiac Electrophysiology", 14, 4.8f, "DM, CMC Vellore", "Tue-Sat"));
        DOCTORS.put("Cardiology", cardio);

        // Dermatology
        List<Doctor> derma = new ArrayList<>();
        derma.add(new Doctor(13, "Dr. Neha Gupta", "Dermatology & Cosmetology", 8, 4.6f, "MD Derma, KGMU Lucknow", "Mon-Sat"));
        derma.add(new Doctor(14, "Dr. Arjun Patel", "Dermatology", 11, 4.8f, "MD, Bombay Hospital", "Mon-Fri"));
        derma.add(new Doctor(15, "Dr. Sanya Khanna", "Aesthetic Dermatology", 6, 4.5f, "MD, Manipal Hospital", "Tue-Sun"));
        DOCTORS.put("Dermatology", derma);

        // Neurology
        List<Doctor> neuro = new ArrayList<>();
        neuro.add(new Doctor(16, "Dr. Suresh Iyer", "Neurology", 19, 4.9f, "DM Neurology, AIIMS Delhi", "Mon-Sat"));
        neuro.add(new Doctor(17, "Dr. Pooja Krishnan", "Epileptology", 13, 4.7f, "DM, NIMHANS Bangalore", "Mon-Fri"));
        neuro.add(new Doctor(18, "Dr. Mahesh Rao", "Stroke Medicine", 15, 4.8f, "DM, KEM Hospital Mumbai", "Tue-Sat"));
        DOCTORS.put("Neurology", neuro);

        // Paediatrics
        List<Doctor> paeds = new ArrayList<>();
        paeds.add(new Doctor(19, "Dr. Lalitha Kumari", "Paediatrics", 12, 4.8f, "MD Paeds, AIIMS Delhi", "Mon-Sat"));
        paeds.add(new Doctor(20, "Dr. Rahul Desai", "Neonatology", 10, 4.7f, "MD, KEM Hospital", "Mon-Fri"));
        paeds.add(new Doctor(21, "Dr. Sneha Thomas", "Paediatric Neurology", 8, 4.6f, "DM, CMC Vellore", "Wed-Sun"));
        DOCTORS.put("Paediatrics", paeds);

        // ENT
        List<Doctor> ent = new ArrayList<>();
        ent.add(new Doctor(22, "Dr. Kiran Shetty", "ENT Surgery", 13, 4.7f, "MS ENT, Manipal Hospital", "Mon-Sat"));
        ent.add(new Doctor(23, "Dr. Divya Menon", "Otolaryngology", 9, 4.6f, "MS, Amrita Institute", "Mon-Fri"));
        ent.add(new Doctor(24, "Dr. Abhijit Das", "Head & Neck Surgery", 16, 4.9f, "MS, AIIMS Delhi", "Tue-Sun"));
        DOCTORS.put("ENT", ent);

        // General Medicine
        List<Doctor> medicine = new ArrayList<>();
        medicine.add(new Doctor(25, "Dr. Sameer Khan", "Internal Medicine", 12, 4.8f, "MD Medicine, AIIMS", "Mon-Sat"));
        medicine.add(new Doctor(26, "Dr. Anita Desai", "General Physician", 10, 4.7f, "MD, AFMC Pune", "Tue-Sun"));
        DOCTORS.put("General Medicine", medicine);

        // General Surgery
        List<Doctor> surgery = new ArrayList<>();
        surgery.add(new Doctor(27, "Dr. Robert D'Souza", "General Surgeon", 20, 4.9f, "MS Surgery, CMC Vellore", "Mon-Fri"));
        surgery.add(new Doctor(28, "Dr. Kavita Singh", "Laparoscopic Surgeon", 15, 4.8f, "MS, JIPMER", "Mon-Sat"));
        DOCTORS.put("General Surgery", surgery);
    }

    public static List<Doctor> getDoctorsForDepartment(String department) {
        List<Doctor> list = DOCTORS.get(department);
        if (list == null) {
            return new ArrayList<>(); // Return empty instead of GP for better "No doctors" testing
        }
        return list;
    }
}
