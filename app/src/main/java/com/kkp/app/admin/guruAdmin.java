package com.kkp.app.admin;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class guruAdmin extends javax.swing.JPanel {

    public static class GuruItem {
        public final int idGuru;
        public String npg; // Nomor Pokok Guru (kode registrasi guru)
        public String namaLengkap;
        public String kelamin;
        public String noTelp;
        public String email;
        public String bidangAjar;
        public String status;

        public GuruItem(
                int idGuru,
                String npg,
                String namaLengkap,
                String kelamin,
                String noTelp,
                String email,
                String bidangAjar,
                String status) {
            this.idGuru = idGuru;
            this.npg = npg;
            this.namaLengkap = namaLengkap;
            this.kelamin = kelamin;
            this.noTelp = noTelp;
            this.email = email;
            this.bidangAjar = bidangAjar;
            this.status = status;
        }
    }

    private final List<GuruItem> daftarGuru = new ArrayList<>();
    private final List<GuruItem> daftarTampil = new ArrayList<>();
    private Integer idGuruSedangDiedit = null;

    public guruAdmin() {
        initComponents();
        aturLebarKolomTabel();
        muatDataContoh();
    }

    private void aturLebarKolomTabel() {
        tblGuru.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblGuru.getColumnModel().getColumn(1).setPreferredWidth(115);
        tblGuru.getColumnModel().getColumn(2).setPreferredWidth(185);
        tblGuru.getColumnModel().getColumn(3).setPreferredWidth(190);
        tblGuru.getColumnModel().getColumn(4).setPreferredWidth(115);
        tblGuru.getColumnModel().getColumn(5).setPreferredWidth(130);
    }

    public void setDaftarGuru(List<GuruItem> dataBaru) {
        daftarGuru.clear();
        if (dataBaru != null) {
            daftarGuru.addAll(dataBaru);
        }
        resetForm();
        terapkanFilterDanTampilkan();
    }

    public List<GuruItem> getDaftarGuru() {
        return daftarGuru;
    }

    private void muatDataContoh() {
        List<GuruItem> contoh = new ArrayList<>();
        contoh.add(new GuruItem(
                201, "NPG-2026-001", "Hendra Wijaya, S.S.", "Laki-laki",
                "081290001101", "hendra.sensei@lpk.id", "Bahasa Jepang N5", "Aktif"));
        contoh.add(new GuruItem(
                202, "NPG-2026-002", "Ayaka Sato, M.Pd.", "Perempuan",
                "081290001102", "ayaka.sensei@lpk.id", "Bahasa Jepang N4", "Aktif"));
        contoh.add(new GuruItem(
                203, "NPG-2026-003", "Bambang Sudarsono, S.T.", "Laki-laki",
                "081290001103", "bambang.instruktur@lpk.id", "Pelatihan Industri - Manufaktur", "Aktif"));
        contoh.add(new GuruItem(
                204, "NPG-2026-004", "Ns. Rina Marlina, S.Kep.", "Perempuan",
                "081290001104", "", "Pelatihan Industri - Kaigo", "Belum Registrasi Akun"));
        setDaftarGuru(contoh);
    }

    private void terapkanFilterDanTampilkan() {
        String filterBidang = (cmbFilterBidang.getSelectedItem() != null)
                ? cmbFilterBidang.getSelectedItem().toString()
                : "Semua Bidang Ajar";
        String filterStatus = (cmbFilterStatus.getSelectedItem() != null)
                ? cmbFilterStatus.getSelectedItem().toString()
                : "Semua Status";
        String keyword = txtCariGuru.getText().trim().toLowerCase();

        daftarTampil.clear();
        for (GuruItem g : daftarGuru) {
            boolean cocokBidang = "Semua Bidang Ajar".equals(filterBidang)
                    || g.bidangAjar.equalsIgnoreCase(filterBidang);
            boolean cocokStatus = "Semua Status".equals(filterStatus)
                    || g.status.equalsIgnoreCase(filterStatus);
            boolean cocokCari = keyword.isEmpty()
                    || g.namaLengkap.toLowerCase().contains(keyword)
                    || g.npg.toLowerCase().contains(keyword)
                    || g.bidangAjar.toLowerCase().contains(keyword)
                    || g.noTelp.toLowerCase().contains(keyword);

            if (cocokBidang && cocokStatus && cocokCari) {
                daftarTampil.add(g);
            }
        }

        DefaultTableModel model = (DefaultTableModel) tblGuru.getModel();
        model.setRowCount(0);

        int no = 1;
        for (GuruItem g : daftarTampil) {
            model.addRow(new Object[]{
                no++,
                g.npg,
                g.namaLengkap,
                g.bidangAjar,
                g.noTelp,
                g.status
            });
        }

        lblTotalGuruTampil.setText("Menampilkan " + daftarTampil.size() + " dari " + daftarGuru.size() + " guru");
    }

    private void resetForm() {
        idGuruSedangDiedit = null;
        lblFormTitle.setText("Form Tambah Guru & NPG");
        btnSimpanGuru.setText("Simpan Guru");

        txtNpg.setText("");
        txtNamaLengkap.setText("");
        if (cmbKelamin.getItemCount() > 0) {
            cmbKelamin.setSelectedIndex(0);
        }
        txtNoTelp.setText("");
        txtEmail.setText("");
        if (cmbBidangAjar.getItemCount() > 0) {
            cmbBidangAjar.setSelectedIndex(0);
        }
        if (cmbStatusGuru.getItemCount() > 0) {
            cmbStatusGuru.setSelectedIndex(0);
        }

        tblGuru.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        btnRefreshData = new javax.swing.JButton();
        panelFormGuru = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        scrollFormIsian = new javax.swing.JScrollPane();
        panelIsianDalam = new javax.swing.JPanel();
        lblNpg = new javax.swing.JLabel();
        txtNpg = new javax.swing.JTextField();
        lblNamaLengkap = new javax.swing.JLabel();
        txtNamaLengkap = new javax.swing.JTextField();
        lblKelamin = new javax.swing.JLabel();
        cmbKelamin = new javax.swing.JComboBox<>();
        lblNoTelp = new javax.swing.JLabel();
        txtNoTelp = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblBidangAjar = new javax.swing.JLabel();
        cmbBidangAjar = new javax.swing.JComboBox<>();
        lblStatusGuru = new javax.swing.JLabel();
        cmbStatusGuru = new javax.swing.JComboBox<>();
        btnResetForm = new javax.swing.JButton();
        btnSimpanGuru = new javax.swing.JButton();
        panelDaftarGuru = new javax.swing.JPanel();
        lblFilterBidang = new javax.swing.JLabel();
        cmbFilterBidang = new javax.swing.JComboBox<>();
        lblFilterStatus = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        lblCariGuru = new javax.swing.JLabel();
        txtCariGuru = new javax.swing.JTextField();
        scrollTabelGuru = new javax.swing.JScrollPane();
        tblGuru = new javax.swing.JTable();
        lblTotalGuruTampil = new javax.swing.JLabel();
        btnEditGuru = new javax.swing.JButton();
        btnHapusGuru = new javax.swing.JButton();

        lblJudul.setText("DATA GURU & INSTRUKTUR LPK");

        lblSubJudul.setText("Kelola Nomor Pokok Guru (NPG), biodata pengajar, dan penetapan bidang ajar");

        btnRefreshData.setText("Muat Ulang");
        btnRefreshData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshDataActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudul)
                    .addComponent(lblSubJudul))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefreshData)
                .addGap(16, 16, 16))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRefreshData)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubJudul)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblFormTitle.setText("Form Tambah Guru & NPG");

        lblNpg.setText("Nomor Pokok Guru (NPG):");

        lblNamaLengkap.setText("Nama Lengkap & Gelar:");

        lblKelamin.setText("Jenis Kelamin:");

        cmbKelamin.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Laki-laki", "Perempuan" }));

        lblNoTelp.setText("Nomor Telepon / WA:");

        lblEmail.setText("Email Akun (Opsional):");

        lblBidangAjar.setText("Bidang Ajar:");

        cmbBidangAjar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Bahasa Jepang N5", "Bahasa Jepang N4", "Budaya & Etika Kerja Jepang", "Pelatihan Industri - Manufaktur", "Pelatihan Industri - Kaigo", "Pelatihan Industri - Konstruksi", "Pelatihan Industri - Pertanian", "Pelatihan Industri - Perhotelan" }));

        lblStatusGuru.setText("Status Guru:");

        cmbStatusGuru.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Belum Registrasi Akun", "Aktif", "Nonaktif" }));

        javax.swing.GroupLayout panelIsianDalamLayout = new javax.swing.GroupLayout(panelIsianDalam);
        panelIsianDalam.setLayout(panelIsianDalamLayout);
        panelIsianDalamLayout.setHorizontalGroup(
            panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIsianDalamLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNpg)
                    .addComponent(txtNamaLengkap)
                    .addComponent(cmbKelamin, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNoTelp)
                    .addComponent(txtEmail)
                    .addComponent(cmbBidangAjar, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbStatusGuru, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelIsianDalamLayout.createSequentialGroup()
                        .addGroup(panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNpg)
                            .addComponent(lblNamaLengkap)
                            .addComponent(lblKelamin)
                            .addComponent(lblNoTelp)
                            .addComponent(lblEmail)
                            .addComponent(lblBidangAjar)
                            .addComponent(lblStatusGuru))
                        .addGap(0, 115, Short.MAX_VALUE)))
                .addGap(8, 8, 8))
        );
        panelIsianDalamLayout.setVerticalGroup(
            panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIsianDalamLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblNpg)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNpg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblNamaLengkap)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNamaLengkap, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblKelamin)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbKelamin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblNoTelp)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNoTelp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblEmail)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblBidangAjar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbBidangAjar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblStatusGuru)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbStatusGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        scrollFormIsian.setViewportView(panelIsianDalam);

        btnResetForm.setText("Reset");
        btnResetForm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetFormActionPerformed(evt);
            }
        });

        btnSimpanGuru.setText("Simpan Guru");
        btnSimpanGuru.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanGuruActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelFormGuruLayout = new javax.swing.GroupLayout(panelFormGuru);
        panelFormGuru.setLayout(panelFormGuruLayout);
        panelFormGuruLayout.setHorizontalGroup(
            panelFormGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormGuruLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelFormGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollFormIsian, javax.swing.GroupLayout.DEFAULT_SIZE, 315, Short.MAX_VALUE)
                    .addGroup(panelFormGuruLayout.createSequentialGroup()
                        .addComponent(lblFormTitle)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFormGuruLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnResetForm)
                        .addGap(8, 8, 8)
                        .addComponent(btnSimpanGuru)))
                .addGap(12, 12, 12))
        );
        panelFormGuruLayout.setVerticalGroup(
            panelFormGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormGuruLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblFormTitle)
                .addGap(8, 8, 8)
                .addComponent(scrollFormIsian, javax.swing.GroupLayout.DEFAULT_SIZE, 415, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(panelFormGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanGuru)
                    .addComponent(btnResetForm))
                .addGap(10, 10, 10))
        );

        lblFilterBidang.setText("Bidang Ajar:");

        cmbFilterBidang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Bidang Ajar", "Bahasa Jepang N5", "Bahasa Jepang N4", "Budaya & Etika Kerja Jepang", "Pelatihan Industri - Manufaktur", "Pelatihan Industri - Kaigo", "Pelatihan Industri - Konstruksi", "Pelatihan Industri - Pertanian", "Pelatihan Industri - Perhotelan" }));
        cmbFilterBidang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterBidangActionPerformed(evt);
            }
        });

        lblFilterStatus.setText("Status:");

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Aktif", "Belum Registrasi Akun", "Nonaktif" }));
        cmbFilterStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterStatusActionPerformed(evt);
            }
        });

        lblCariGuru.setText("Cari:");

        txtCariGuru.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariGuruKeyReleased(evt);
            }
        });

        tblGuru.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "NPG", "Nama Guru", "Bidang Ajar", "No. Telp", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblGuru.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollTabelGuru.setViewportView(tblGuru);

        lblTotalGuruTampil.setText("Menampilkan 0 guru");

        btnEditGuru.setText("Ubah Data Terpilih");
        btnEditGuru.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditGuruActionPerformed(evt);
            }
        });

        btnHapusGuru.setText("Hapus");
        btnHapusGuru.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusGuruActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelDaftarGuruLayout = new javax.swing.GroupLayout(panelDaftarGuru);
        panelDaftarGuru.setLayout(panelDaftarGuruLayout);
        panelDaftarGuruLayout.setHorizontalGroup(
            panelDaftarGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarGuruLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelDaftarGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTabelGuru, javax.swing.GroupLayout.DEFAULT_SIZE, 545, Short.MAX_VALUE)
                    .addGroup(panelDaftarGuruLayout.createSequentialGroup()
                        .addComponent(lblFilterBidang)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilterBidang, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblFilterStatus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblCariGuru)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCariGuru))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelDaftarGuruLayout.createSequentialGroup()
                        .addComponent(lblTotalGuruTampil)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEditGuru)
                        .addGap(8, 8, 8)
                        .addComponent(btnHapusGuru)))
                .addGap(12, 12, 12))
        );
        panelDaftarGuruLayout.setVerticalGroup(
            panelDaftarGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarGuruLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelDaftarGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilterBidang)
                    .addComponent(cmbFilterBidang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFilterStatus)
                    .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCariGuru)
                    .addComponent(txtCariGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(scrollTabelGuru)
                .addGap(10, 10, 10)
                .addGroup(panelDaftarGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHapusGuru)
                    .addComponent(btnEditGuru)
                    .addComponent(lblTotalGuruTampil))
                .addGap(10, 10, 10))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(panelFormGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(panelDaftarGuru, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelFormGuru, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelDaftarGuru, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshDataActionPerformed
        // TODO: Query ulang data seluruh guru dari SQLite
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_btnRefreshDataActionPerformed

    private void btnResetFormActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetFormActionPerformed
        resetForm();
    }//GEN-LAST:event_btnResetFormActionPerformed

    private void btnSimpanGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanGuruActionPerformed
        String npg = txtNpg.getText().trim();
        String nama = txtNamaLengkap.getText().trim();
        String kelamin = (cmbKelamin.getSelectedItem() != null) ? cmbKelamin.getSelectedItem().toString() : "";
        String noTelp = txtNoTelp.getText().trim();
        String email = txtEmail.getText().trim();
        String bidangAjar = (cmbBidangAjar.getSelectedItem() != null) ? cmbBidangAjar.getSelectedItem().toString() : "";
        String status = (cmbStatusGuru.getSelectedItem() != null) ? cmbStatusGuru.getSelectedItem().toString() : "";

        if (npg.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nomor Pokok Guru (NPG) dan Nama Lengkap wajib diisi.",
                    "Validasi Data Guru", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (GuruItem g : daftarGuru) {
            boolean samaNpg = g.npg.equalsIgnoreCase(npg);
            boolean bukanDiriSendiri = (idGuruSedangDiedit == null || g.idGuru != idGuruSedangDiedit);
            if (samaNpg && bukanDiriSendiri) {
                JOptionPane.showMessageDialog(this,
                        "NPG \"" + npg + "\" sudah terdaftar pada guru lain.",
                        "Duplikasi NPG", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        if (idGuruSedangDiedit == null) {
            int newId = daftarGuru.size() + 201;
            // TODO: Jalankan INSERT INTO guru (npg, nama_lengkap, kelamin, no_telp, email, bidang_ajar, status) VALUES (...) di SQLite
            daftarGuru.add(new GuruItem(
                    newId, npg, nama, kelamin, noTelp, email, bidangAjar, status));
            JOptionPane.showMessageDialog(this,
                    "Data guru baru dengan NPG " + npg + " berhasil ditambahkan.",
                    "Guru Tersimpan", JOptionPane.INFORMATION_MESSAGE);
        } else {
            for (GuruItem g : daftarGuru) {
                if (g.idGuru == idGuruSedangDiedit) {
                    g.npg = npg;
                    g.namaLengkap = nama;
                    g.kelamin = kelamin;
                    g.noTelp = noTelp;
                    g.email = email;
                    g.bidangAjar = bidangAjar;
                    g.status = status;
                    break;
                }
            }
            // TODO: Jalankan UPDATE guru SET ... WHERE id_guru = idGuruSedangDiedit di SQLite
            JOptionPane.showMessageDialog(this,
                    "Perubahan data guru berhasil disimpan.",
                    "Data Diperbarui", JOptionPane.INFORMATION_MESSAGE);
        }

        resetForm();
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_btnSimpanGuruActionPerformed

    private void cmbFilterBidangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterBidangActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbFilterBidangActionPerformed

    private void cmbFilterStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterStatusActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbFilterStatusActionPerformed

    private void txtCariGuruKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariGuruKeyReleased
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_txtCariGuruKeyReleased

    private void btnEditGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditGuruActionPerformed
        int row = tblGuru.getSelectedRow();
        if (row < 0 || row >= daftarTampil.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu guru pada tabel terlebih dahulu.",
                    "Pilih Guru", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GuruItem g = daftarTampil.get(row);
        idGuruSedangDiedit = g.idGuru;
        lblFormTitle.setText("Ubah Data Guru (" + g.npg + ")");
        btnSimpanGuru.setText("Simpan Perubahan");

        txtNpg.setText(g.npg);
        txtNamaLengkap.setText(g.namaLengkap);
        cmbKelamin.setSelectedItem(g.kelamin);
        txtNoTelp.setText(g.noTelp);
        txtEmail.setText(g.email);
        cmbBidangAjar.setSelectedItem(g.bidangAjar);
        cmbStatusGuru.setSelectedItem(g.status);
    }//GEN-LAST:event_btnEditGuruActionPerformed

    private void btnHapusGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusGuruActionPerformed
        int row = tblGuru.getSelectedRow();
        if (row < 0 || row >= daftarTampil.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu guru yang ingin dihapus.",
                    "Pilih Guru", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GuruItem g = daftarTampil.get(row);
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus data guru \"" + g.namaLengkap + "\" (" + g.npg + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            // TODO: Jalankan DELETE FROM guru WHERE id_guru = g.idGuru di SQLite
            daftarGuru.remove(g);
            if (idGuruSedangDiedit != null && idGuruSedangDiedit == g.idGuru) {
                resetForm();
            }
            terapkanFilterDanTampilkan();
        }
    }//GEN-LAST:event_btnHapusGuruActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditGuru;
    private javax.swing.JButton btnHapusGuru;
    private javax.swing.JButton btnRefreshData;
    private javax.swing.JButton btnResetForm;
    private javax.swing.JButton btnSimpanGuru;
    private javax.swing.JComboBox<String> cmbBidangAjar;
    private javax.swing.JComboBox<String> cmbFilterBidang;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JComboBox<String> cmbKelamin;
    private javax.swing.JComboBox<String> cmbStatusGuru;
    private javax.swing.JLabel lblBidangAjar;
    private javax.swing.JLabel lblCariGuru;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFilterBidang;
    private javax.swing.JLabel lblFilterStatus;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKelamin;
    private javax.swing.JLabel lblNamaLengkap;
    private javax.swing.JLabel lblNoTelp;
    private javax.swing.JLabel lblNpg;
    private javax.swing.JLabel lblStatusGuru;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTotalGuruTampil;
    private javax.swing.JPanel panelDaftarGuru;
    private javax.swing.JPanel panelFormGuru;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelIsianDalam;
    private javax.swing.JScrollPane scrollFormIsian;
    private javax.swing.JScrollPane scrollTabelGuru;
    private javax.swing.JTable tblGuru;
    private javax.swing.JTextField txtCariGuru;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtNamaLengkap;
    private javax.swing.JTextField txtNoTelp;
    private javax.swing.JTextField txtNpg;
    // End of variables declaration//GEN-END:variables
}