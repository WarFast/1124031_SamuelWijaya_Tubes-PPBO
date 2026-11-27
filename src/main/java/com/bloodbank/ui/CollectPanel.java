package com.bloodbank.ui;

import com.bloodbank.model.ComponentType;
import com.bloodbank.model.Donation;
import com.bloodbank.model.User;
import com.bloodbank.service.StockService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
public class CollectPanel extends JPanel {
    private final User user;
    private final StockService service;
    private final StatusBar status;

    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"ID", "Pendonor", "Golongan", "Tanggal Jadwal"}, 0);
    private final JTable table = new JTable(model);
    private final JComboBox<ComponentType> componentBox = new JComboBox<>(ComponentType.values());

    public CollectPanel(User user, StockService service, StatusBar status) {
        this.user = user;
        this.service = service;
        this.status = status;

        setLayout(new BorderLayout());
        table.setDefaultEditor(Object.class, null);

        JButton reloadButton = new JButton("Muat Ulang");
        JButton collectButton = new JButton("Catat Kantong Darah");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(reloadButton);
        bottom.add(new JLabel("Komponen:"));
        bottom.add(componentBox);
        bottom.add(collectButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        reloadButton.addActionListener(e -> loadData());
        collectButton.addActionListener(e -> {
            try {
                int id = TableUtil.selectedId(table);
                ComponentType type = (ComponentType) componentBox.getSelectedItem();
                service.collect(user, id, type);
                status.info("Kantong " + type.getLabel() + " berhasil dicatat ke stok.");
                loadData();
            } catch (Exception ex) {
                status.error(ex);
            }
        });
    }

    public void loadData() {
        try {
            model.setRowCount(0);
            for (Donation d : service.getPassedDonations(user)) {
                model.addRow(new Object[]{d.getId(), d.getDonorName(), d.getBloodGroup(), d.getScheduleDate()});
            }
        } catch (Exception e) {
            status.error(e);
        }
    }
}
