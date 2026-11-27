package com.bloodbank.service;

public class ScreeningResult {
    private final boolean passed;
    private final String message;

    public ScreeningResult(boolean passed, String message) {
        this.passed = passed;
        this.message = message;
    }

    public boolean isPassed() {
        return passed;
    }

    public String getMessage() {
        return message;
    }
}
