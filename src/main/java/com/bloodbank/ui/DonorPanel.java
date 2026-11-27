package com.bloodbank.ui;

import com.bloodbank.model.Donation;
import com.bloodbank.model.User;
import com.bloodbank.service.DonorService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;

public class DonorPanel extends JPanel {
    private final User user;
    private final DonorService service;
    private final StatusBar status;

    private final JLabel infoLabel = new JLabel(" ");
    private final JTextField dateField = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
    private final JCheckBox sickBox = new JCheckBox("Sedang sakit (demam/flu/batuk)");
    private final JCheckBox medicineBox = new JCheckBox("Sedang minum antibiotik / obat resep");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Tanggal Jadwal", "Status", "Hb (g/dL)", "Tekanan Darah", "Berat (kg)", "Catatan"}, 0);
    private final JTable table = new JTable(model);

    public DonorPanel(User user, DonorService service, StatusBar status) {
        this.user = user;
        this.service = service;
        this.status = status;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        table.setDefaultEditor(Object.class, null); // tabel hanya untuk dibaca

        infoLabel.setFont(infoLabel.getFont().deriveFont(Font.BOLD));
        add(infoLabel, BorderLayout.NORTH);

        JButton submitButton = new JButton("Daftarkan Jadwal Donor");
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.setBorder(BorderFactory.createTitledBorder("Daftar jadwal donor"));
        form.add(new JLabel("Tanggal donor (yyyy-MM-dd)"));
        form.add(dateField);
        form.add(new JLabel("Kuesioner awal, centang jika benar:"));
        form.add(sickBox);
        form.add(medicineBox);
        form.add(submitButton);

        JPanel west = new JPanel(new BorderLayout());
        west.add(form, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);

        submitButton.addActionListener(e -> {
            try {
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                service.registerSchedule(user, date, sickBox.isSelected(), medicineBox.isSelected());
                status.info("Jadwal donor terdaftar. Silakan datang untuk diperiksa petugas medis.");
                loadData();
            } catch (Exception ex) {
                status.error(ex);
            }
        });

        loadData();
    }

    public void loadData() {
        try {
            infoLabel.setText(service.describeEligibility(service.getDonor(user)));
            model.setRowCount(0);
            for (Donation d : service.getHistory(user)) {
                boolean checked = d.getStatus() != Donation.Status.REGISTERED;
                model.addRow(new Object[]{
                        d.getId(), d.getScheduleDate(), d.getStatus(),
                        checked ? String.valueOf(d.getHemoglobin()) : "-",
                        checked ? d.getSystolic() + "/" + d.getDiastolic() : "-",
                        checked ? String.valueOf(d.getWeightKg()) : "-",
                        d.getNote() == null ? "" : d.getNote()});
            }
        } catch (Exception e) {
            status.error(e);
        }
    }
}
