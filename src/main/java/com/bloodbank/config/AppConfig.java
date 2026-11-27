package com.bloodbank.config;

import com.bloodbank.exception.BloodBankException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class AppConfig {
    private static AppConfig instance;

    private final Properties props = new Properties();

    private AppConfig() throws BloodBankException {
        String path = System.getProperty("bloodbank.config", "config.properties");
        try (FileInputStream in = new FileInputStream(path)) {
            props.load(in);
        } catch (IOException e) {
            throw new BloodBankException("File konfigurasi tidak ditemukan: " + new File(path).getAbsolutePath()
                    + ". Salin config.properties.example menjadi config.properties lalu isi sesuai komputermu.");
        }
    }

    public static AppConfig getInstance() throws BloodBankException {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public String get(String key) throws BloodBankException {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new BloodBankException("Konfigurasi '" + key + "' belum diisi di config.properties.");
        }
        return value.trim();
    }

    public String get(String key, String defaultValue) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }

    public int getInt(String key, int defaultValue) throws BloodBankException {
        try {
            return Integer.parseInt(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            throw new BloodBankException("Konfigurasi '" + key + "' harus berupa bilangan bulat.");
        }
    }
}
