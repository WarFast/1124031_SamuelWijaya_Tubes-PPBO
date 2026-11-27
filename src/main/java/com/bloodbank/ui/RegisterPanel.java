package com.bloodbank.ui;

import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.BloodType;
import com.bloodbank.model.Rhesus;
import com.bloodbank.service.AuthService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

public class RegisterPanel extends JPanel {
    private final JTextField nameField = new JTextField(15);
    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JComboBox<BloodType> typeBox = new JComboBox<>(BloodType.values());
    private final JComboBox<Rhesus> rhesusBox = new JComboBox<>(Rhesus.values());

    public RegisterPanel(AuthService auth, StatusBar status, Navigator navigator) {
        setLayout(new GridBagLayout());

        JLabel title = new JLabel("Pendaftaran Pendonor Baru");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JButton registerButton = new JButton("Daftar");
        JButton backButton = new JButton("Kembali");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nama lengkap"));
        form.add(nameField);
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(new JLabel("Golongan darah"));
        form.add(typeBox);
        form.add(new JLabel("Rhesus"));
        form.add(rhesusBox);
        form.add(registerButton);
        form.add(backButton);

        JPanel box = new JPanel(new BorderLayout(0, 16));
        box.add(title, BorderLayout.NORTH);
        box.add(form, BorderLayout.CENTER);
        add(box);

        registerButton.addActionListener(e -> {
            try {
                BloodGroup group = new BloodGroup((BloodType) typeBox.getSelectedItem(),
                        (Rhesus) rhesusBox.getSelectedItem());
                auth.registerDonor(usernameField.getText(), nameField.getText(),
                        new String(passwordField.getPassword()), group);
                nameField.setText("");
                usernameField.setText("");
                passwordField.setText("");
                navigator.showLogin();
                status.info("Pendaftaran berhasil. Silakan masuk dengan akun Anda.");
            } catch (Exception ex) {
                status.error(ex);
            }
        });
        backButton.addActionListener(e -> {
            status.clear();
            navigator.showLogin();
        });
    }
}
