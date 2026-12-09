package com.kkp.app.guru;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

public class tugasGuru extends javax.swing.JPanel {

    public static class TugasItem {
        public final int idTugas;
        public String judul;
        public String kategori; // "Tugas Harian", "Ujian Evaluasi Tahap", "Praktik Percakapan / Kaiwa"
        public String materi;
        public String angkatan;
        public String tenggat;
        public String instruksi;
        public int jumlahTerkumpul;
        public int totalSiswa;

        public TugasItem(
                int idTugas,
                String judul,
                String kategori,
                String materi,
                String angkatan,
                String tenggat,
                String instruksi,
                int jumlahTerkumpul,
                int totalSiswa) {
            this.idTugas = idTugas;
            this.judul = judul;
            this.kategori = kategori;
            this.materi = materi;
            this.angkatan = angkatan;
            this.tenggat = tenggat;
            this.instruksi = instruksi;
            this.jumlahTerkumpul = jumlahTerkumpul;
            this.totalSiswa = totalSiswa;
        }

        @Override
        public String toString() {
            return "[" + kategori + "] " + judul + " (" + angkatan + ")";
        }
    }

    public static class PenilaianSiswaItem {
        public final int idPengumpulan;
        public final int idTugas;
        public final int idSiswa;
        public final String nis;
        public final String namaSiswa;
        public final String angkatan;
        public String statusPengumpulan; // "Belum Dinilai", "Sudah Dinilai", "Belum Mengumpulkan"
        public String pathLampiran;
        public Double nilai;
        public String catatan;

        public PenilaianSiswaItem(
                int idPengumpulan,
                int idTugas,
                int idSiswa,
                String nis,
                String namaSiswa,
                String angkatan,
                String statusPengumpulan,
                String pathLampiran,
                Double nilai,
                String catatan) {
            this.idPengumpulan = idPengumpulan;
            this.idTugas = idTugas;
            this.idSiswa = idSiswa;
            this.nis = nis;
            this.namaSiswa = namaSiswa;
            this.angkatan = angkatan;
            this.statusPengumpulan = statusPengumpulan;
            this.pathLampiran = pathLampiran;
            this.nilai = nilai;
            this.catatan = catatan;
        }
    }

    private final List<TugasItem> daftarTugas = new ArrayList<>();
    private final List<PenilaianSiswaItem> semuaPenilaian = new ArrayList<>();
    private final List<PenilaianSiswaItem> penilaianTampil = new ArrayList<>();

    private Integer idTugasSedangDiedit = null;
    private boolean sedangMemuatTabel = false;

