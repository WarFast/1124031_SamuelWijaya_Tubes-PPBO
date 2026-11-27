package com.bloodbank.ui;

import com.bloodbank.model.BloodGroup;
import com.bloodbank.observer.StockMonitor;
import com.bloodbank.observer.StockObserver;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
public class StockAlertPanel extends JPanel implements StockObserver {
    private final StockMonitor monitor;
    private final JTextArea area = new JTextArea(10, 26);
    private final Map<String, String> lines = new LinkedHashMap<>();

    public StockAlertPanel(StockMonitor monitor) {
        this.monitor = monitor;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Stok per golongan darah"));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(new JScrollPane(area), BorderLayout.CENTER);
        monitor.addObserver(this);
    }

    @Override
    public void update(BloodGroup group, int count, boolean low) {
        String text = String.format("%-4s %3d   %s", group, count, low ? "MENIPIS" : "aman");
        lines.put(group.toString(), text);
        area.setText(String.join("\n", lines.values()));
    }
    @Override
    public void removeNotify() {
        monitor.removeObserver(this);
        super.removeNotify();
    }
}
