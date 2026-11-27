package com.bloodbank.ui;

import com.bloodbank.exception.BloodBankException;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import java.awt.Color;
import java.time.format.DateTimeParseException;
public class StatusBar extends JLabel {

    public StatusBar() {
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        clear();
    }

    public void info(String message) {

        show(message, new Color(0x1B5E20), new Color(0xE8F5E9));
    }

    public void error(String message) {

        show(message, new Color(0xB71C1C), new Color(0xFFEBEE));
    }

     public void error(Exception e) {
        if (e instanceof BloodBankException) {
            error(e.getMessage());
        } else if (e instanceof NumberFormatException) {
            error("Isian angka tidak valid. Periksa kembali.");
        } else if (e instanceof DateTimeParseException) {
            error("Format tanggal harus yyyy-MM-dd, contoh 2026-12-01.");
        } else {
            e.printStackTrace();
            error("Terjadi kesalahan: " + e);
        }
    }

    public void clear() {
        show(" ", Color.BLACK, new Color(0xF0F0F0));
    }

    private void show(String message, Color foreground, Color background) {
        setText(message);
        setForeground(foreground);
        setBackground(background);
    }
}
