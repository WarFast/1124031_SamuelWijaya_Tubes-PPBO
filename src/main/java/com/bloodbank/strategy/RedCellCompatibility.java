package com.bloodbank.strategy;

import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.BloodType;
import com.bloodbank.model.Rhesus;
public class RedCellCompatibility implements CompatibilityStrategy {

    @Override
    public boolean isCompatible(BloodGroup donor, BloodGroup recipient) {
        boolean aboOk = aboAllows(donor.getType(), recipient.getType());
        boolean rhesusOk = donor.getRhesus() == Rhesus.NEGATIVE || recipient.getRhesus() == Rhesus.POSITIVE;
        return aboOk && rhesusOk;
    }
    public static boolean aboAllows(BloodType donor, BloodType recipient) {
        if (donor == BloodType.O) {
            return true;
        }
        if (donor == recipient) {
            return true;
        }
        return recipient == BloodType.AB;
    }
}
