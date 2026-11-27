package com.bloodbank.ui;

import com.bloodbank.model.User;
import com.bloodbank.observer.StockMonitor;
import com.bloodbank.service.RequestService;
import com.bloodbank.service.StockService;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
public class AdminPanel extends JPanel {
    private final StockPanel stockPanel;
    private final CollectPanel collectPanel;
    private final RequestPanel requestPanel;
    private final JTabbedPane tabs = new JTabbedPane();

    public AdminPanel(User user, StockService stockService, RequestService requestService,
                      StockMonitor monitor, StatusBar status) {
        stockPanel = new StockPanel(user, stockService, status);
        collectPanel = new CollectPanel(user, stockService, status);
        requestPanel = new RequestPanel(user, requestService, status);

        tabs.addTab("Stok Kantong Darah", stockPanel);
        tabs.addTab("Penerimaan dari Donor", collectPanel);
        tabs.addTab("Permintaan Rumah Sakit", requestPanel);

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);                     
        add(new StockAlertPanel(monitor), BorderLayout.EAST);
        tabs.addChangeListener(e -> loadSelectedTab());
        loadSelectedTab();
    }

    private void loadSelectedTab() {
        switch (tabs.getSelectedIndex()) {
            case 0:
                stockPanel.loadData();
                break;
            case 1:
                collectPanel.loadData();
                break;
            default:
                requestPanel.loadData();
                break;
        }
    }
}
