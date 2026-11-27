package com.bloodbank.repository;

import com.bloodbank.db.DatabaseConnection;
import com.bloodbank.exception.DatabaseException;
import com.bloodbank.model.BloodComponent;
import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.ComponentType;
import com.bloodbank.model.Platelet;
import com.bloodbank.model.Plasma;
import com.bloodbank.model.WholeBlood;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BloodBagRepository {
    private final DatabaseConnection db;

    public BloodBagRepository(DatabaseConnection db) {
        this.db = db;
    }

    private BloodComponent map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        BloodGroup group = BloodGroup.of(rs.getString("blood_type"), rs.getString("rhesus"));
        LocalDate collectedOn = rs.getDate("collected_on").toLocalDate();
        BloodComponent.Status status = BloodComponent.Status.valueOf(rs.getString("status"));
        ComponentType type = ComponentType.valueOf(rs.getString("component_type"));

        switch (type) {
            case WHOLE_BLOOD:
                return new WholeBlood(id, group, collectedOn, status);
            case PLATELET:
                return new Platelet(id, group, collectedOn, status);
            default:
                return new Plasma(id, group, collectedOn, status);
        }
    }

    public List<BloodComponent> findAvailable() throws DatabaseException {
        String sql = "SELECT id, component_type, blood_type, rhesus, collected_on, status "
                + "FROM blood_bags WHERE status = 'AVAILABLE' ORDER BY collected_on, id";
        List<BloodComponent> result = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca stok kantong darah: " + e.getMessage());
        }
        return result;
    }

    public void insert(ComponentType type, BloodGroup group, LocalDate collectedOn, int donorId)
            throws DatabaseException {
        String sql = "INSERT INTO blood_bags (component_type, blood_type, rhesus, collected_on, donor_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, type.name());
            ps.setString(2, group.getType().name());
            ps.setString(3, group.getRhesus().name());
            ps.setDate(4, Date.valueOf(collectedOn));
            ps.setInt(5, donorId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan kantong darah: " + e.getMessage());
        }
    }

    public void updateStatus(int id, BloodComponent.Status status) throws DatabaseException {
        String sql = "UPDATE blood_bags SET status = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui status kantong darah: " + e.getMessage());
        }
    }
}
