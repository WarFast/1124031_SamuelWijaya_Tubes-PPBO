package com.bloodbank.model;

import java.time.LocalDate;

public interface Expirable {
    LocalDate getExpiryDate();

    boolean isExpired(LocalDate today);
}
