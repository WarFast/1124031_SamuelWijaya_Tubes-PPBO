package com.bloodbank.repository;

import com.bloodbank.db.DatabaseConnection;
import com.bloodbank.exception.DatabaseException;
import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.BloodRequest;
import com.bloodbank.model.ComponentType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RequestRepository {
    private static final String BASE_SELECT =
            "SELECT id, hospital_name, blood_type, rhesus, component_type, quantity, status, created_on "
                    + "FROM blood_requests ";

    private final DatabaseConnection db;

    public RequestRepository(DatabaseConnection db) {
        this.db = db;
    }

    private BloodRequest map(ResultSet rs) throws SQLException {
        return new BloodRequest(rs.getInt("id"), rs.getString("hospital_name"),
                BloodGroup.of(rs.getString("blood_type"), rs.getString("rhesus")),
                ComponentType.valueOf(rs.getString("component_type")), rs.getInt("quantity"),
                BloodRequest.Status.valueOf(rs.getString("status")),
                rs.getDate("created_on").toLocalDate());
    }

    public void insert(String hospital, BloodGroup group, ComponentType type, int quantity)
            throws DatabaseException {
        String sql = "INSERT INTO blood_requests (hospital_name, blood_type, rhesus, component_type, quantity) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hospital);
            ps.setString(2, group.getType().name());
            ps.setString(3, group.getRhesus().name());
            ps.setString(4, type.name());
            ps.setInt(5, quantity);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan permintaan: " + e.getMessage());
        }
    }

    public List<BloodRequest> findAll() throws DatabaseException {
        List<BloodRequest> result = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(BASE_SELECT + "ORDER BY id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca permintaan: " + e.getMessage());
        }
        return result;
    }

    /** Mengembalikan null jika tidak ditemukan. */
    public BloodRequest findById(int id) throws DatabaseException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(BASE_SELECT + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca permintaan: " + e.getMessage());
        }
    }

    public void updateStatus(int id, BloodRequest.Status status) throws DatabaseException {
        String sql = "UPDATE blood_requests SET status = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui permintaan: " + e.getMessage());
        }
    }
}
