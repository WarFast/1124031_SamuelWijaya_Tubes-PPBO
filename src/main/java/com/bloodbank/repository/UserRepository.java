package com.bloodbank.repository;

import com.bloodbank.db.DatabaseConnection;
import com.bloodbank.exception.DatabaseException;
import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.Role;
import com.bloodbank.model.User;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class UserRepository {
    private final DatabaseConnection db;

    public UserRepository(DatabaseConnection db) {
        this.db = db;
    }

    private User map(ResultSet rs) throws SQLException {
        BloodGroup group = null;
        if (rs.getString("blood_type") != null) {
            group = BloodGroup.of(rs.getString("blood_type"), rs.getString("rhesus"));
        }
        Date last = rs.getDate("last_donation_date");
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("full_name"), Role.valueOf(rs.getString("role")), group,
                last == null ? null : last.toLocalDate());
    }

    public User findByUsername(String username) throws DatabaseException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca data pengguna: " + e.getMessage());
        }
    }

    public User findById(int id) throws DatabaseException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca data pengguna: " + e.getMessage());
        }
    }

    public void insertDonor(String username, String passwordHash, String fullName, BloodGroup group)
            throws DatabaseException {
        String sql = "INSERT INTO users (username, password_hash, full_name, role, blood_type, rhesus) "
                + "VALUES (?, ?, ?, 'DONOR', ?, ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, fullName);
            ps.setString(4, group.getType().name());
            ps.setString(5, group.getRhesus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan pendonor: " + e.getMessage());
        }
    }

    public void updateLastDonation(int userId, LocalDate date) throws DatabaseException {
        String sql = "UPDATE users SET last_donation_date = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui tanggal donor terakhir: " + e.getMessage());
        }
    }
}
