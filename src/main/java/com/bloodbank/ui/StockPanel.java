package com.bloodbank.ui;

import com.bloodbank.model.BloodComponent;
import com.bloodbank.model.User;
import com.bloodbank.service.StockService;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;

public class StockPanel extends JPanel {
    private final User user;
    private final StockService service;
    private final StatusBar status;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Komponen", "Golongan", "Tanggal Ambil", "Kedaluwarsa", "Sisa Hari", "Suhu Simpan"}, 0);
    private final JTable table = new JTable(model);

    public StockPanel(User user, StockService service, StatusBar status) {
        this.user = user;
        this.service = service;
        this.status = status;

        setLayout(new BorderLayout());
        table.setDefaultEditor(Object.class, null);

        JButton reloadButton = new JButton("Muat Ulang");
        JButton discardButton = new JButton("Musnahkan Stok Kedaluwarsa");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(reloadButton);
        buttons.add(discardButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        reloadButton.addActionListener(e -> loadData());
        discardButton.addActionListener(e -> {
            try {
                int count = service.discardExpired(user);
                if (count == 0) {
                    status.info("Tidak ada kantong yang kedaluwarsa.");
                } else {
                    status.info(count + " kantong kedaluwarsa sudah dimusnahkan.");
                }
                loadData();
            } catch (Exception ex) {
                status.error(ex);
            }
        });
    }

    public void loadData() {
        try {
            LocalDate today = LocalDate.now();
            model.setRowCount(0);
            for (BloodComponent bag : service.getAvailable(user)) {
                long daysLeft = bag.getDaysLeft(today);
                model.addRow(new Object[]{
                        bag.getId(), bag.getComponentType(), bag.getBloodGroup(), bag.getCollectedOn(),
                        bag.getExpiryDate(), daysLeft < 0 ? "KEDALUWARSA" : String.valueOf(daysLeft),
                        bag.getStorageTemperature()});
            }
            service.refreshAlerts();
        } catch (Exception e) {
            status.error(e);
        }
    }
}
