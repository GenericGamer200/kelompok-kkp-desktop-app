/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.kkp.app;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.Timer;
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
        loadRolePages(role);
    }

    private void setupHamburgerAndSidebar() {
        setSize(1100, 680);
        setLocationRelativeTo(null);

        // Hapus teks bawaan "jButton1" & pasang ikon hamburger Ikonli
        btnHamMaster.setText("");
        btnHamSide.setText("");
        btnHamMaster.setIcon(FontIcon.of(FontAwesomeSolid.BARS, 18));
        btnHamSide.setIcon(FontIcon.of(FontAwesomeSolid.BARS, 18));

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
        setTitle("Sistem Informasi LPK - " + role.toUpperCase());
        menuContainer.removeAll();
        contentCanvas.removeAll();

        Map<String, JPanel> pages = new LinkedHashMap<>();

        if ("SISWA".equalsIgnoreCase(role)) {
            pages.put("Dashboard", createTempPanel("Dashboard Siswa"));
            pages.put("Data Diri", createTempPanel("Data Diri Siswa"));
            pages.put("Nilai", createTempPanel("Nilai Materi"));
            pages.put("Jadwal & Presensi", createTempPanel("Jadwal & Presensi"));
            pages.put("Tugas", createTempPanel("Tugas Siswa"));
            pages.put("Pembayaran", createTempPanel("Pembayaran Tagihan"));
            pages.put("Dokumen", createTempPanel("Dokumen & Sertifikat"));
            pages.put("Kuisioner", createTempPanel("Kuisioner LPK & Guru"));
        } else if ("GURU".equalsIgnoreCase(role)) {
            pages.put("Dashboard", createTempPanel("Dashboard Guru"));
            pages.put("Data Diri", createTempPanel("Data Diri Guru"));
            pages.put("Presensi", createTempPanel("Presensi Siswa"));
            pages.put("Jadwal", createTempPanel("Jadwal Mengajar"));
            pages.put("Tugas & Nilai", createTempPanel("Tugas & Ujian"));
        } else {
            pages.put("Dashboard", createTempPanel("Dashboard Admin"));
            pages.put("Siswa", createTempPanel("Data Siswa & Angkatan"));
            pages.put("Guru", createTempPanel("Data Guru"));
            pages.put("Keuangan", createTempPanel("Tagihan & Pemasukan"));
            pages.put("Dokumen", createTempPanel("Verifikasi Dokumen & Sertifikat"));
            pages.put("Jadwal", createTempPanel("CRUD Jadwal"));
        }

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
    }

    private JPanel createTempPanel(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.CENTER);
        return p;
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
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new masterCanvas().setVisible(true));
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
