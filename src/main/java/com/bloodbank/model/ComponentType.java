package com.bloodbank.model;

public enum ComponentType {
    WHOLE_BLOOD("Whole Blood"),
    PLATELET("Trombosit"),
    PLASMA("Plasma");

    private final String label;

    ComponentType(String label) {

        this.label = label;
    }

    public String getLabel() {

        return label;
    }

    @Override
    public String toString() {

        return label;
    }
}
