/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.kkp.app;

import com.kkp.app.admin.dashboardAdmin;
import com.kkp.app.admin.dokumenAdmin;
import com.kkp.app.admin.guruAdmin;
import com.kkp.app.admin.jadwalAdmin;
import com.kkp.app.admin.keuanganAdmin;
import com.kkp.app.admin.siswaAdmin;
import com.kkp.app.guru.dashboardGuru;
import com.kkp.app.guru.dataDiriGuru;
import com.kkp.app.guru.jadwalGuru;
import com.kkp.app.guru.presensiGuru;
import com.kkp.app.guru.tugasGuru;
import com.kkp.app.siswa.dashboardSiswa;
import com.kkp.app.siswa.dataDiriSiswa;
import com.kkp.app.siswa.dokumenSiswa;
import com.kkp.app.siswa.jadwalSiswa;
import com.kkp.app.siswa.kuisionerSiswa;
import com.kkp.app.siswa.nilaiSiswa;
import com.kkp.app.siswa.pembayaranSiswa;
import com.kkp.app.theme.ThemeManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.UIManager;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

public class masterCanvas extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(masterCanvas.class.getName());

    // Variabel kontrol sidebar & animasi
    private JPanel menuContainer;
    private boolean isSidebarOpen = false;
    private int currentSidebarWidth = 0;
    private final int TARGET_SIDEBAR_WIDTH = 220;
    private Timer slideTimer;

    // Constructor default (untuk NetBeans GUI Builder)
    public masterCanvas() {
        this("SISWA");
    }

    // Constructor utama dengan role
    public masterCanvas(String role) {
        initComponents();
        setupHamburgerAndSidebar();
        applyGlobalStyling();
        loadRolePages(role);
    }

    private void setupHamburgerAndSidebar() {
        setSize(1100, 680);
        setLocationRelativeTo(null);

        // Hapus teks bawaan "jButton1" & pasang ikon hamburger Ikonli
        btnHamMaster.setText("");
        btnHamSide.setText("");
        updateHamburgerIcons();

        // Siapkan wadah tombol menu di tengah sidebar
        menuContainer = new JPanel();
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(menuContainer);
        scrollPane.setBorder(null);
        sidebar.add(scrollPane, BorderLayout.CENTER);

        // Default: sidebar hidden (lebar 0), tombol master tampil
        sidebar.setPreferredSize(new Dimension(0, 0));
        sidebar.setVisible(false);
        btnHamMaster.setVisible(true);

        // Event klik hamburger master -> geser kanan (buka)
        btnHamMaster.addActionListener(e -> openSidebar());

        // Event klik hamburger sidebar -> geser kiri (tutup)
        btnHamSide.addActionListener(e -> closeSidebar());

        // Perbarui warna ikon otomatis saat tema berubah (Terang <-> Gelap)
        UIManager.addPropertyChangeListener(evt -> {
            if ("lookAndFeel".equals(evt.getPropertyName())) {
                updateHamburgerIcons();
            }
        });
    }

    private void applyGlobalStyling() {
        ThemeManager.applyStyleClass(sidebar, "sidebar");
        ThemeManager.applyStyleClass(sidebarTop, "sidebar");
        ThemeManager.applyStyleClass(menuContainer, "sidebar");
    }

    private void updateHamburgerIcons() {
        Color iconColor = ThemeManager.isDarkMode()
                ? Color.decode("#F3F4F6")
                : Color.decode("#1E2022");
        btnHamMaster.setIcon(FontIcon.of(FontAwesomeSolid.BARS, 18, iconColor));
        btnHamSide.setIcon(FontIcon.of(FontAwesomeSolid.BARS, 18, iconColor));
    }

    private void openSidebar() {
        if (isSidebarOpen) return;
        if (slideTimer != null && slideTimer.isRunning()) {
            slideTimer.stop();
        }

        isSidebarOpen = true;
        btnHamMaster.setVisible(false);
        sidebar.setVisible(true);

        slideTimer = new Timer(8, e -> {
            int sisa = TARGET_SIDEBAR_WIDTH - currentSidebarWidth;
            int step = Math.max(4, sisa / 4);

            currentSidebarWidth += step;
            if (currentSidebarWidth >= TARGET_SIDEBAR_WIDTH) {
                currentSidebarWidth = TARGET_SIDEBAR_WIDTH;
                ((Timer) e.getSource()).stop();
            }

            sidebar.setPreferredSize(new Dimension(currentSidebarWidth, 0));
            sidebar.revalidate();
            repaint();
        });
        slideTimer.start();
    }

    private void closeSidebar() {
        if (!isSidebarOpen) return;
        if (slideTimer != null && slideTimer.isRunning()) {
            slideTimer.stop();
        }

        isSidebarOpen = false;

        slideTimer = new Timer(8, e -> {
            int step = Math.max(4, currentSidebarWidth / 4);

            currentSidebarWidth -= step;
            if (currentSidebarWidth <= 0) {
                currentSidebarWidth = 0;
                ((Timer) e.getSource()).stop();
                sidebar.setVisible(false);
                btnHamMaster.setVisible(true);
            }

            sidebar.setPreferredSize(new Dimension(currentSidebarWidth, 0));
            sidebar.revalidate();
            repaint();
        });
        slideTimer.start();
    }

    private void loadRolePages(String role) {
        String roleAman = (role == null) ? "SISWA" : role.trim().toUpperCase();
        setTitle("Sistem Informasi LPK - " + roleAman);
        menuContainer.removeAll();
        contentCanvas.removeAll();

        Map<String, JPanel> pages = new LinkedHashMap<>();

        if ("SISWA".equals(roleAman)) {
            pages.put("Dashboard", new dashboardSiswa());
            pages.put("Data Diri", new dataDiriSiswa());
            pages.put("Nilai", new nilaiSiswa());
            pages.put("Jadwal & Presensi", new jadwalSiswa());
            pages.put("Pembayaran", new pembayaranSiswa());
            pages.put("Dokumen", new dokumenSiswa());
            pages.put("Kuisioner", new kuisionerSiswa());
        } else if ("GURU".equals(roleAman)) {
            pages.put("Dashboard", new dashboardGuru());
            pages.put("Data Diri", new dataDiriGuru());
            pages.put("Presensi", new presensiGuru());
            pages.put("Jadwal", new jadwalGuru());
            pages.put("Tugas & Nilai", new tugasGuru());
        } else {
            pages.put("Dashboard", new dashboardAdmin());
            pages.put("Siswa", new siswaAdmin());
            pages.put("Guru", new guruAdmin());
            pages.put("Keuangan", new keuanganAdmin());
            pages.put("Dokumen", new dokumenAdmin());
            pages.put("Jadwal", new jadwalAdmin());
        }

        // Tab Pengaturan tersedia untuk semua role (Siswa, Guru, Admin)
        setting panelSetting = new setting(() -> {
            this.dispose();
            // Panggil kembali frame Login milikmu di sini setelah logout, contoh:
            // new LoginForm().setVisible(true);
        });
        pages.put("Pengaturan", panelSetting);

        CardLayout cardLayout = (CardLayout) contentCanvas.getLayout();
        ButtonGroup navGroup = new ButtonGroup();
        boolean isFirst = true;

        for (Map.Entry<String, JPanel> entry : pages.entrySet()) {
            String namaMenu = entry.getKey();
            contentCanvas.add(entry.getValue(), namaMenu);

            JToggleButton btnMenu = new JToggleButton(namaMenu);
            btnMenu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            btnMenu.setHorizontalAlignment(SwingConstants.LEFT);
            btnMenu.addActionListener(e -> cardLayout.show(contentCanvas, namaMenu));

            navGroup.add(btnMenu);
            menuContainer.add(btnMenu);
            menuContainer.add(Box.createVerticalStrut(4));

            if (isFirst) {
                btnMenu.setSelected(true);
                cardLayout.show(contentCanvas, namaMenu);
                isFirst = false;
            }
        }

        menuContainer.revalidate();
        menuContainer.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        header = new javax.swing.JPanel();
        btnHamMaster = new javax.swing.JButton();
        sidebar = new javax.swing.JPanel();
        sidebarTop = new javax.swing.JPanel();
        btnHamSide = new javax.swing.JButton();
        contentCanvas = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        header.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        btnHamMaster.setText("jButton1");
        header.add(btnHamMaster);

        getContentPane().add(header, java.awt.BorderLayout.PAGE_START);

        sidebar.setLayout(new java.awt.BorderLayout());

        sidebarTop.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnHamSide.setText("jButton1");
        sidebarTop.add(btnHamSide);

        sidebar.add(sidebarTop, java.awt.BorderLayout.NORTH);

        getContentPane().add(sidebar, java.awt.BorderLayout.LINE_START);

        contentCanvas.setLayout(new java.awt.CardLayout());
        getContentPane().add(contentCanvas, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        ThemeManager.init();

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new masterCanvas("ADMIN").setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHamMaster;
    private javax.swing.JButton btnHamSide;
    private javax.swing.JPanel contentCanvas;
    private javax.swing.JPanel header;
    private javax.swing.JPanel sidebar;
    private javax.swing.JPanel sidebarTop;
    // End of variables declaration//GEN-END:variables
}