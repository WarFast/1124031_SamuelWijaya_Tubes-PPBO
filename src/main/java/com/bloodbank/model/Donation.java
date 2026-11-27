package com.bloodbank.model;

import java.time.LocalDate;

public class Donation {
    public enum Status { REGISTERED, PASSED, REJECTED, COLLECTED }

    private final int id;
    private final int donorId;
    private final String donorName;
    private final BloodGroup bloodGroup;
    private final LocalDate scheduleDate;
    private final Status status;
    private final double hemoglobin;
    private final int systolic;
    private final int diastolic;
    private final double weightKg;
    private final String note;

    public Donation(int id, int donorId, String donorName, BloodGroup bloodGroup, LocalDate scheduleDate,
                    Status status, double hemoglobin, int systolic, int diastolic, double weightKg, String note) {
        this.id = id;
        this.donorId = donorId;
        this.donorName = donorName;
        this.bloodGroup = bloodGroup;
        this.scheduleDate = scheduleDate;
        this.status = status;
        this.hemoglobin = hemoglobin;
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.weightKg = weightKg;
        this.note = note;
    }

    public int getId() { return id; }
    public int getDonorId() { return donorId; }
    public String getDonorName() { return donorName; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public LocalDate getScheduleDate() { return scheduleDate; }
    public Status getStatus() { return status; }
    public double getHemoglobin() { return hemoglobin; }
    public int getSystolic() { return systolic; }
    public int getDiastolic() { return diastolic; }
    public double getWeightKg() { return weightKg; }
    public String getNote() { return note; }
}
