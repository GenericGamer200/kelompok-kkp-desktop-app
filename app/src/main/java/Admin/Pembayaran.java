/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Admin;

/**
 *
 * @author Ahmad Faisal
 */
public class Pembayaran extends javax.swing.JPanel {

    /**
     * Creates new form NewJPanel
     */
// GANTI DENGAN KODE BARU INI:
    private final Controller.SiswaController ctrl = new Controller.SiswaController();

    public Pembayaran() {
        initComponents();
        pasangGambar();
        jTextField1.putClientProperty(
            com.formdev.flatlaf.FlatClientProperties.PLACEHOLDER_TEXT,
            "Cari nama, No.Pendaftaran"
        
        );

        // Live search saat mengetik
        jTextField1.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { muatDataTabel(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { muatDataTabel(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { muatDataTabel(); }
        });

        // Filter program & status
        jComboBox1.addActionListener(e -> muatDataTabel());
        jComboBox2.addActionListener(e -> muatDataTabel());

        // Tombol Edit (jButton1) & Delete (jButton3)
        jButton1.addActionListener(e -> editPembayaranTerpilih());
        jButton3.addActionListener(e -> hapusPembayaranTerpilih());

        // Tampilkan data saat pertama dibuka
        muatDataTabel();
        
        pasangKursorTangan();
    }
    
    public void muatDataTabel() {
        String keyword = jTextField1.getText();
        String program = jComboBox1.getSelectedItem() != null
                ? jComboBox1.getSelectedItem().toString() : "Semua Program";
        String status = jComboBox2.getSelectedItem() != null
                ? jComboBox2.getSelectedItem().toString() : "Semua Status Pembayaran";

        jTable1.setModel(ctrl.getTabelPembayaran(keyword, program, status));

        java.util.Map<String, String> stats = ctrl.getStatistikPembayaran();
        jLabel13.setText(stats.get("total_tagihan"));
        jLabel12.setText(stats.get("peserta_tagihan"));
        jLabel15.setText(stats.get("total_lunas"));
        jLabel16.setText(stats.get("peserta_lunas"));
        jLabel18.setText(stats.get("total_belum_lunas"));
        jLabel19.setText(stats.get("peserta_belum_lunas"));
    }

    private void editPembayaranTerpilih() {
        int baris = jTable1.getSelectedRow();
        if (baris == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Pilih baris peserta pada tabel pembayaran terlebih dahulu!",
                    "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idPendaftaran = jTable1.getValueAt(baris, 0).toString();
        java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
        java.awt.Frame frameOwner = (win instanceof java.awt.Frame) ? (java.awt.Frame) win : null;

        Form_Pembayaran dialog = new Form_Pembayaran(frameOwner, true, idPendaftaran);
        dialog.setLocationRelativeTo(win);
        dialog.setVisible(true);
        muatDataTabel();
    }
    
    private void hapusPembayaranTerpilih() {
        int baris = jTable1.getSelectedRow();
        if (baris == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Pilih baris peserta yang riwayat pembayarannya ingin dihapus!",
                    "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idReg = jTable1.getValueAt(baris, 0).toString();
        String nama = jTable1.getValueAt(baris, 1).toString();
        String statusBayar = jTable1.getValueAt(baris, 6).toString();

        if ("Belum Bayar".equalsIgnoreCase(statusBayar)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Peserta ini belum memiliki riwayat pembayaran.",
                    "Info", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirmasi = javax.swing.JOptionPane.showConfirmDialog(this,
                "Hapus semua riwayat pembayaran milik " + idReg + " - " + nama + "?",
                "Konfirmasi Hapus", javax.swing.JOptionPane.YES_NO_OPTION);

        if (konfirmasi == javax.swing.JOptionPane.YES_OPTION && ctrl.hapusSemuaPembayaranSiswa(idReg)) {
            javax.swing.JOptionPane.showMessageDialog(this, "Riwayat pembayaran berhasil dihapus.");
            muatDataTabel();
        }
    }
    
    private void pasangGambar() {
        jLabel2.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("Assets/money-bill-svgrepo-com.svg", 45, 45));
        jLabel2.setIconTextGap(1);
        jLabel4.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("Assets/correct-checklist-list-document-extension-format-folder-svgrepo-com.svg", 35, 35));
        jLabel4.setIconTextGap(1);
        jLabel5.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("Assets/alert-svgrepo-com.svg", 35, 35));
        jLabel5.setIconTextGap(1);
    }
    
    private void pasangKursorTangan() {
    java.awt.Cursor hand = new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR);
    jComboBox1.setCursor(hand);
    jComboBox2.setCursor(hand);
    jButton1.setCursor(hand);
    jButton2.setCursor(hand);
    jButton3.setCursor(hand);
}
    
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        roundedPanel1 = new Components.RoundedPanel();
        jTextField1 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jComboBox2 = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        panelAtas = new Components.RoundedPanel();
        roundedPanel6 = new Components.RoundedPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        roundedPanel7 = new Components.RoundedPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        roundedPanel8 = new Components.RoundedPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        roundedPanel2 = new Components.RoundedPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(11, 111, 164));
        jPanel1.setPreferredSize(new java.awt.Dimension(534, 60));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Pembayaran Peserta");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(980, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        jPanel2.setLayout(new java.awt.BorderLayout());

        roundedPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jTextField1.setToolTipText("");
        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Program", "Ginou Jisshu", "SSW", "Les Bahasa Jepang" }));

        jButton1.setText("Edit");

        jButton2.setBackground(new java.awt.Color(11, 111, 164));
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("+ Catat Pembayaran");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setText("Delete");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status Pembayaran", "Lunas", "Cicilan", "Belum Bayar" }));

        javax.swing.GroupLayout roundedPanel1Layout = new javax.swing.GroupLayout(roundedPanel1);
        roundedPanel1.setLayout(roundedPanel1Layout);
        roundedPanel1Layout.setHorizontalGroup(
            roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, roundedPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(roundedPanel1Layout.createSequentialGroup()
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jTextField1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 304, Short.MAX_VALUE)
                .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 409, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40))
        );
        roundedPanel1Layout.setVerticalGroup(
            roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundedPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jTextField1, javax.swing.GroupLayout.DEFAULT_SIZE, 41, Short.MAX_VALUE)
                    .addGroup(roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel2.add(roundedPanel1, java.awt.BorderLayout.PAGE_START);

        jPanel3.setLayout(new java.awt.BorderLayout());

        panelAtas.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 1, 10, 1));
        panelAtas.setPreferredSize(new java.awt.Dimension(658, 130));
        panelAtas.setLayout(new java.awt.GridLayout(1, 4, 30, 0));

        roundedPanel6.setBackground(new java.awt.Color(255, 255, 255));
        roundedPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        roundedPanel6.setBorderColor(new java.awt.Color(204, 204, 204));
        roundedPanel6.setLayout(new java.awt.BorderLayout());

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 20, 1, 1));
        jPanel6.setPreferredSize(new java.awt.Dimension(61, 95));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        roundedPanel6.add(jPanel6, java.awt.BorderLayout.LINE_START);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        jPanel7.setLayout(new java.awt.GridLayout(3, 1));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("Total Tagihan");
        jLabel11.setMaximumSize(new java.awt.Dimension(220, 36));
        jLabel11.setMinimumSize(new java.awt.Dimension(120, 28));
        jLabel11.setName(""); // NOI18N
        jLabel11.setPreferredSize(new java.awt.Dimension(160, 32));
        jPanel7.add(jLabel11);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("Rp.1.000.000.000");
        jPanel7.add(jLabel13);

        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("100 Peserta");
        jPanel7.add(jLabel12);

        roundedPanel6.add(jPanel7, java.awt.BorderLayout.CENTER);

        panelAtas.add(roundedPanel6);

        roundedPanel7.setBackground(new java.awt.Color(255, 255, 255));
        roundedPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        roundedPanel7.setBorderColor(new java.awt.Color(204, 204, 204));
        roundedPanel7.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setPreferredSize(new java.awt.Dimension(61, 100));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        roundedPanel7.add(jPanel4, java.awt.BorderLayout.LINE_START);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setLayout(new java.awt.GridLayout(3, 1));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel14.setText("Lunas");
        jPanel5.add(jLabel14);

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("Rp.900.000.000");
        jPanel5.add(jLabel15);

        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel16.setText("90 Peserta");
        jPanel5.add(jLabel16);

        roundedPanel7.add(jPanel5, java.awt.BorderLayout.CENTER);

        panelAtas.add(roundedPanel7);

        roundedPanel8.setBackground(new java.awt.Color(255, 255, 255));
        roundedPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        roundedPanel8.setBorderColor(new java.awt.Color(204, 204, 204));
        roundedPanel8.setLayout(new java.awt.BorderLayout());

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        roundedPanel8.add(jPanel8, java.awt.BorderLayout.LINE_START);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setLayout(new java.awt.GridLayout(3, 1));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("Belum Lunas/Cicilan");
        jPanel9.add(jLabel17);

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("Rp.100.000.000");
        jPanel9.add(jLabel18);

        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setText("10 Peserta");
        jPanel9.add(jLabel19);

        roundedPanel8.add(jPanel9, java.awt.BorderLayout.CENTER);

        panelAtas.add(roundedPanel8);

        jPanel3.add(panelAtas, java.awt.BorderLayout.PAGE_START);

        roundedPanel2.setBackground(new java.awt.Color(255, 255, 255));
        roundedPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        roundedPanel2.setLayout(new java.awt.BorderLayout());

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No. Pendaftaran", "Nama Peserta", "Program", "Total Tagihan", "Terbayar", "Sisa Tagihan", "Status"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        roundedPanel2.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel3.add(roundedPanel2, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel2, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
        java.awt.Frame frameOwner = (win instanceof java.awt.Frame) ? (java.awt.Frame) win : null;
        Form_Pembayaran dialog = new Form_Pembayaran(frameOwner, true);
        dialog.setLocationRelativeTo(null); // ganti jadi dialog.setLocationRelativeTo(win); jika ingin di tengah window Main
        dialog.setVisible(true);
        muatDataTabel();
    }//GEN-LAST:event_jButton2ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private Components.RoundedPanel panelAtas;
    private Components.RoundedPanel roundedPanel1;
    private Components.RoundedPanel roundedPanel2;
    private Components.RoundedPanel roundedPanel6;
    private Components.RoundedPanel roundedPanel7;
    private Components.RoundedPanel roundedPanel8;
    // End of variables declaration//GEN-END:variables
}
