package com.bloodbank.model;

import com.bloodbank.strategy.RedCellCompatibility;
import com.bloodbank.strategy.CompatibilityStrategy;

import java.time.LocalDate;
public class WholeBlood extends BloodComponent {
    private static final CompatibilityStrategy STRATEGY = new RedCellCompatibility();

    public WholeBlood(int id, BloodGroup bloodGroup, LocalDate collectedOn, Status status) {
        super(id, bloodGroup, collectedOn, status);
    }

    @Override
    public ComponentType getComponentType() {
        return ComponentType.WHOLE_BLOOD;
    }

    @Override
    public int getShelfLifeDays() {
        return 35;
    }

    @Override
    public String getStorageTemperature() {
        return "2 - 6 °C";
    }

    @Override
    protected CompatibilityStrategy getStrategy() {
        return STRATEGY;
    }
}
