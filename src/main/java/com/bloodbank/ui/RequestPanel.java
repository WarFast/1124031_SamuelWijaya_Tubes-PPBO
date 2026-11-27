package com.bloodbank.ui;

import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.BloodRequest;
import com.bloodbank.model.BloodType;
import com.bloodbank.model.ComponentType;
import com.bloodbank.model.Rhesus;
import com.bloodbank.model.User;
import com.bloodbank.service.RequestService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public class RequestPanel extends JPanel {
    private final User user;
    private final RequestService service;
    private final StatusBar status;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Rumah Sakit", "Resipien", "Komponen", "Jumlah", "Status", "Tanggal"}, 0);
    private final JTable table = new JTable(model);
    private final JTextField hospitalField = new JTextField();
    private final JComboBox<BloodType> typeBox = new JComboBox<>(BloodType.values());
    private final JComboBox<Rhesus> rhesusBox = new JComboBox<>(Rhesus.values());
    private final JComboBox<ComponentType> componentBox = new JComboBox<>(ComponentType.values());
    private final JTextField quantityField = new JTextField("1");

    public RequestPanel(User user, RequestService service, StatusBar status) {
        this.user = user;
        this.service = service;
        this.status = status;

        setLayout(new BorderLayout(8, 8));
        table.setDefaultEditor(Object.class, null);

        JButton createButton = new JButton("Buat Permintaan");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Permintaan baru dari rumah sakit"));
        form.add(new JLabel("Nama rumah sakit"));
        form.add(hospitalField);
        form.add(new JLabel("Golongan resipien"));
        form.add(typeBox);
        form.add(new JLabel("Rhesus resipien"));
        form.add(rhesusBox);
        form.add(new JLabel("Komponen"));
        form.add(componentBox);
        form.add(new JLabel("Jumlah kantong"));
        form.add(quantityField);
        form.add(new JLabel(""));
        form.add(createButton);

        JButton reloadButton = new JButton("Muat Ulang");
        JButton fulfillButton = new JButton("Proses Permintaan Terpilih");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(reloadButton);
        buttons.add(fulfillButton);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        createButton.addActionListener(e -> {
            try {
                BloodGroup group = new BloodGroup((BloodType) typeBox.getSelectedItem(),
                        (Rhesus) rhesusBox.getSelectedItem());
                service.create(user, hospitalField.getText(), group,
                        (ComponentType) componentBox.getSelectedItem(),
                        Integer.parseInt(quantityField.getText().trim()));
                status.info("Permintaan dibuat dengan status PENDING.");
                hospitalField.setText("");
                quantityField.setText("1");
                loadData();
            } catch (Exception ex) {
                status.error(ex);
            }
        });
        reloadButton.addActionListener(e -> loadData());
        fulfillButton.addActionListener(e -> {
            try {
                int used = service.fulfill(user, TableUtil.selectedId(table));
                status.info("Permintaan terpenuhi: " + used + " kantong dikeluarkan dari stok.");
                loadData();
            } catch (Exception ex) {
                status.error(ex);
            }
        });
    }

    public void loadData() {
        try {
            model.setRowCount(0);
            for (BloodRequest r : service.getAll(user)) {
                model.addRow(new Object[]{r.getId(), r.getHospitalName(), r.getBloodGroup(),
                        r.getComponentType(), r.getQuantity(), r.getStatus(), r.getCreatedOn()});
            }
        } catch (Exception e) {
            status.error(e);
        }
    }
}