    public tugasGuru() {
        initComponents();
        aturLebarKolomTabel();
        setupListenerTabelNilai();
        txtTenggatTugas.setText(LocalDate.now().plusDays(7).format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        muatDataContoh();
    }

    private void aturLebarKolomTabel() {
        // Tabel Nilai Siswa
        tblNilaiSiswa.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblNilaiSiswa.getColumnModel().getColumn(1).setPreferredWidth(100);
        tblNilaiSiswa.getColumnModel().getColumn(2).setPreferredWidth(185);
        tblNilaiSiswa.getColumnModel().getColumn(3).setPreferredWidth(95);
        tblNilaiSiswa.getColumnModel().getColumn(4).setPreferredWidth(135);
        tblNilaiSiswa.getColumnModel().getColumn(5).setPreferredWidth(95);
        tblNilaiSiswa.getColumnModel().getColumn(6).setPreferredWidth(190);

        // Tabel Daftar Tugas
        tblDaftarTugas.getColumnModel().getColumn(0).setPreferredWidth(210);
        tblDaftarTugas.getColumnModel().getColumn(1).setPreferredWidth(130);
        tblDaftarTugas.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblDaftarTugas.getColumnModel().getColumn(3).setPreferredWidth(95);
        tblDaftarTugas.getColumnModel().getColumn(4).setPreferredWidth(95);
        tblDaftarTugas.getColumnModel().getColumn(5).setPreferredWidth(85);
    }

    private void setupListenerTabelNilai() {
        tblNilaiSiswa.getModel().addTableModelListener(e -> {
            if (sedangMemuatTabel || e.getType() != TableModelEvent.UPDATE) {
                return;
            }
            int row = e.getFirstRow();
            int col = e.getColumn();
            if (row >= 0 && row < penilaianTampil.size()) {
                PenilaianSiswaItem item = penilaianTampil.get(row);
                if (col == 5) {
                    Object val = tblNilaiSiswa.getValueAt(row, 5);
                    if (val instanceof Number) {
                        double angka = ((Number) val).doubleValue();
                        if (angka < 0.0 || angka > 100.0) {
                            JOptionPane.showMessageDialog(this,
                                    "Nilai harus berada di rentang 0 hingga 100.",
                                    "Validasi Nilai", JOptionPane.WARNING_MESSAGE);
                            sedangMemuatTabel = true;
                            tblNilaiSiswa.setValueAt(item.nilai, row, 5);
                            sedangMemuatTabel = false;
                            return;
                        }
                        item.nilai = angka;
                        item.statusPengumpulan = "Sudah Dinilai";
                        sedangMemuatTabel = true;
                        tblNilaiSiswa.setValueAt(item.statusPengumpulan, row, 4);
                        sedangMemuatTabel = false;
                    }
                } else if (col == 6) {
                    Object val = tblNilaiSiswa.getValueAt(row, 6);
                    item.catatan = (val != null) ? val.toString() : "";
                }
            }
        });
    }

    public void setDaftarMateri(List<String> materiGuru) {
        cmbMateriTugas.removeAllItems();
        if (materiGuru != null) {
            for (String m : materiGuru) {
                cmbMateriTugas.addItem(m);
            }
        }
    }

    public void setDataTugasDanPenilaian(List<TugasItem> listTugas, List<PenilaianSiswaItem> listPenilaian) {
        daftarTugas.clear();
        if (listTugas != null) {
            daftarTugas.addAll(listTugas);
        }

        semuaPenilaian.clear();
        if (listPenilaian != null) {
            semuaPenilaian.addAll(listPenilaian);
        }

        segarkanDaftarTugas();
        segarkanTabelNilai();
    }

    public List<PenilaianSiswaItem> getPenilaianTampil() {
        return penilaianTampil;
    }

    private void muatDataContoh() {
        List<TugasItem> contohTugas = new ArrayList<>();
        contohTugas.add(new TugasItem(
                1,
                "Latihan Partikel & Kata Kerja Bentuk -Te",
                "Tugas Harian",
                "Bunpou & Tata Bahasa (N5)",
                "Angkatan 12",
                "12-12-2026",
                "Kerjakan 20 soal perubahan kata kerja bentuk -Te dan unggah lembar jawaban PDF.",
                4,
                5));
        contohTugas.add(new TugasItem(
                2,
                "Ujian Evaluasi Tahap 2 - Pemahaman N5",
                "Ujian Evaluasi Tahap",
                "Bunpou & Tata Bahasa (N5)",
                "Angkatan 12",
                "18-12-2026",
                "Ujian evaluasi akhir bulan ke-3 untuk menentukan kelayakan lanjut ke materi N4.",
                3,
                5));
        contohTugas.add(new TugasItem(
                3,
                "Terjemahan Teks Bacaan Dokkai Bab 5",
                "Tugas Harian",
                "Dokkai & Kanji (N4)",
                "Angkatan 11",
                "14-12-2026",
                "Terjemahkan wacana bahasa Jepang ke dalam bahasa Indonesia yang baku.",
                2,
                2));

        List<PenilaianSiswaItem> contohNilai = new ArrayList<>();
        contohNilai.add(new PenilaianSiswaItem(11, 1, 101, "LPK-2026-001", "Rizky Pratama", "Angkatan 12", "Belum Dinilai", "jawaban_rizky_bunpou.pdf", null, ""));
        contohNilai.add(new PenilaianSiswaItem(12, 1, 102, "LPK-2026-002", "Nadia Putri Maharani", "Angkatan 12", "Sudah Dinilai", "jawaban_nadia_bunpou.pdf", 92.0, "Sangat baik, penggunaan partikel tepat"));
        contohNilai.add(new PenilaianSiswaItem(13, 1, 103, "LPK-2026-003", "Fajar Nugroho", "Angkatan 12", "Belum Dinilai", "jawaban_fajar_bunpou.pdf", null, ""));
        contohNilai.add(new PenilaianSiswaItem(14, 1, 104, "LPK-2026-004", "Dimas Saputra", "Angkatan 12", "Belum Mengumpulkan", null, null, "Belum unggah berkas"));

        contohNilai.add(new PenilaianSiswaItem(21, 2, 101, "LPK-2026-001", "Rizky Pratama", "Angkatan 12", "Sudah Dinilai", "ujian_n5_rizky.pdf", 62.5, "Perlu remedial pola kalimat lampau"));
        contohNilai.add(new PenilaianSiswaItem(22, 2, 102, "LPK-2026-002", "Nadia Putri Maharani", "Angkatan 12", "Sudah Dinilai", "ujian_n5_nadia.pdf", 94.0, "Lulus evaluasi N5"));

        contohNilai.add(new PenilaianSiswaItem(31, 3, 109, "LPK-2025-019", "Siti Nurhaliza", "Angkatan 11", "Belum Dinilai", "dokkai_siti.pdf", null, ""));

        setDataTugasDanPenilaian(contohTugas, contohNilai);
    }

    private void segarkanDaftarTugas() {
        DefaultTableModel model = (DefaultTableModel) tblDaftarTugas.getModel();
        model.setRowCount(0);

        int indexSebelum = cmbPilihTugasNilai.getSelectedIndex();
        cmbPilihTugasNilai.removeAllItems();

        for (TugasItem t : daftarTugas) {
            model.addRow(new Object[]{
                t.judul,
                t.kategori,
                t.materi,
                t.angkatan,
                t.tenggat,
                t.jumlahTerkumpul + "/" + t.totalSiswa
            });
            cmbPilihTugasNilai.addItem(t.toString());
        }

        if (cmbPilihTugasNilai.getItemCount() > 0) {
            int targetIdx = (indexSebelum >= 0 && indexSebelum < cmbPilihTugasNilai.getItemCount()) ? indexSebelum : 0;
            cmbPilihTugasNilai.setSelectedIndex(targetIdx);
        }
    }

    private void segarkanTabelNilai() {
        int idxTugas = cmbPilihTugasNilai.getSelectedIndex();
        penilaianTampil.clear();

        if (idxTugas >= 0 && idxTugas < daftarTugas.size()) {
            int idTugasAktif = daftarTugas.get(idxTugas).idTugas;
            String filterStatus = (cmbFilterStatusNilai.getSelectedItem() != null)
                    ? cmbFilterStatusNilai.getSelectedItem().toString()
                    : "Semua Status";
            String keyword = txtCariSiswaNilai.getText().trim().toLowerCase();

            for (PenilaianSiswaItem p : semuaPenilaian) {
                if (p.idTugas != idTugasAktif) {
                    continue;
                }
                boolean cocokStatus = "Semua Status".equals(filterStatus)
                        || p.statusPengumpulan.equalsIgnoreCase(filterStatus);
                boolean cocokCari = keyword.isEmpty()
                        || p.namaSiswa.toLowerCase().contains(keyword)
                        || p.nis.toLowerCase().contains(keyword);

                if (cocokStatus && cocokCari) {
                    penilaianTampil.add(p);
                }
            }
        }

        sedangMemuatTabel = true;
        DefaultTableModel model = (DefaultTableModel) tblNilaiSiswa.getModel();
        model.setRowCount(0);

        int no = 1;
        for (PenilaianSiswaItem p : penilaianTampil) {
            model.addRow(new Object[]{
                no++,
                p.nis,
                p.namaSiswa,
                p.angkatan,
                p.statusPengumpulan,
                p.nilai,
                p.catatan
            });
        }
        sedangMemuatTabel = false;
    }

    private void resetFormTugas() {
        idTugasSedangDiedit = null;
        lblFormTitle.setText("Form Tugas / Ujian Baru");
        btnSimpanTugas.setText("Terbitkan Tugas");
        txtJudulTugas.setText("");
        if (cmbJenisTugas.getItemCount() > 0) {
            cmbJenisTugas.setSelectedIndex(0);
        }
        if (cmbMateriTugas.getItemCount() > 0) {
            cmbMateriTugas.setSelectedIndex(0);
        }
        if (cmbAngkatanTugas.getItemCount() > 0) {
            cmbAngkatanTugas.setSelectedIndex(0);
        }
        txtTenggatTugas.setText(LocalDate.now().plusDays(7).format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        txtInstruksiTugas.setText("");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        btnRefreshData = new javax.swing.JButton();
        tabUtamaTugas = new javax.swing.JTabbedPane();
        panelTabPenilaian = new javax.swing.JPanel();
        lblPilihTugasNilai = new javax.swing.JLabel();
        cmbPilihTugasNilai = new javax.swing.JComboBox<>();
        lblFilterStatusNilai = new javax.swing.JLabel();
        cmbFilterStatusNilai = new javax.swing.JComboBox<>();
        lblCariSiswaNilai = new javax.swing.JLabel();
        txtCariSiswaNilai = new javax.swing.JTextField();
        scrollNilaiSiswa = new javax.swing.JScrollPane();
        tblNilaiSiswa = new javax.swing.JTable();
        lblInfoNilai = new javax.swing.JLabel();
        btnLihatLampiran = new javax.swing.JButton();
        btnSimpanNilai = new javax.swing.JButton();
        panelTabBuatTugas = new javax.swing.JPanel();
        panelFormTugas = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        lblJudulTugas = new javax.swing.JLabel();
        txtJudulTugas = new javax.swing.JTextField();
        lblJenisTugas = new javax.swing.JLabel();
        cmbJenisTugas = new javax.swing.JComboBox<>();
        lblMateriTugas = new javax.swing.JLabel();
        cmbMateriTugas = new javax.swing.JComboBox<>();
        lblAngkatanTugas = new javax.swing.JLabel();
        cmbAngkatanTugas = new javax.swing.JComboBox<>();
        lblTenggatTugas = new javax.swing.JLabel();
        txtTenggatTugas = new javax.swing.JTextField();
        lblInstruksiTugas = new javax.swing.JLabel();
        scrollInstruksi = new javax.swing.JScrollPane();
        txtInstruksiTugas = new javax.swing.JTextArea();
        btnResetForm = new javax.swing.JButton();
        btnSimpanTugas = new javax.swing.JButton();
        panelDaftarTugas = new javax.swing.JPanel();
        lblDaftarTugasTitle = new javax.swing.JLabel();
        btnEditTugas = new javax.swing.JButton();
        btnHapusTugas = new javax.swing.JButton();
        scrollDaftarTugas = new javax.swing.JScrollPane();
        tblDaftarTugas = new javax.swing.JTable();

        lblJudul.setText("MANAJEMEN TUGAS & PENILAIAN UJIAN");

        lblSubJudul.setText("Buat tugas baru untuk siswa serta kelola penilaian tugas dan ujian evaluasi");

        btnRefreshData.setText("Muat Ulang Data");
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

        lblPilihTugasNilai.setText("Tugas / Ujian:");

        cmbPilihTugasNilai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbPilihTugasNilaiActionPerformed(evt);
            }
        });

