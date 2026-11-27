package com.bloodbank.db;

import com.bloodbank.exception.DatabaseException;
import com.bloodbank.model.Role;
import com.bloodbank.security.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {
    private final DatabaseConnection db;

    public DatabaseSetup(DatabaseConnection db) {
        this.db = db;
    }

    public void run() throws DatabaseException {
        String[] createTables = {
            "CREATE TABLE IF NOT EXISTS users ("
                + "id SERIAL PRIMARY KEY, "
                + "username VARCHAR(50) UNIQUE NOT NULL, "
                + "password_hash VARCHAR(100) NOT NULL, "
                + "full_name VARCHAR(100) NOT NULL, "
                + "role VARCHAR(20) NOT NULL, "
                + "blood_type VARCHAR(2), "
                + "rhesus VARCHAR(8), "
                + "last_donation_date DATE)",

            "CREATE TABLE IF NOT EXISTS donations ("
                + "id SERIAL PRIMARY KEY, "
                + "donor_id INT NOT NULL REFERENCES users(id), "
                + "schedule_date DATE NOT NULL, "
                + "status VARCHAR(15) NOT NULL DEFAULT 'REGISTERED', "
                + "hemoglobin NUMERIC(4,1) NOT NULL DEFAULT 0, "
                + "systolic INT NOT NULL DEFAULT 0, "
                + "diastolic INT NOT NULL DEFAULT 0, "
                + "weight_kg NUMERIC(5,1) NOT NULL DEFAULT 0, "
                + "note VARCHAR(255))",

            "CREATE TABLE IF NOT EXISTS blood_bags ("
                + "id SERIAL PRIMARY KEY, "
                + "component_type VARCHAR(15) NOT NULL, "
                + "blood_type VARCHAR(2) NOT NULL, "
                + "rhesus VARCHAR(8) NOT NULL, "
                + "collected_on DATE NOT NULL, "
                + "status VARCHAR(10) NOT NULL DEFAULT 'AVAILABLE', "
                + "donor_id INT REFERENCES users(id))",

            "CREATE TABLE IF NOT EXISTS blood_requests ("
                + "id SERIAL PRIMARY KEY, "
                + "hospital_name VARCHAR(100) NOT NULL, "
                + "blood_type VARCHAR(2) NOT NULL, "
                + "rhesus VARCHAR(8) NOT NULL, "
                + "component_type VARCHAR(15) NOT NULL, "
                + "quantity INT NOT NULL, "
                + "status VARCHAR(10) NOT NULL DEFAULT 'PENDING', "
                + "created_on DATE NOT NULL DEFAULT CURRENT_DATE)"
        };

        try (Connection c = db.getConnection(); Statement st = c.createStatement()) {
            for (String sql : createTables) {
                st.execute(sql);
            }
            seedStaff(c, "admin", "Admin Lab", Role.LAB_ADMIN, "admin123");
            seedStaff(c,"admin2","adminbaru",Role.LAB_ADMIN,"admin246");
            seedStaff(c, "screener", "Petugas Medis", Role.SCREENER, "screener123");
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyiapkan tabel database: " + e.getMessage());
        }
    }

    private void seedStaff(Connection c, String username, String fullName, Role role, String password)
            throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, role) VALUES (?, ?, ?, ?) "
                + "ON CONFLICT (username) DO NOTHING";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(username, password));
            ps.setString(3, fullName);
            ps.setString(4, role.name());
            ps.executeUpdate();
        }
    }
}
