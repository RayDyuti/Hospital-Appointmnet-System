package com.medapp.appointment.model;

public class Doctor {
    private final int id;
    private final String name;
    private final String specialization;
    private final int experienceYears;
    private final float rating;
    private final String qualification;
    private final String availability;

    public Doctor(int id, String name, String specialization, int experienceYears,
                  float rating, String qualification, String availability) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.rating = rating;
        this.qualification = qualification;
        this.availability = availability;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public int getExperienceYears() { return experienceYears; }
    public float getRating() { return rating; }
    public String getQualification() { return qualification; }
    public String getAvailability() { return availability; }
}
