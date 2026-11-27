package com.bloodbank.strategy;

import com.bloodbank.model.BloodGroup;

public interface    CompatibilityStrategy {
    boolean isCompatible(BloodGroup donor, BloodGroup recipient);
}
