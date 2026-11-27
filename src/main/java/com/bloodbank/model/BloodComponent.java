package com.bloodbank.model;

import com.bloodbank.strategy.CompatibilityStrategy;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


public abstract class BloodComponent extends MedicalResource implements Transfusable, Expirable {
    public enum Status { AVAILABLE, ISSUED, DISCARDED }

    private final BloodGroup bloodGroup;
    private final LocalDate collectedOn;
    private final Status status;

    protected BloodComponent(int id, BloodGroup bloodGroup, LocalDate collectedOn, Status status) {
        super(id);
        this.bloodGroup = bloodGroup;
        this.collectedOn = collectedOn;
        this.status = status;
    }

    public abstract ComponentType getComponentType();

    public abstract int getShelfLifeDays();

    public abstract String getStorageTemperature();

    protected abstract CompatibilityStrategy getStrategy();

    @Override
    public String getName() {
        return getComponentType().getLabel();
    }

    @Override
    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }

    @Override
    public boolean isCompatibleWith(BloodGroup recipient) {
        return getStrategy().isCompatible(bloodGroup, recipient);
    }

    @Override
    public LocalDate getExpiryDate() {
        return collectedOn.plusDays(getShelfLifeDays());
    }

    @Override
    public boolean isExpired(LocalDate today) {
        return today.isAfter(getExpiryDate());
    }

    public long getDaysLeft(LocalDate today) {
        return ChronoUnit.DAYS.between(today, getExpiryDate());
    }

    public boolean isUsable(LocalDate today) {
        return status == Status.AVAILABLE && !isExpired(today);
    }

    public LocalDate getCollectedOn() { return collectedOn; }

    public Status getStatus() { return status; }
}
