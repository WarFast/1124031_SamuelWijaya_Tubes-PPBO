package com.bloodbank.model;

public enum Role {
    DONOR("Pendonor"),
    SCREENER("Petugas Medis"),
    LAB_ADMIN("Admin Lab Bank Darah");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