        lblFilterStatusNilai.setText("Status:");

        cmbFilterStatusNilai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Belum Dinilai", "Sudah Dinilai", "Belum Mengumpulkan" }));
        cmbFilterStatusNilai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterStatusNilaiActionPerformed(evt);
            }
        });

        lblCariSiswaNilai.setText("Cari Siswa:");

        txtCariSiswaNilai.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariSiswaNilaiKeyReleased(evt);
            }
        });

        tblNilaiSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "NPS", "Nama Siswa", "Angkatan", "Status Pengumpulan", "Nilai (0-100)", "Catatan Evaluasi"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblNilaiSiswa.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollNilaiSiswa.setViewportView(tblNilaiSiswa);

        lblInfoNilai.setText("Isi angka nilai (0 - 100) langsung pada kolom Nilai lalu klik Simpan Semua Nilai");

        btnLihatLampiran.setText("Lihat Jawaban / File");
        btnLihatLampiran.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLihatLampiranActionPerformed(evt);
            }
        });

        btnSimpanNilai.setText("Simpan Semua Nilai");
        btnSimpanNilai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanNilaiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelTabPenilaianLayout = new javax.swing.GroupLayout(panelTabPenilaian);
        panelTabPenilaian.setLayout(panelTabPenilaianLayout);
        panelTabPenilaianLayout.setHorizontalGroup(
            panelTabPenilaianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabPenilaianLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelTabPenilaianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollNilaiSiswa)
                    .addGroup(panelTabPenilaianLayout.createSequentialGroup()
                        .addComponent(lblPilihTugasNilai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbPilihTugasNilai, 0, 280, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(lblFilterStatusNilai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilterStatusNilai, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblCariSiswaNilai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCariSiswaNilai, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelTabPenilaianLayout.createSequentialGroup()
                        .addComponent(lblInfoNilai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnLihatLampiran)
                        .addGap(8, 8, 8)
                        .addComponent(btnSimpanNilai)))
                .addGap(12, 12, 12))
        );
        panelTabPenilaianLayout.setVerticalGroup(
            panelTabPenilaianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabPenilaianLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelTabPenilaianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPilihTugasNilai)
                    .addComponent(cmbPilihTugasNilai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFilterStatusNilai)
                    .addComponent(cmbFilterStatusNilai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCariSiswaNilai)
                    .addComponent(txtCariSiswaNilai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(scrollNilaiSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 305, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(panelTabPenilaianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanNilai)
                    .addComponent(btnLihatLampiran)
                    .addComponent(lblInfoNilai))
                .addGap(12, 12, 12))
        );

        tabUtamaTugas.addTab("Nilai Tugas & Ujian", panelTabPenilaian);

        lblFormTitle.setText("Form Tugas / Ujian Baru");

        lblJudulTugas.setText("Judul Tugas / Ujian:");

        lblJenisTugas.setText("Kategori:");

        cmbJenisTugas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tugas Harian", "Ujian Evaluasi Tahap", "Praktik Percakapan / Kaiwa" }));

        lblMateriTugas.setText("Materi Ajar:");

        cmbMateriTugas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Bunpou & Tata Bahasa (N5)", "Choukai & Kaiwa (N5)", "Dokkai & Kanji (N4)", "Bunka & Etika Kerja Industri" }));

        lblAngkatanTugas.setText("Target Angkatan:");

        cmbAngkatanTugas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Angkatan 12", "Angkatan 11" }));

        lblTenggatTugas.setText("Tenggat Pengumpulan (dd-MM-yyyy):");

        lblInstruksiTugas.setText("Deskripsi / Instruksi Soal:");

        txtInstruksiTugas.setColumns(20);
        txtInstruksiTugas.setLineWrap(true);
        txtInstruksiTugas.setRows(3);
        txtInstruksiTugas.setWrapStyleWord(true);
        scrollInstruksi.setViewportView(txtInstruksiTugas);

        btnResetForm.setText("Reset");
        btnResetForm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetFormActionPerformed(evt);
            }
        });

        btnSimpanTugas.setText("Terbitkan Tugas");
        btnSimpanTugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanTugasActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelFormTugasLayout = new javax.swing.GroupLayout(panelFormTugas);
        panelFormTugas.setLayout(panelFormTugasLayout);
        panelFormTugasLayout.setHorizontalGroup(
            panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormTugasLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtJudulTugas)
                    .addComponent(cmbJenisTugas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbMateriTugas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbAngkatanTugas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTenggatTugas)
                    .addComponent(scrollInstruksi, javax.swing.GroupLayout.DEFAULT_SIZE, 285, Short.MAX_VALUE)
                    .addGroup(panelFormTugasLayout.createSequentialGroup()
                        .addGroup(panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblFormTitle)
                            .addComponent(lblJudulTugas)
                            .addComponent(lblJenisTugas)
                            .addComponent(lblMateriTugas)
                            .addComponent(lblAngkatanTugas)
                            .addComponent(lblTenggatTugas)
                            .addComponent(lblInstruksiTugas))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFormTugasLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnResetForm)
                        .addGap(8, 8, 8)
                        .addComponent(btnSimpanTugas)))
                .addGap(12, 12, 12))
        );
        panelFormTugasLayout.setVerticalGroup(
            panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormTugasLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblFormTitle)
                .addGap(10, 10, 10)
                .addComponent(lblJudulTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtJudulTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblJenisTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbJenisTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblMateriTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbMateriTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblAngkatanTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbAngkatanTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblTenggatTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTenggatTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblInstruksiTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollInstruksi, javax.swing.GroupLayout.DEFAULT_SIZE, 55, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanTugas)
                    .addComponent(btnResetForm))
                .addGap(8, 8, 8))
        );

        lblDaftarTugasTitle.setText("Daftar Tugas & Ujian yang Diterbitkan");

        btnEditTugas.setText("Ubah Terpilih");
        btnEditTugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditTugasActionPerformed(evt);
            }
        });

        btnHapusTugas.setText("Hapus");
        btnHapusTugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusTugasActionPerformed(evt);
            }
        });

        tblDaftarTugas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Judul Tugas / Ujian", "Kategori", "Materi", "Angkatan", "Tenggat", "Terkumpul"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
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
        tblDaftarTugas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollDaftarTugas.setViewportView(tblDaftarTugas);

        javax.swing.GroupLayout panelDaftarTugasLayout = new javax.swing.GroupLayout(panelDaftarTugas);
        panelDaftarTugas.setLayout(panelDaftarTugasLayout);
        panelDaftarTugasLayout.setHorizontalGroup(
            panelDaftarTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarTugasLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelDaftarTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollDaftarTugas, javax.swing.GroupLayout.DEFAULT_SIZE, 490, Short.MAX_VALUE)
                    .addGroup(panelDaftarTugasLayout.createSequentialGroup()
                        .addComponent(lblDaftarTugasTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEditTugas)
                        .addGap(6, 6, 6)
                        .addComponent(btnHapusTugas)))
                .addGap(8, 8, 8))
        );
        panelDaftarTugasLayout.setVerticalGroup(
            panelDaftarTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarTugasLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelDaftarTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDaftarTugasTitle)
                    .addComponent(btnHapusTugas)
                    .addComponent(btnEditTugas))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollDaftarTugas, javax.swing.GroupLayout.DEFAULT_SIZE, 335, Short.MAX_VALUE)
                .addGap(8, 8, 8))
        );

        javax.swing.GroupLayout panelTabBuatTugasLayout = new javax.swing.GroupLayout(panelTabBuatTugas);
        panelTabBuatTugas.setLayout(panelTabBuatTugasLayout);
        panelTabBuatTugasLayout.setHorizontalGroup(
            panelTabBuatTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabBuatTugasLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(panelFormTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(panelDaftarTugas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        panelTabBuatTugasLayout.setVerticalGroup(
            panelTabBuatTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabBuatTugasLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelTabBuatTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelFormTugas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelDaftarTugas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );

        tabUtamaTugas.addTab("Buat & Kelola Tugas", panelTabBuatTugas);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(tabUtamaTugas)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabUtamaTugas)
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshDataActionPerformed
        // TODO: Query ulang data tugas & pengumpulan nilai siswa dari SQLite berdasarkan id_guru yang login
        segarkanDaftarTugas();
        segarkanTabelNilai();
    }//GEN-LAST:event_btnRefreshDataActionPerformed

    private void cmbPilihTugasNilaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPilihTugasNilaiActionPerformed
        segarkanTabelNilai();
    }//GEN-LAST:event_cmbPilihTugasNilaiActionPerformed

    private void cmbFilterStatusNilaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterStatusNilaiActionPerformed
        segarkanTabelNilai();
    }//GEN-LAST:event_cmbFilterStatusNilaiActionPerformed

    private void txtCariSiswaNilaiKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariSiswaNilaiKeyReleased
        segarkanTabelNilai();
    }//GEN-LAST:event_txtCariSiswaNilaiKeyReleased

    private void btnLihatLampiranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLihatLampiranActionPerformed
        int row = tblNilaiSiswa.getSelectedRow();
        if (row < 0 || row >= penilaianTampil.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu baris siswa pada tabel penilaian terlebih dahulu.",
                    "Pilih Siswa", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PenilaianSiswaItem item = penilaianTampil.get(row);
        if (item.pathLampiran == null || item.pathLampiran.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Siswa " + item.namaSiswa + " belum mengumpulkan file jawaban.",
                    "Lampiran Kosong", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // TODO: Buka file jawaban siswa menggunakan Desktop.getDesktop().open(new File(item.pathLampiran))
        JOptionPane.showMessageDialog(this,
                "Membuka file jawaban siswa:\nSiswa: " + item.namaSiswa + "\nBerkas: " + item.pathLampiran,
                "Pratinjau Lampiran Tugas", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnLihatLampiranActionPerformed

    private void btnSimpanNilaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanNilaiActionPerformed
        if (tblNilaiSiswa.isEditing()) {
            tblNilaiSiswa.getCellEditor().stopCellEditing();
        }

        // TODO: Jalankan UPDATE ke tabel pengumpulan_tugas dan sinkronisasi nilai rata-rata ke tabel nilai_siswa SQLite
        JOptionPane.showMessageDialog(this,
                "Seluruh perubahan nilai tugas & ujian berhasil disimpan ke database.",
                "Nilai Tersimpan", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnSimpanNilaiActionPerformed

    private void btnResetFormActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetFormActionPerformed
        resetFormTugas();
    }//GEN-LAST:event_btnResetFormActionPerformed

    private void btnSimpanTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanTugasActionPerformed
        String judul = txtJudulTugas.getText().trim();
        String kategori = (cmbJenisTugas.getSelectedItem() != null) ? cmbJenisTugas.getSelectedItem().toString() : "";
        String materi = (cmbMateriTugas.getSelectedItem() != null) ? cmbMateriTugas.getSelectedItem().toString() : "";
        String angkatan = (cmbAngkatanTugas.getSelectedItem() != null) ? cmbAngkatanTugas.getSelectedItem().toString() : "";
        String tenggat = txtTenggatTugas.getText().trim();
        String instruksi = txtInstruksiTugas.getText().trim();

        if (judul.isEmpty() || tenggat.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Judul tugas/ujian dan tenggat pengumpulan wajib diisi.",
                    "Validasi Form", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (idTugasSedangDiedit == null) {
            int newId = daftarTugas.size() + 1;
            // TODO: Jalankan INSERT INTO tugas (...) di SQLite
            daftarTugas.add(new TugasItem(newId, judul, kategori, materi, angkatan, tenggat, instruksi, 0, 5));
            JOptionPane.showMessageDialog(this,
                    "Tugas / Ujian baru berhasil diterbitkan untuk " + angkatan + ".",
                    "Tugas Diterbitkan", JOptionPane.INFORMATION_MESSAGE);
        } else {
            for (TugasItem t : daftarTugas) {
                if (t.idTugas == idTugasSedangDiedit) {
                    t.judul = judul;
                    t.kategori = kategori;
                    t.materi = materi;
                    t.angkatan = angkatan;
                    t.tenggat = tenggat;
                    t.instruksi = instruksi;
                    break;
                }
            }
            // TODO: Jalankan UPDATE tugas SET ... WHERE id_tugas = idTugasSedangDiedit di SQLite
            JOptionPane.showMessageDialog(this,
                    "Perubahan tugas / ujian berhasil disimpan.",
                    "Tugas Diperbarui", JOptionPane.INFORMATION_MESSAGE);
        }

        resetFormTugas();
        segarkanDaftarTugas();
    }//GEN-LAST:event_btnSimpanTugasActionPerformed

    private void btnEditTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditTugasActionPerformed
        int row = tblDaftarTugas.getSelectedRow();
        if (row < 0 || row >= daftarTugas.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu tugas dari daftar terlebih dahulu.",
                    "Pilih Tugas", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TugasItem t = daftarTugas.get(row);
        idTugasSedangDiedit = t.idTugas;
        lblFormTitle.setText("Ubah Tugas / Ujian");
        btnSimpanTugas.setText("Simpan Perubahan");

        txtJudulTugas.setText(t.judul);
        cmbJenisTugas.setSelectedItem(t.kategori);
        cmbMateriTugas.setSelectedItem(t.materi);
        cmbAngkatanTugas.setSelectedItem(t.angkatan);
        txtTenggatTugas.setText(t.tenggat);
        txtInstruksiTugas.setText(t.instruksi);
    }//GEN-LAST:event_btnEditTugasActionPerformed

    private void btnHapusTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusTugasActionPerformed
        int row = tblDaftarTugas.getSelectedRow();
        if (row < 0 || row >= daftarTugas.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu tugas yang ingin dihapus.",
                    "Pilih Tugas", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TugasItem t = daftarTugas.get(row);
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus \"" + t.judul + "\" beserta data pengumpulannya?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            // TODO: Jalankan DELETE FROM tugas WHERE id_tugas = t.idTugas di SQLite
            semuaPenilaian.removeIf(p -> p.idTugas == t.idTugas);
            daftarTugas.remove(row);
            if (idTugasSedangDiedit != null && idTugasSedangDiedit == t.idTugas) {
                resetFormTugas();
            }
            segarkanDaftarTugas();
            segarkanTabelNilai();
        }
    }//GEN-LAST:event_btnHapusTugasActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditTugas;
    private javax.swing.JButton btnHapusTugas;
    private javax.swing.JButton btnLihatLampiran;
    private javax.swing.JButton btnRefreshData;
    private javax.swing.JButton btnResetForm;
    private javax.swing.JButton btnSimpanNilai;
    private javax.swing.JButton btnSimpanTugas;
    private javax.swing.JComboBox<String> cmbAngkatanTugas;
    private javax.swing.JComboBox<String> cmbFilterStatusNilai;
    private javax.swing.JComboBox<String> cmbJenisTugas;
    private javax.swing.JComboBox<String> cmbMateriTugas;
    private javax.swing.JComboBox<String> cmbPilihTugasNilai;
    private javax.swing.JLabel lblAngkatanTugas;
    private javax.swing.JLabel lblCariSiswaNilai;
    private javax.swing.JLabel lblDaftarTugasTitle;
    private javax.swing.JLabel lblFilterStatusNilai;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblInfoNilai;
    private javax.swing.JLabel lblInstruksiTugas;
    private javax.swing.JLabel lblJenisTugas;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJudulTugas;
    private javax.swing.JLabel lblMateriTugas;
    private javax.swing.JLabel lblPilihTugasNilai;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTenggatTugas;
    private javax.swing.JPanel panelDaftarTugas;
    private javax.swing.JPanel panelFormTugas;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelTabBuatTugas;
    private javax.swing.JPanel panelTabPenilaian;
    private javax.swing.JScrollPane scrollDaftarTugas;
    private javax.swing.JScrollPane scrollInstruksi;
    private javax.swing.JScrollPane scrollNilaiSiswa;
    private javax.swing.JTabbedPane tabUtamaTugas;
    private javax.swing.JTable tblDaftarTugas;
    private javax.swing.JTable tblNilaiSiswa;
    private javax.swing.JTextField txtCariSiswaNilai;
    private javax.swing.JTextArea txtInstruksiTugas;
    private javax.swing.JTextField txtJudulTugas;
    private javax.swing.JTextField txtTenggatTugas;
    // End of variables declaration//GEN-END:variables
}