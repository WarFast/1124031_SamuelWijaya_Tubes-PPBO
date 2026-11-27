package com.bloodbank.db;

import com.bloodbank.config.AppConfig;
import com.bloodbank.exception.BloodBankException;
import com.bloodbank.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static DatabaseConnection instance;

    private final String url;
    private final String user;
    private final String password;

    private DatabaseConnection() throws BloodBankException {
        AppConfig config = AppConfig.getInstance();
        this.url = config.get("db.url");
        this.user = config.get("db.user");
        this.password = config.get("db.password", "240306lol5");
    }

    public static DatabaseConnection getInstance() throws BloodBankException {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws DatabaseException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DatabaseException("Tidak dapat terhubung ke database: " + e.getMessage());
        }
    }
}
