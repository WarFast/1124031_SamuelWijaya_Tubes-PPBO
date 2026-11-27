package com.bloodbank.model;

import com.bloodbank.strategy.RedCellCompatibility;
import com.bloodbank.strategy.CompatibilityStrategy;

import java.time.LocalDate;

public class Platelet extends BloodComponent {
    private static final CompatibilityStrategy STRATEGY = new RedCellCompatibility();

    public Platelet(int id, BloodGroup bloodGroup, LocalDate collectedOn, Status status) {
        super(id, bloodGroup, collectedOn, status);
    }

    @Override
    public ComponentType getComponentType() {
        return ComponentType.PLATELET;
    }

    @Override
    public int getShelfLifeDays() {
        return 5;
    }

    @Override
    public String getStorageTemperature() {
        return "20 - 24 °C (digoyang terus)";
    }

    @Override
    protected CompatibilityStrategy getStrategy() {
        return STRATEGY;
    }
}
