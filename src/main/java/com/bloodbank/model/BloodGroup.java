package com.bloodbank.model;

import java.util.ArrayList;
import java.util.List;

public class BloodGroup {
    private final BloodType type;
    private final Rhesus rhesus;

    public BloodGroup(BloodType type, Rhesus rhesus) {
        this.type = type;
        this.rhesus = rhesus;
    }

    public static BloodGroup of(String type, String rhesus) {
        return new BloodGroup(BloodType.valueOf(type), Rhesus.valueOf(rhesus));
    }

    public static List<BloodGroup> all() {
        List<BloodGroup> groups = new ArrayList<>();
        for (BloodType t : BloodType.values()) {
            for (Rhesus r : Rhesus.values()) {
                groups.add(new BloodGroup(t, r));
            }
        }
        return groups;
    }

    public BloodType getType() {

        return type;
    }

    public Rhesus getRhesus() {

        return rhesus;
    }

    @Override
    public String toString() {

        return type.name() + rhesus.getSymbol();
    }
}
