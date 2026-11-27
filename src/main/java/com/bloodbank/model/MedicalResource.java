package com.bloodbank.model;

public abstract class MedicalResource {
    private final int id;

    protected MedicalResource(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public abstract String getName();
}
