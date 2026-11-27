package com.bloodbank.ui;

import com.bloodbank.AppContext;
import com.bloodbank.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;


public class MainFrame extends JFrame implements Navigator {
    private final AppContext context;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final StatusBar status = new StatusBar();

    private LoginPanel loginPanel;
    private JPanel homePanel;
  public MainFrame(AppContext context, String startupError) {
        super("Sistem Bank Darah & Screening Donor");
        this.context = context;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(root, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        if (context == null) {
            JTextArea text = new JTextArea("Aplikasi tidak dapat dimulai.\n\n" + startupError
                    + "\n\nPerbaiki masalah di atas lalu jalankan ulang aplikasi.");
            text.setEditable(false);
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
            root.add(text, "error");
            cards.show(root, "error");
            status.error("Gagal memulai aplikasi.");
            return;
        }

        loginPanel = new LoginPanel(context.getAuthService(), status, this);
        root.add(loginPanel, "login");
        root.add(new RegisterPanel(context.getAuthService(), status, this), "register");
        showLogin();
    }

    @Override
    public void showLogin() {

      cards.show(root, "login");
    }

    @Override
    public void showRegister() {

      cards.show(root, "register");
    }

    @Override
    public void showHome(User user) {
        if (homePanel != null) {
            root.remove(homePanel);
        }
        homePanel = buildHome(user);
        root.add(homePanel, "home");
        cards.show(root, "home");
        root.revalidate();
        status.info("Selamat datang, " + user.getFullName() + ".");
    }
  private JPanel buildHome(User user) {
        JPanel content;
        switch (user.getRole()) {
            case DONOR:
                content = new DonorPanel(user, context.getDonorService(), status);
                break;
            case SCREENER:
                content = new ScreenerPanel(user, context.getScreeningService(), status);
                break;
            default:
                content = new AdminPanel(user, context.getStockService(), context.getRequestService(),
                        context.getStockMonitor(), status);
                break;
        }

        JLabel who = new JLabel(user.getFullName() + "  (" + user.getRole().getLabel() + ")");
        who.setFont(who.getFont().deriveFont(Font.BOLD));
        JButton logoutButton = new JButton("Keluar");
        logoutButton.addActionListener(e -> logout());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        bar.add(who, BorderLayout.WEST);
        bar.add(logoutButton, BorderLayout.EAST);

        JPanel home = new JPanel(new BorderLayout());
        home.add(bar, BorderLayout.NORTH);
        home.add(content, BorderLayout.CENTER);
        return home;
    }

    private void logout() {
        if (homePanel != null) {
            root.remove(homePanel);
            homePanel = null;
        }
        loginPanel.clear();
        showLogin();
        root.revalidate();
        root.repaint();
        status.info("Anda sudah keluar.");
    }
}
