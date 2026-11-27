package com.bloodbank.ui;

import com.bloodbank.model.User;
import com.bloodbank.service.AuthService;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

public class LoginPanel extends JPanel {
    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    public LoginPanel(AuthService auth, StatusBar status, Navigator navigator) {
        setLayout(new GridBagLayout()); // supaya isinya otomatis di tengah

        JLabel title = new JLabel("Sistem Bank Darah");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JButton loginButton = new JButton("Masuk");
        JButton registerButton = new JButton("Daftar Pendonor");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(loginButton);
        form.add(registerButton);

        JPanel box = new JPanel(new BorderLayout(0, 16));
        box.add(title, BorderLayout.NORTH);
        box.add(form, BorderLayout.CENTER);
        add(box);

        ActionListener doLogin = e -> {
            try {
                User user = auth.login(usernameField.getText(), new String(passwordField.getPassword()));
                clear();
                navigator.showHome(user);
            } catch (Exception ex) {
                status.error(ex);
            }
        };
        loginButton.addActionListener(doLogin);
        passwordField.addActionListener(doLogin); // tekan Enter di kolom password

        registerButton.addActionListener(e -> {
            status.clear();
            navigator.showRegister();
        });
    }

    public void clear() {
        usernameField.setText("");
        passwordField.setText("");
    }
}
