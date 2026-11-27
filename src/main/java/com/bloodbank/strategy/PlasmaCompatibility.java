package com.bloodbank.strategy;

import com.bloodbank.model.BloodGroup;
public class PlasmaCompatibility implements CompatibilityStrategy {

    @Override
    public boolean isCompatible(BloodGroup donor, BloodGroup recipient) {
        return RedCellCompatibility.aboAllows(recipient.getType(), donor.getType());
    }
}
