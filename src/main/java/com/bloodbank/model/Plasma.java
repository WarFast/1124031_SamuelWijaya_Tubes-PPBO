package com.bloodbank.model;

import com.bloodbank.strategy.PlasmaCompatibility;
import com.bloodbank.strategy.CompatibilityStrategy;

import java.time.LocalDate;

public class Plasma extends BloodComponent {
    private static final CompatibilityStrategy STRATEGY = new PlasmaCompatibility();

    public Plasma(int id, BloodGroup bloodGroup, LocalDate collectedOn, Status status) {
        super(id, bloodGroup, collectedOn, status);
    }

    @Override
    public ComponentType getComponentType() {
        return ComponentType.PLASMA;
    }

    @Override
    public int getShelfLifeDays() {
        return 365;
    }

    @Override
    public String getStorageTemperature() {
        return "di bawah -18 °C (beku)";
    }

    @Override
    protected CompatibilityStrategy getStrategy() {
        return STRATEGY;
    }
}
