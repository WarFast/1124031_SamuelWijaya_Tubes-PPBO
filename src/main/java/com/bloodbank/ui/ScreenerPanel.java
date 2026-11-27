package com.bloodbank.ui;

import com.bloodbank.model.Donation;
import com.bloodbank.model.User;
import com.bloodbank.service.ScreeningResult;
import com.bloodbank.service.ScreeningService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class ScreenerPanel extends JPanel {
    private final User user;
    private final ScreeningService service;
    private final StatusBar status;

    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"ID", "Pendonor", "Golongan", "Tanggal Jadwal"}, 0);
    private final JTable table = new JTable(model);
    private final JTextField hbField = new JTextField();
    private final JTextField systolicField = new JTextField();
    private final JTextField diastolicField = new JTextField();
    private final JTextField weightField = new JTextField();
    private final JTextField noteField = new JTextField();

    public ScreenerPanel(User user, ScreeningService service, StatusBar status) {
        this.user = user;
        this.service = service;
        this.status = status;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        table.setDefaultEditor(Object.class, null);

        JButton reloadButton = new JButton("Muat Ulang");
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createTitledBorder("Pendonor menunggu pemeriksaan"));
        top.add(new JScrollPane(table), BorderLayout.CENTER);
        top.add(reloadButton, BorderLayout.SOUTH);

        JButton saveButton = new JButton("Simpan Hasil Screening");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Hasil pemeriksaan pendonor yang dipilih"));
        form.add(new JLabel("Kadar Hb (g/dL)"));
        form.add(hbField);
        form.add(new JLabel("Tekanan sistolik (mmHg)"));
        form.add(systolicField);
        form.add(new JLabel("Tekanan diastolik (mmHg)"));
        form.add(diastolicField);
        form.add(new JLabel("Berat badan (kg)"));
        form.add(weightField);
        form.add(new JLabel("Catatan (boleh kosong)"));
        form.add(noteField);
        form.add(new JLabel(""));
        form.add(saveButton);

        add(top, BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);

        reloadButton.addActionListener(e -> loadData());
        saveButton.addActionListener(e -> {
            try {
                int id = TableUtil.selectedId(table);
                double hb = Double.parseDouble(hbField.getText().trim().replace(',', '.'));
                int systolic = Integer.parseInt(systolicField.getText().trim());
                int diastolic = Integer.parseInt(diastolicField.getText().trim());
                double weight = Double.parseDouble(weightField.getText().trim().replace(',', '.'));

                ScreeningResult result = service.screen(user, id, hb, systolic, diastolic, weight,
                        noteField.getText().trim());
                if (result.isPassed()) {
                    status.info("LOLOS: " + result.getMessage());
                } else {
                    status.error("DITOLAK: " + result.getMessage());
                }
                hbField.setText("");
                systolicField.setText("");
                diastolicField.setText("");
                weightField.setText("");
                noteField.setText("");
                loadData();
            } catch (Exception ex) {
                status.error(ex);
            }
        });

        loadData();
    }

    public void loadData() {
        try {
            model.setRowCount(0);
            for (Donation d : service.getWaiting(user)) {
                model.addRow(new Object[]{d.getId(), d.getDonorName(), d.getBloodGroup(), d.getScheduleDate()});
            }
        } catch (Exception e) {
            status.error(e);
        }
    }
}
