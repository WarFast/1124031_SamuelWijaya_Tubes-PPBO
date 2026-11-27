package com.bloodbank.model;
public interface Transfusable {
    BloodGroup getBloodGroup();

    boolean isCompatibleWith(BloodGroup recipient);
}
