package com.bloodbank.repository;

import com.bloodbank.db.DatabaseConnection;
import com.bloodbank.exception.DatabaseException;
import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.Donation;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DonationRepository {
    private static final String BASE_SELECT =
            "SELECT d.id, d.donor_id, u.full_name, u.blood_type, u.rhesus, d.schedule_date, d.status, "
                    + "d.hemoglobin, d.systolic, d.diastolic, d.weight_kg, d.note "
                    + "FROM donations d JOIN users u ON u.id = d.donor_id ";

    private final DatabaseConnection db;

    public DonationRepository(DatabaseConnection db) {
        this.db = db;
    }

    private Donation map(ResultSet rs) throws SQLException {
        return new Donation(rs.getInt("id"), rs.getInt("donor_id"), rs.getString("full_name"),
                BloodGroup.of(rs.getString("blood_type"), rs.getString("rhesus")),
                rs.getDate("schedule_date").toLocalDate(),
                Donation.Status.valueOf(rs.getString("status")),
                rs.getDouble("hemoglobin"), rs.getInt("systolic"), rs.getInt("diastolic"),
                rs.getDouble("weight_kg"), rs.getString("note"));
    }

    private List<Donation> select(String sqlEnding, Object parameter) throws DatabaseException {
        List<Donation> result = new ArrayList<>();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(BASE_SELECT + sqlEnding)) {
            ps.setObject(1, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca data donor: " + e.getMessage());
        }
        return result;
    }

    public void insert(int donorId, LocalDate date) throws DatabaseException {
        String sql = "INSERT INTO donations (donor_id, schedule_date) VALUES (?, ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            ps.setDate(2, Date.valueOf(date));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan jadwal donor: " + e.getMessage());
        }
    }

    /** Mengembalikan null jika tidak ditemukan. */
    public Donation findById(int id) throws DatabaseException {
        List<Donation> list = select("WHERE d.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Donation> findByDonor(int donorId) throws DatabaseException {
        return select("WHERE d.donor_id = ? ORDER BY d.schedule_date DESC, d.id DESC", donorId);
    }

    public List<Donation> findByStatus(Donation.Status status) throws DatabaseException {
        return select("WHERE d.status = ? ORDER BY d.schedule_date, d.id", status.name());
    }

    public void updateScreening(int id, Donation.Status status, double hb, int systolic, int diastolic,
                                double weight, String note) throws DatabaseException {
        String sql = "UPDATE donations SET status = ?, hemoglobin = ?, systolic = ?, diastolic = ?, "
                + "weight_kg = ?, note = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setDouble(2, hb);
            ps.setInt(3, systolic);
            ps.setInt(4, diastolic);
            ps.setDouble(5, weight);
            ps.setString(6, note);
            ps.setInt(7, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan hasil screening: " + e.getMessage());
        }
    }

    public void updateStatus(int id, Donation.Status status) throws DatabaseException {
        String sql = "UPDATE donations SET status = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui status donor: " + e.getMessage());
        }
    }
}
