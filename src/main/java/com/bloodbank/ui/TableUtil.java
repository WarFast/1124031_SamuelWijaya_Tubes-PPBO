package com.bloodbank.ui;

import com.bloodbank.exception.ValidationException;

import javax.swing.JTable;

public class TableUtil {

    public static int selectedId(JTable table) throws ValidationException {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new ValidationException("Pilih satu baris pada tabel terlebih dahulu.");
        }
        return (Integer) table.getValueAt(row, 0);
    }
}
