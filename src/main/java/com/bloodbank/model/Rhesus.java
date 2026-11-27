package com.bloodbank.model;

public enum Rhesus {
    POSITIVE("+", "Positif (+)"),
    NEGATIVE("-", "Negatif (-)");

    private final String symbol;
    private final String label;

    Rhesus(String symbol, String label) {
        this.symbol = symbol;
        this.label = label;
    }

    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return label;
    }
}
