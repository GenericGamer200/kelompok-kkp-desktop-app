package com.kkp.app.admin;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class siswaAdmin extends javax.swing.JPanel {

    public static class SiswaItem {
        public final int idSiswa;
        public String nps; // Nomor Pokok Siswa
        public String nik;
        public String namaLengkap;
        public String kelamin;
        public String noTelp;
        public String alamat;
        public boolean resident;
        public String angkatan;
        public String tahapBelajar;
        public String sektorIndustri;
        public String status;

        public SiswaItem(
                int idSiswa,
                String nps,
                String nik,
                String namaLengkap,
                String kelamin,
                String noTelp,
                String alamat,
                boolean resident,
                String angkatan,
                String tahapBelajar,
                String sektorIndustri,
                String status) {
            this.idSiswa = idSiswa;
            this.nps = nps;
            this.nik = nik;
            this.namaLengkap = namaLengkap;
            this.kelamin = kelamin;
            this.noTelp = noTelp;
            this.alamat = alamat;
            this.resident = resident;
            this.angkatan = angkatan;
            this.tahapBelajar = tahapBelajar;
            this.sektorIndustri = sektorIndustri;
            this.status = status;
        }
    }

    private final List<SiswaItem> daftarSiswa = new ArrayList<>();
    private final List<SiswaItem> daftarTampil = new ArrayList<>();
    private Integer idSiswaSedangDiedit = null;

    public siswaAdmin() {
        initComponents();
        aturLebarKolomTabel();
        setFormEditEnabled(false);
        muatDataContoh();
    }

    private void aturLebarKolomTabel() {
        tblSiswa.getColumnModel().getColumn(0).setPreferredWidth(35);
        tblSiswa.getColumnModel().getColumn(1).setPreferredWidth(105);
        tblSiswa.getColumnModel().getColumn(2).setPreferredWidth(160);
        tblSiswa.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblSiswa.getColumnModel().getColumn(4).setPreferredWidth(90);
        tblSiswa.getColumnModel().getColumn(5).setPreferredWidth(180);
        tblSiswa.getColumnModel().getColumn(6).setPreferredWidth(150);
        tblSiswa.getColumnModel().getColumn(7).setPreferredWidth(80);
        tblSiswa.getColumnModel().getColumn(8).setPreferredWidth(110);
    }

    private void setFormEditEnabled(boolean aktif) {
        txtNps.setEnabled(aktif);
        txtNik.setEnabled(aktif);
        txtNamaLengkap.setEnabled(aktif);
        cmbKelamin.setEnabled(aktif);
        txtNoTelp.setEnabled(aktif);
        txtAlamat.setEnabled(aktif);
        chkResident.setEnabled(aktif);
        cmbAngkatan.setEnabled(aktif);
        cmbTahapBelajar.setEnabled(aktif);
        cmbSektorIndustri.setEnabled(aktif);
        cmbStatusSiswa.setEnabled(aktif);
        btnBatalEdit.setEnabled(aktif);
        btnSimpanSiswa.setEnabled(aktif);
    }

    public void setDaftarSiswa(List<SiswaItem> dataBaru) {
        daftarSiswa.clear();
        if (dataBaru != null) {
            daftarSiswa.addAll(dataBaru);
        }
        resetForm();
        terapkanFilterDanTampilkan();
    }

    public List<SiswaItem> getDaftarSiswa() {
        return daftarSiswa;
    }

    private void muatDataContoh() {
        List<SiswaItem> contoh = new ArrayList<>();
        contoh.add(new SiswaItem(
                101, "LPK-2026-001", "3174011203030001", "Rizky Pratama",
                "Laki-laki", "081234567801", "Jl. Lenteng Agung Raya No. 12, Jakarta Selatan",
                true, "Angkatan 12", "Tahap 2: Bahasa Jepang N5 (3 Bulan)", "Manufaktur & Pengolahan", "Aktif"));
        contoh.add(new SiswaItem(
                102, "LPK-2026-002", "3174025507030004", "Nadia Putri Maharani",
                "Perempuan", "081234567802", "Jl. Margonda Raya No. 88, Depok",
                false, "Angkatan 12", "Tahap 2: Bahasa Jepang N4 (3 Bulan)", "Kaigo (Perawat Lansia)", "Aktif"));
        contoh.add(new SiswaItem(
                103, "LPK-2026-003", "3275011909020007", "Fajar Nugroho",
                "Laki-laki", "081234567803", "Jl. Ahmad Yani No. 45, Bekasi",
                true, "Angkatan 12", "Tahap 2: Bahasa Jepang N5 (3 Bulan)", "Konstruksi & Pengelasan", "Aktif"));
        contoh.add(new SiswaItem(
                104, "LPK-2026-004", "3175042101040002", "Dimas Saputra",
                "Laki-laki", "081234567804", "Jl. Raya Bogor KM 24, Jakarta Timur",
                true, "Angkatan 12", "Tahap 1: Registrasi & Daftar Ulang", "Pertanian & Peternakan", "Aktif"));
        contoh.add(new SiswaItem(
                109, "LPK-2025-019", "3276026411020003", "Siti Nurhaliza",
                "Perempuan", "081234567809", "Jl. Sawangan Permai Blok B3, Depok",
                false, "Angkatan 11", "Tahap 3: Pelatihan Industri", "Perhotelan & Restoran", "Lulus / Siap Berangkat"));
        setDaftarSiswa(contoh);
    }

    private void terapkanFilterDanTampilkan() {
        String filterAngkatan = (cmbFilterAngkatan.getSelectedItem() != null)
                ? cmbFilterAngkatan.getSelectedItem().toString()
                : "Semua Angkatan";
        String filterStatus = (cmbFilterStatus.getSelectedItem() != null)
                ? cmbFilterStatus.getSelectedItem().toString()
                : "Semua Status";
        String keyword = txtCariSiswa.getText().trim().toLowerCase();

        daftarTampil.clear();
        for (SiswaItem s : daftarSiswa) {
            boolean cocokAngkatan = "Semua Angkatan".equals(filterAngkatan)
                    || s.angkatan.equalsIgnoreCase(filterAngkatan);
            boolean cocokStatus = "Semua Status".equals(filterStatus)
                    || s.status.equalsIgnoreCase(filterStatus);
            boolean cocokCari = keyword.isEmpty()
                    || s.namaLengkap.toLowerCase().contains(keyword)
                    || s.nps.toLowerCase().contains(keyword)
                    || s.nik.toLowerCase().contains(keyword)
                    || s.noTelp.toLowerCase().contains(keyword);

            if (cocokAngkatan && cocokStatus && cocokCari) {
                daftarTampil.add(s);
            }
        }

        DefaultTableModel model = (DefaultTableModel) tblSiswa.getModel();
        model.setRowCount(0);

        int no = 1;
        for (SiswaItem s : daftarTampil) {
            model.addRow(new Object[]{
                no++,
                s.nps,
                s.namaLengkap,
                s.noTelp,
                s.angkatan,
                s.tahapBelajar,
                s.sektorIndustri,
                s.resident ? "Resident" : "Non-Asrama",
                s.status
            });
        }

        lblTotalSiswaTampil.setText("Menampilkan " + daftarTampil.size() + " dari " + daftarSiswa.size() + " peserta");
    }

    private void resetForm() {
        idSiswaSedangDiedit = null;
        lblFormTitle.setText("Edit Data Peserta (Pilih dari tabel)");

        txtNps.setText("");
        txtNik.setText("");
        txtNamaLengkap.setText("");
        if (cmbKelamin.getItemCount() > 0) {
            cmbKelamin.setSelectedIndex(0);
        }
        txtNoTelp.setText("");
        txtAlamat.setText("");
        chkResident.setSelected(false);
        if (cmbAngkatan.getItemCount() > 0) {
            cmbAngkatan.setSelectedIndex(0);
        }
        if (cmbTahapBelajar.getItemCount() > 0) {
            cmbTahapBelajar.setSelectedIndex(0);
        }
        if (cmbSektorIndustri.getItemCount() > 0) {
            cmbSektorIndustri.setSelectedIndex(0);
        }
        if (cmbStatusSiswa.getItemCount() > 0) {
            cmbStatusSiswa.setSelectedIndex(0);
        }

        tblSiswa.clearSelection();
        setFormEditEnabled(false);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        btnRefreshData = new javax.swing.JButton();
        panelFormSiswa = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        scrollFormIsian = new javax.swing.JScrollPane();
        panelIsianDalam = new javax.swing.JPanel();
        lblNps = new javax.swing.JLabel();
        txtNps = new javax.swing.JTextField();
        lblNik = new javax.swing.JLabel();
        txtNik = new javax.swing.JTextField();
        lblNamaLengkap = new javax.swing.JLabel();
        txtNamaLengkap = new javax.swing.JTextField();
        lblKelamin = new javax.swing.JLabel();
        cmbKelamin = new javax.swing.JComboBox<>();
        lblNoTelp = new javax.swing.JLabel();
        txtNoTelp = new javax.swing.JTextField();
        lblAlamat = new javax.swing.JLabel();
        txtAlamat = new javax.swing.JTextField();
        chkResident = new javax.swing.JCheckBox();
        lblAngkatan = new javax.swing.JLabel();
        cmbAngkatan = new javax.swing.JComboBox<>();
        lblTahapBelajar = new javax.swing.JLabel();
        cmbTahapBelajar = new javax.swing.JComboBox<>();
        lblSektorIndustri = new javax.swing.JLabel();
        cmbSektorIndustri = new javax.swing.JComboBox<>();
        lblStatusSiswa = new javax.swing.JLabel();
        cmbStatusSiswa = new javax.swing.JComboBox<>();
        btnBatalEdit = new javax.swing.JButton();
        btnSimpanSiswa = new javax.swing.JButton();
        panelDaftarSiswa = new javax.swing.JPanel();
        lblFilterAngkatan = new javax.swing.JLabel();
        cmbFilterAngkatan = new javax.swing.JComboBox<>();
        lblFilterStatus = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        lblCariSiswa = new javax.swing.JLabel();
        txtCariSiswa = new javax.swing.JTextField();
        scrollTabelSiswa = new javax.swing.JScrollPane();
        tblSiswa = new javax.swing.JTable();
        lblTotalSiswaTampil = new javax.swing.JLabel();
        btnEditSiswa = new javax.swing.JButton();
        btnHapusSiswa = new javax.swing.JButton();

        lblJudul.setText("DATA PESERTA & ANGKATAN LPK");

        lblSubJudul.setText("Lihat, perbarui, dan hapus biodata siswa, angkatan, tahap pelatihan, serta status kepesertaan");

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

        lblFormTitle.setText("Edit Data Peserta (Pilih dari tabel)");

        lblNps.setText("Nomor Pokok Siswa (NPS):");

        lblNik.setText("NIK (16 Digit):");

        lblNamaLengkap.setText("Nama Lengkap:");

        lblKelamin.setText("Jenis Kelamin:");

        cmbKelamin.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Laki-laki", "Perempuan" }));

        lblNoTelp.setText("Nomor Telepon / WA:");

        lblAlamat.setText("Alamat Domisili:");

        chkResident.setText("Peserta Tinggal di Asrama (Resident)");

        lblAngkatan.setText("Angkatan:");

        cmbAngkatan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Angkatan 12", "Angkatan 11", "Angkatan 10" }));

        lblTahapBelajar.setText("Tahap Pelatihan:");

        cmbTahapBelajar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tahap 1: Registrasi & Daftar Ulang", "Tahap 2: Bahasa Jepang N5 (3 Bulan)", "Tahap 2: Bahasa Jepang N4 (3 Bulan)", "Tahap 3: Pelatihan Industri" }));

        lblSektorIndustri.setText("Tujuan Sektor Industri:");

        cmbSektorIndustri.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Manufaktur & Pengolahan", "Kaigo (Perawat Lansia)", "Konstruksi & Pengelasan", "Pertanian & Peternakan", "Perhotelan & Restoran" }));

        lblStatusSiswa.setText("Status Kepesertaan:");

        cmbStatusSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Lulus / Siap Berangkat", "Nonaktif / Mengundurkan Diri" }));

        javax.swing.GroupLayout panelIsianDalamLayout = new javax.swing.GroupLayout(panelIsianDalam);
        panelIsianDalam.setLayout(panelIsianDalamLayout);
        panelIsianDalamLayout.setHorizontalGroup(
            panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIsianDalamLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNps)
                    .addComponent(txtNik)
                    .addComponent(txtNamaLengkap)
                    .addComponent(cmbKelamin, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNoTelp)
                    .addComponent(txtAlamat)
                    .addComponent(cmbAngkatan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbTahapBelajar, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbSektorIndustri, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbStatusSiswa, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelIsianDalamLayout.createSequentialGroup()
                        .addGroup(panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNps)
                            .addComponent(lblNik)
                            .addComponent(lblNamaLengkap)
                            .addComponent(lblKelamin)
                            .addComponent(lblNoTelp)
                            .addComponent(lblAlamat)
                            .addComponent(chkResident)
                            .addComponent(lblAngkatan)
                            .addComponent(lblTahapBelajar)
                            .addComponent(lblSektorIndustri)
                            .addComponent(lblStatusSiswa))
                        .addGap(0, 65, Short.MAX_VALUE)))
                .addGap(8, 8, 8))
        );
        panelIsianDalamLayout.setVerticalGroup(
            panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIsianDalamLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblNps)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNps, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblNik)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNik, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                .addComponent(lblAlamat)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(chkResident)
                .addGap(8, 8, 8)
                .addComponent(lblAngkatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbAngkatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblTahapBelajar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbTahapBelajar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblSektorIndustri)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbSektorIndustri, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblStatusSiswa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbStatusSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        scrollFormIsian.setViewportView(panelIsianDalam);

        btnBatalEdit.setText("Batal Edit");
        btnBatalEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalEditActionPerformed(evt);
            }
        });

        btnSimpanSiswa.setText("Simpan Perubahan");
        btnSimpanSiswa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanSiswaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelFormSiswaLayout = new javax.swing.GroupLayout(panelFormSiswa);
        panelFormSiswa.setLayout(panelFormSiswaLayout);
        panelFormSiswaLayout.setHorizontalGroup(
            panelFormSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormSiswaLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelFormSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollFormIsian, javax.swing.GroupLayout.DEFAULT_SIZE, 315, Short.MAX_VALUE)
                    .addGroup(panelFormSiswaLayout.createSequentialGroup()
                        .addComponent(lblFormTitle)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFormSiswaLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnBatalEdit)
                        .addGap(8, 8, 8)
                        .addComponent(btnSimpanSiswa)))
                .addGap(12, 12, 12))
        );
        panelFormSiswaLayout.setVerticalGroup(
            panelFormSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormSiswaLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblFormTitle)
                .addGap(8, 8, 8)
                .addComponent(scrollFormIsian, javax.swing.GroupLayout.DEFAULT_SIZE, 415, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(panelFormSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanSiswa)
                    .addComponent(btnBatalEdit))
                .addGap(10, 10, 10))
        );

        lblFilterAngkatan.setText("Angkatan:");

        cmbFilterAngkatan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Angkatan", "Angkatan 12", "Angkatan 11", "Angkatan 10" }));
        cmbFilterAngkatan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterAngkatanActionPerformed(evt);
            }
        });

        lblFilterStatus.setText("Status:");

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Aktif", "Lulus / Siap Berangkat", "Nonaktif / Mengundurkan Diri" }));
        cmbFilterStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterStatusActionPerformed(evt);
            }
        });

        lblCariSiswa.setText("Cari:");

        txtCariSiswa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariSiswaKeyReleased(evt);
            }
        });

        tblSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "NPS", "Nama Lengkap", "No. Telp", "Angkatan", "Tahap Pelatihan", "Sektor Industri", "Asrama", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblSiswa.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollTabelSiswa.setViewportView(tblSiswa);

        lblTotalSiswaTampil.setText("Menampilkan 0 peserta");

        btnEditSiswa.setText("Ubah Data Terpilih");
        btnEditSiswa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditSiswaActionPerformed(evt);
            }
        });

        btnHapusSiswa.setText("Hapus");
        btnHapusSiswa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusSiswaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelDaftarSiswaLayout = new javax.swing.GroupLayout(panelDaftarSiswa);
        panelDaftarSiswa.setLayout(panelDaftarSiswaLayout);
        panelDaftarSiswaLayout.setHorizontalGroup(
            panelDaftarSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarSiswaLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelDaftarSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTabelSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 545, Short.MAX_VALUE)
                    .addGroup(panelDaftarSiswaLayout.createSequentialGroup()
                        .addComponent(lblFilterAngkatan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilterAngkatan, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblFilterStatus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblCariSiswa)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCariSiswa))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelDaftarSiswaLayout.createSequentialGroup()
                        .addComponent(lblTotalSiswaTampil)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEditSiswa)
                        .addGap(8, 8, 8)
                        .addComponent(btnHapusSiswa)))
                .addGap(12, 12, 12))
        );
        panelDaftarSiswaLayout.setVerticalGroup(
            panelDaftarSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarSiswaLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelDaftarSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilterAngkatan)
                    .addComponent(cmbFilterAngkatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFilterStatus)
                    .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCariSiswa)
                    .addComponent(txtCariSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(scrollTabelSiswa)
                .addGap(10, 10, 10)
                .addGroup(panelDaftarSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHapusSiswa)
                    .addComponent(btnEditSiswa)
                    .addComponent(lblTotalSiswaTampil))
                .addGap(10, 10, 10))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(panelFormSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(panelDaftarSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelFormSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelDaftarSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshDataActionPerformed
        // TODO: Query ulang data seluruh siswa & angkatan dari SQLite
        resetForm();
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_btnRefreshDataActionPerformed

    private void btnBatalEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalEditActionPerformed
        resetForm();
    }//GEN-LAST:event_btnBatalEditActionPerformed

    private void btnSimpanSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanSiswaActionPerformed
        if (idSiswaSedangDiedit == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih peserta dari tabel terlebih dahulu untuk mengubah data.",
                    "Tidak Ada Peserta Dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nps = txtNps.getText().trim();
        String nik = txtNik.getText().trim();
        String nama = txtNamaLengkap.getText().trim();
        String kelamin = (cmbKelamin.getSelectedItem() != null) ? cmbKelamin.getSelectedItem().toString() : "";
        String noTelp = txtNoTelp.getText().trim();
        String alamat = txtAlamat.getText().trim();
        boolean resident = chkResident.isSelected();
        String angkatan = (cmbAngkatan.getSelectedItem() != null) ? cmbAngkatan.getSelectedItem().toString() : "";
        String tahap = (cmbTahapBelajar.getSelectedItem() != null) ? cmbTahapBelajar.getSelectedItem().toString() : "";
        String sektor = (cmbSektorIndustri.getSelectedItem() != null) ? cmbSektorIndustri.getSelectedItem().toString() : "";
        String status = (cmbStatusSiswa.getSelectedItem() != null) ? cmbStatusSiswa.getSelectedItem().toString() : "";

        if (nps.isEmpty() || nik.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "NPS, NIK, dan Nama Lengkap wajib diisi.",
                    "Validasi Data Siswa", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (SiswaItem s : daftarSiswa) {
            if (s.idSiswa == idSiswaSedangDiedit) {
                s.nps = nps;
                s.nik = nik;
                s.namaLengkap = nama;
                s.kelamin = kelamin;
                s.noTelp = noTelp;
                s.alamat = alamat;
                s.resident = resident;
                s.angkatan = angkatan;
                s.tahapBelajar = tahap;
                s.sektorIndustri = sektor;
                s.status = status;
                break;
            }
        }

        // TODO: Jalankan UPDATE siswa SET ... WHERE id_siswa = idSiswaSedangDiedit di SQLite
        JOptionPane.showMessageDialog(this,
                "Perubahan data peserta berhasil disimpan.",
                "Data Diperbarui", JOptionPane.INFORMATION_MESSAGE);

        resetForm();
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_btnSimpanSiswaActionPerformed

    private void cmbFilterAngkatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterAngkatanActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbFilterAngkatanActionPerformed

    private void cmbFilterStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterStatusActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbFilterStatusActionPerformed

    private void txtCariSiswaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariSiswaKeyReleased
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_txtCariSiswaKeyReleased

    private void btnEditSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditSiswaActionPerformed
        int row = tblSiswa.getSelectedRow();
        if (row < 0 || row >= daftarTampil.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu peserta pada tabel terlebih dahulu.",
                    "Pilih Peserta", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SiswaItem s = daftarTampil.get(row);
        idSiswaSedangDiedit = s.idSiswa;
        lblFormTitle.setText("Edit Data Peserta (" + s.nps + ")");
        setFormEditEnabled(true);

        txtNps.setText(s.nps);
        txtNik.setText(s.nik);
        txtNamaLengkap.setText(s.namaLengkap);
        cmbKelamin.setSelectedItem(s.kelamin);
        txtNoTelp.setText(s.noTelp);
        txtAlamat.setText(s.alamat);
        chkResident.setSelected(s.resident);
        cmbAngkatan.setSelectedItem(s.angkatan);
        cmbTahapBelajar.setSelectedItem(s.tahapBelajar);
        cmbSektorIndustri.setSelectedItem(s.sektorIndustri);
        cmbStatusSiswa.setSelectedItem(s.status);
    }//GEN-LAST:event_btnEditSiswaActionPerformed

    private void btnHapusSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusSiswaActionPerformed
        int row = tblSiswa.getSelectedRow();
        if (row < 0 || row >= daftarTampil.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu peserta yang ingin dihapus.",
                    "Pilih Peserta", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SiswaItem s = daftarTampil.get(row);
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus data peserta \"" + s.namaLengkap + "\" (" + s.nps + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            // TODO: Jalankan DELETE FROM siswa WHERE id_siswa = s.idSiswa di SQLite
            daftarSiswa.remove(s);
            if (idSiswaSedangDiedit != null && idSiswaSedangDiedit == s.idSiswa) {
                resetForm();
            }
            terapkanFilterDanTampilkan();
        }
    }//GEN-LAST:event_btnHapusSiswaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatalEdit;
    private javax.swing.JButton btnEditSiswa;
    private javax.swing.JButton btnHapusSiswa;
    private javax.swing.JButton btnRefreshData;
    private javax.swing.JButton btnSimpanSiswa;
    private javax.swing.JCheckBox chkResident;
    private javax.swing.JComboBox<String> cmbAngkatan;
    private javax.swing.JComboBox<String> cmbFilterAngkatan;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JComboBox<String> cmbKelamin;
    private javax.swing.JComboBox<String> cmbSektorIndustri;
    private javax.swing.JComboBox<String> cmbStatusSiswa;
    private javax.swing.JComboBox<String> cmbTahapBelajar;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblAngkatan;
    private javax.swing.JLabel lblCariSiswa;
    private javax.swing.JLabel lblFilterAngkatan;
    private javax.swing.JLabel lblFilterStatus;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKelamin;
    private javax.swing.JLabel lblNamaLengkap;
    private javax.swing.JLabel lblNik;
    private javax.swing.JLabel lblNoTelp;
    private javax.swing.JLabel lblNps;
    private javax.swing.JLabel lblSektorIndustri;
    private javax.swing.JLabel lblStatusSiswa;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTahapBelajar;
    private javax.swing.JLabel lblTotalSiswaTampil;
    private javax.swing.JPanel panelDaftarSiswa;
    private javax.swing.JPanel panelFormSiswa;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelIsianDalam;
    private javax.swing.JScrollPane scrollFormIsian;
    private javax.swing.JScrollPane scrollTabelSiswa;
    private javax.swing.JTable tblSiswa;
    private javax.swing.JTextField txtAlamat;
    private javax.swing.JTextField txtCariSiswa;
    private javax.swing.JTextField txtNamaLengkap;
    private javax.swing.JTextField txtNik;
    private javax.swing.JTextField txtNoTelp;
    private javax.swing.JTextField txtNps;
    // End of variables declaration//GEN-END:variables
}