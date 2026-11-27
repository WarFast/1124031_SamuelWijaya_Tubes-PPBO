package com.bloodbank.model;

import java.time.LocalDate;
public class User {
    private final int id;
    private final String username;
    private final String passwordHash;
    private final String fullName;
    private final Role role;
    private final BloodGroup bloodGroup;
    private final LocalDate lastDonationDate;

    public User(int id, String username, String passwordHash, String fullName, Role role,
                BloodGroup bloodGroup, LocalDate lastDonationDate) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.bloodGroup = bloodGroup;
        this.lastDonationDate = lastDonationDate;
    }

    public int getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public String getPasswordHash() {
        return passwordHash; }
    public String getFullName() {
        return fullName;
    }
    public Role getRole() {
        return role;
    }
    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }
    public LocalDate getLastDonationDate() {
        return lastDonationDate;
    }
}
