package com.bloodbank;

import com.bloodbank.exception.BloodBankException;
import com.bloodbank.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
            }

            MainFrame frame;
            try {
                frame = new MainFrame(AppContext.create(), null);
            } catch (BloodBankException e) {
                frame = new MainFrame(null, e.getMessage());
            }
            frame.setVisible(true);
        });
    }
}
