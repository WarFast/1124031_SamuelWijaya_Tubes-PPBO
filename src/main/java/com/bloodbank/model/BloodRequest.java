package com.bloodbank.model;

import java.time.LocalDate;

public class BloodRequest {
    public enum Status { PENDING, FULFILLED }

    private final int id;
    private final String hospitalName;
    private final BloodGroup bloodGroup;
    private final ComponentType componentType;
    private final int quantity;
    private final Status status;
    private final LocalDate createdOn;

    public BloodRequest(int id, String hospitalName, BloodGroup bloodGroup, ComponentType componentType,
                        int quantity, Status status, LocalDate createdOn) {
        this.id = id;
        this.hospitalName = hospitalName;
        this.bloodGroup = bloodGroup;
        this.componentType = componentType;
        this.quantity = quantity;
        this.status = status;
        this.createdOn = createdOn;
    }

    public int getId() { return id; }
    public String getHospitalName() {
        return hospitalName;
    }
    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }
    public ComponentType getComponentType() {
        return componentType;
    }
    public int getQuantity() {
        return quantity;
    }
    public Status getStatus() {
        return status;
    }
    public LocalDate getCreatedOn() {
        return createdOn;
    }
}
