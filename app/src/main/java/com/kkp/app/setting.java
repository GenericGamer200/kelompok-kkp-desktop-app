package com.kkp.app;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Window;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.prefs.Preferences;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class setting extends javax.swing.JPanel {

    private static final String PREF_KEY_TEMA = "app_theme_mode";
    public static final String TEMA_SISTEM = "sistem";
    public static final String TEMA_TERANG = "terang";
    public static final String TEMA_GELAP = "gelap";

    private Runnable onLogoutAction;

    public setting() {
        initComponents();
        muatPreferensiTema();
    }

    public setting(Runnable onLogoutAction) {
        this();
        this.onLogoutAction = onLogoutAction;
    }

    public void setOnLogoutAction(Runnable onLogoutAction) {
        this.onLogoutAction = onLogoutAction;
    }

    private void muatPreferensiTema() {
        Preferences prefs = Preferences.userNodeForPackage(setting.class);
        String mode = prefs.get(PREF_KEY_TEMA, TEMA_SISTEM);

        switch (mode) {
            case TEMA_TERANG:
                rbTerang.setSelected(true);
                break;
            case TEMA_GELAP:
                rbGelap.setSelected(true);
                break;
            default:
                rbIkutSistem.setSelected(true);
                break;
        }
    }

    public static void terapkanTemaTersimpan() {
        Preferences prefs = Preferences.userNodeForPackage(setting.class);
        String mode = prefs.get(PREF_KEY_TEMA, TEMA_SISTEM);
        terapkanTema(mode);
    }

    public static void terapkanTema(String mode) {
        Preferences prefs = Preferences.userNodeForPackage(setting.class);
        prefs.put(PREF_KEY_TEMA, mode);

        try {
            boolean pakaiGelap;
            if (TEMA_GELAP.equals(mode)) {
                pakaiGelap = true;
            } else if (TEMA_TERANG.equals(mode)) {
                pakaiGelap = false;
            } else {
                pakaiGelap = apakahSistemModeGelap();
            }

            if (pakaiGelap) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            FlatLaf.updateUI();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static boolean apakahSistemModeGelap() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            try {
                Process process = new ProcessBuilder(
                        "reg", "query",
                        "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize",
                        "/v", "AppsUseLightTheme"
                ).start();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.contains("AppsUseLightTheme")) {
                            return line.trim().endsWith("0x0");
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgTema = new javax.swing.ButtonGroup();
        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        panelTampilan = new javax.swing.JPanel();
        lblJudulTampilan = new javax.swing.JLabel();
        lblKetTampilan = new javax.swing.JLabel();
        rbIkutSistem = new javax.swing.JRadioButton();
        rbTerang = new javax.swing.JRadioButton();
        rbGelap = new javax.swing.JRadioButton();
        panelAkun = new javax.swing.JPanel();
        lblJudulAkun = new javax.swing.JLabel();
        lblKetAkun = new javax.swing.JLabel();
        btnKeluar = new javax.swing.JButton();

        lblJudul.setText("PENGATURAN APLIKASI");

        lblSubJudul.setText("Sesuaikan preferensi tampilan aplikasi dan kelola sesi akun Anda");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudul)
                    .addComponent(lblSubJudul))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubJudul)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblJudulTampilan.setText("Mode Tampilan");

        lblKetTampilan.setText("Pilih tema warna antarmuka aplikasi");

        bgTema.add(rbIkutSistem);
        rbIkutSistem.setSelected(true);
        rbIkutSistem.setText("Ikut Sistem");
        rbIkutSistem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbIkutSistemActionPerformed(evt);
            }
        });

        bgTema.add(rbTerang);
        rbTerang.setText("Terang");
        rbTerang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbTerangActionPerformed(evt);
            }
        });

        bgTema.add(rbGelap);
        rbGelap.setText("Gelap");
        rbGelap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbGelapActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelTampilanLayout = new javax.swing.GroupLayout(panelTampilan);
        panelTampilan.setLayout(panelTampilanLayout);
        panelTampilanLayout.setHorizontalGroup(
            panelTampilanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTampilanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelTampilanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudulTampilan)
                    .addComponent(lblKetTampilan)
                    .addGroup(panelTampilanLayout.createSequentialGroup()
                        .addComponent(rbIkutSistem)
                        .addGap(18, 18, 18)
                        .addComponent(rbTerang)
                        .addGap(18, 18, 18)
                        .addComponent(rbGelap)))
                .addContainerGap(120, Short.MAX_VALUE))
        );
        panelTampilanLayout.setVerticalGroup(
            panelTampilanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTampilanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudulTampilan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblKetTampilan)
                .addGap(12, 12, 12)
                .addGroup(panelTampilanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbIkutSistem)
                    .addComponent(rbTerang)
                    .addComponent(rbGelap))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblJudulAkun.setText("Sesi Akun");

        lblKetAkun.setText("Akhiri sesi aktif saat ini dan kembali ke halaman masuk");

        btnKeluar.setText("Keluar");
        btnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKeluarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelAkunLayout = new javax.swing.GroupLayout(panelAkun);
        panelAkun.setLayout(panelAkunLayout);
        panelAkunLayout.setHorizontalGroup(
            panelAkunLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAkunLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelAkunLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudulAkun)
                    .addComponent(lblKetAkun)
                    .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelAkunLayout.setVerticalGroup(
            panelAkunLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAkunLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudulAkun)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblKetAkun)
                .addGap(12, 12, 12)
                .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelTampilan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelAkun, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(340, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(panelTampilan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(panelAkun, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(160, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void rbIkutSistemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbIkutSistemActionPerformed
        terapkanTema(TEMA_SISTEM);
    }//GEN-LAST:event_rbIkutSistemActionPerformed

    private void rbTerangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbTerangActionPerformed
        terapkanTema(TEMA_TERANG);
    }//GEN-LAST:event_rbTerangActionPerformed

    private void rbGelapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbGelapActionPerformed
        terapkanTema(TEMA_GELAP);
    }//GEN-LAST:event_rbGelapActionPerformed

    private void btnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKeluarActionPerformed
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin keluar dari akun?",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        if (onLogoutAction != null) {
            onLogoutAction.run();
        } else {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }
            // Ganti dengan pemanggilan frame Login milikmu jika perlu:
            // new LoginFrame().setVisible(true);
        }
    }//GEN-LAST:event_btnKeluarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgTema;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJudulAkun;
    private javax.swing.JLabel lblJudulTampilan;
    private javax.swing.JLabel lblKetAkun;
    private javax.swing.JLabel lblKetTampilan;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JPanel panelAkun;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelTampilan;
    private javax.swing.JRadioButton rbGelap;
    private javax.swing.JRadioButton rbIkutSistem;
    private javax.swing.JRadioButton rbTerang;
    // End of variables declaration//GEN-END:variables
}