package com.kkp.app.guru;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class dashboardGuru extends javax.swing.JPanel {

    public static class JadwalHariIniItem {
        public final String waktu;
        public final String materiAjar;
        public final String tahapKelas;
        public final String ruang;

        public JadwalHariIniItem(String waktu, String materiAjar, String tahapKelas, String ruang) {
            this.waktu = waktu;
            this.materiAjar = materiAjar;
            this.tahapKelas = tahapKelas;
            this.ruang = ruang;
        }
    }

    public static class TugasPendingItem {
        public final int idTugas;
        public final String judulTugas;
        public final String materi;
        public final String tenggat;
        public final int jumlahBelumDinilai;

        public TugasPendingItem(int idTugas, String judulTugas, String materi, String tenggat, int jumlahBelumDinilai) {
            this.idTugas = idTugas;
            this.judulTugas = judulTugas;
            this.materi = materi;
            this.tenggat = tenggat;
            this.jumlahBelumDinilai = jumlahBelumDinilai;
        }
    }

    public static class PeringatanSiswaItem {
        public final int idSiswa;
        public final String namaSiswa;
        public final String angkatan;
        public final String kategoriMasalah; // "Nilai Rendah" atau "Presensi Kurang"
        public final String keterangan;

        public PeringatanSiswaItem(int idSiswa, String namaSiswa, String angkatan, String kategoriMasalah, String keterangan) {
            this.idSiswa = idSiswa;
            this.namaSiswa = namaSiswa;
            this.angkatan = angkatan;
            this.kategoriMasalah = kategoriMasalah;
            this.keterangan = keterangan;
        }
    }

    private final List<JadwalHariIniItem> daftarJadwalHariIni = new ArrayList<>();
    private final List<TugasPendingItem> daftarTugasPending = new ArrayList<>();
    private final List<PeringatanSiswaItem> daftarPeringatanSiswa = new ArrayList<>();

    private Runnable aksiBukaTabPresensi;
    private Runnable aksiBukaTabTugas;

    public dashboardGuru() {
        initComponents();
        setTanggalHariIni();
        muatDataContoh();
    }

    private void setTanggalHariIni() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        lblTanggalHariIni.setText(LocalDate.now().format(fmt));
    }

    public void setAksiNavigasi(Runnable bukaPresensi, Runnable bukaTugas) {
        this.aksiBukaTabPresensi = bukaPresensi;
        this.aksiBukaTabTugas = bukaTugas;
    }

    public void setDataDashboard(
            List<JadwalHariIniItem> jadwalBaru,
            List<TugasPendingItem> tugasBaru,
            List<PeringatanSiswaItem> peringatanBaru) {
        daftarJadwalHariIni.clear();
        if (jadwalBaru != null) {
            daftarJadwalHariIni.addAll(jadwalBaru);
        }

        daftarTugasPending.clear();
        if (tugasBaru != null) {
            daftarTugasPending.addAll(tugasBaru);
        }

        daftarPeringatanSiswa.clear();
        if (peringatanBaru != null) {
            daftarPeringatanSiswa.addAll(peringatanBaru);
        }

        perbaruiTampilan();
    }

    private void muatDataContoh() {
        List<JadwalHariIniItem> jadwal = new ArrayList<>();
        jadwal.add(new JadwalHariIniItem("08:00 - 10:00", "Bunpou & Tata Bahasa Bab 12", "Tahap 2 - N5", "Ruang Kelas A"));
        jadwal.add(new JadwalHariIniItem("13:00 - 15:00", "Choukai & Kaiwa Percakapan Dasar", "Tahap 2 - N5", "Lab Bahasa 1"));

        List<TugasPendingItem> tugas = new ArrayList<>();
        tugas.add(new TugasPendingItem(1, "Latihan Partikel & Kata Kerja Bentuk -Te", "Bunpou N5", "10 Des 2026", 8));
        tugas.add(new TugasPendingItem(2, "Terjemahan Teks Bacaan Dokkai Bab 5", "Dokkai N4", "11 Des 2026", 5));
        tugas.add(new TugasPendingItem(3, "Kuis Kanji Dasar Minggu ke-4", "Kanji N5", "12 Des 2026", 3));

        List<PeringatanSiswaItem> peringatan = new ArrayList<>();
        peringatan.add(new PeringatanSiswaItem(101, "Rizky Pratama", "Angkatan 12", "Nilai Rendah", "Rata-rata nilai N5 di bawah KKM (62.5)"));
        peringatan.add(new PeringatanSiswaItem(104, "Dimas Saputra", "Angkatan 12", "Presensi Kurang", "3x Alpa berturut-turut (Kehadiran 68%)"));
        peringatan.add(new PeringatanSiswaItem(109, "Siti Nurhaliza", "Angkatan 11", "Nilai Rendah", "Remedial Ujian Evaluasi N4 (58.0)"));

        setDataDashboard(jadwal, tugas, peringatan);
    }

    private void perbaruiTampilan() {
        // 1. Update Kartu Ringkasan
        lblValJadwal.setText(daftarJadwalHariIni.size() + " Sesi");

        int totalPengumpulanPending = 0;
        for (TugasPendingItem t : daftarTugasPending) {
            totalPengumpulanPending += t.jumlahBelumDinilai;
        }
        lblValTugas.setText(totalPengumpulanPending + " Pengumpulan (" + daftarTugasPending.size() + " Tugas)");
        lblValPeringatan.setText(daftarPeringatanSiswa.size() + " Siswa");

        // 2. Update Tabel Jadwal Hari Ini
        DefaultTableModel modelJadwal = (DefaultTableModel) tblJadwalHariIni.getModel();
        modelJadwal.setRowCount(0);
        for (JadwalHariIniItem j : daftarJadwalHariIni) {
            modelJadwal.addRow(new Object[]{
                j.waktu,
                j.materiAjar,
                j.tahapKelas,
                j.ruang
            });
        }

        // 3. Update Tabel Tugas Pending
        DefaultTableModel modelTugas = (DefaultTableModel) tblTugasPending.getModel();
        modelTugas.setRowCount(0);
        for (TugasPendingItem t : daftarTugasPending) {
            modelTugas.addRow(new Object[]{
                t.judulTugas,
                t.materi,
                t.tenggat,
                t.jumlahBelumDinilai + " Siswa"
            });
        }

        // 4. Update Tabel Peringatan Siswa (dengan filter)
        perbaruiTabelPeringatan();
    }

    private void perbaruiTabelPeringatan() {
        String filter = (cmbFilterMasalah.getSelectedItem() != null)
                ? cmbFilterMasalah.getSelectedItem().toString()
                : "Semua Masalah";

        DefaultTableModel modelPeringatan = (DefaultTableModel) tblPeringatanSiswa.getModel();
        modelPeringatan.setRowCount(0);

        for (PeringatanSiswaItem p : daftarPeringatanSiswa) {
            if (!"Semua Masalah".equals(filter) && !p.kategoriMasalah.equalsIgnoreCase(filter)) {
                continue;
            }
            modelPeringatan.addRow(new Object[]{
                p.namaSiswa,
                p.angkatan,
                p.kategoriMasalah,
                p.keterangan
            });
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        lblTanggalHariIni = new javax.swing.JLabel();
        btnRefreshDashboard = new javax.swing.JButton();
        panelRingkasan = new javax.swing.JPanel();
        panelCardJadwal = new javax.swing.JPanel();
        lblTitleJadwal = new javax.swing.JLabel();
        lblValJadwal = new javax.swing.JLabel();
        panelCardTugas = new javax.swing.JPanel();
        lblTitleTugas = new javax.swing.JLabel();
        lblValTugas = new javax.swing.JLabel();
        panelCardPeringatan = new javax.swing.JPanel();
        lblTitlePeringatan = new javax.swing.JLabel();
        lblValPeringatan = new javax.swing.JLabel();
        panelJadwalHariIni = new javax.swing.JPanel();
        lblJadwalHariIni = new javax.swing.JLabel();
        btnIsiPresensi = new javax.swing.JButton();
        scrollJadwalHariIni = new javax.swing.JScrollPane();
        tblJadwalHariIni = new javax.swing.JTable();
        panelTugasPending = new javax.swing.JPanel();
        lblTugasPending = new javax.swing.JLabel();
        btnNilaiTugas = new javax.swing.JButton();
        scrollTugasPending = new javax.swing.JScrollPane();
        tblTugasPending = new javax.swing.JTable();
        panelPeringatanSiswa = new javax.swing.JPanel();
        lblPeringatanSiswa = new javax.swing.JLabel();
        cmbFilterMasalah = new javax.swing.JComboBox<>();
        scrollPeringatanSiswa = new javax.swing.JScrollPane();
        tblPeringatanSiswa = new javax.swing.JTable();

        lblJudul.setText("DASHBOARD GURU & PENGAJAR");

        lblSubJudul.setText("Ringkasan jadwal mengajar hari ini, tugas menunggu penilaian, dan pemantauan siswa");

        lblTanggalHariIni.setText("Hari Ini");

        btnRefreshDashboard.setText("Muat Ulang Data");
        btnRefreshDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshDashboardActionPerformed(evt);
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
                .addComponent(lblTanggalHariIni)
                .addGap(12, 12, 12)
                .addComponent(btnRefreshDashboard)
                .addGap(16, 16, 16))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnRefreshDashboard)
                        .addComponent(lblTanggalHariIni))
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubJudul)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblTitleJadwal.setText("Jadwal Mengajar Hari Ini");

        lblValJadwal.setText("0 Sesi");

        javax.swing.GroupLayout panelCardJadwalLayout = new javax.swing.GroupLayout(panelCardJadwal);
        panelCardJadwal.setLayout(panelCardJadwalLayout);
        panelCardJadwalLayout.setHorizontalGroup(
            panelCardJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardJadwalLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleJadwal)
                    .addComponent(lblValJadwal))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardJadwalLayout.setVerticalGroup(
            panelCardJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardJadwalLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitleJadwal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValJadwal)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        lblTitleTugas.setText("Tugas Pending Perlu Penilaian");

        lblValTugas.setText("0 Tugas");

        javax.swing.GroupLayout panelCardTugasLayout = new javax.swing.GroupLayout(panelCardTugas);
        panelCardTugas.setLayout(panelCardTugasLayout);
        panelCardTugasLayout.setHorizontalGroup(
            panelCardTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTugasLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleTugas)
                    .addComponent(lblValTugas))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardTugasLayout.setVerticalGroup(
            panelCardTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTugasLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitleTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValTugas)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        lblTitlePeringatan.setText("Peringatan Siswa Bermasalah");

        lblValPeringatan.setText("0 Siswa");

        javax.swing.GroupLayout panelCardPeringatanLayout = new javax.swing.GroupLayout(panelCardPeringatan);
        panelCardPeringatan.setLayout(panelCardPeringatanLayout);
        panelCardPeringatanLayout.setHorizontalGroup(
            panelCardPeringatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardPeringatanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardPeringatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitlePeringatan)
                    .addComponent(lblValPeringatan))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardPeringatanLayout.setVerticalGroup(
            panelCardPeringatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardPeringatanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitlePeringatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValPeringatan)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelRingkasanLayout = new javax.swing.GroupLayout(panelRingkasan);
        panelRingkasan.setLayout(panelRingkasanLayout);
        panelRingkasanLayout.setHorizontalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(panelCardJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardTugas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardPeringatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        panelRingkasanLayout.setVerticalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelCardJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCardTugas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCardPeringatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        lblJadwalHariIni.setText("Jadwal Mengajar Hari Ini");

        btnIsiPresensi.setText("Buka Presensi Kelas");
        btnIsiPresensi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIsiPresensiActionPerformed(evt);
            }
        });

        tblJadwalHariIni.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Waktu", "Materi Ajar", "Tahap / Kelas", "Ruang"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblJadwalHariIni.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollJadwalHariIni.setViewportView(tblJadwalHariIni);

        javax.swing.GroupLayout panelJadwalHariIniLayout = new javax.swing.GroupLayout(panelJadwalHariIni);
        panelJadwalHariIni.setLayout(panelJadwalHariIniLayout);
        panelJadwalHariIniLayout.setHorizontalGroup(
            panelJadwalHariIniLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelJadwalHariIniLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelJadwalHariIniLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollJadwalHariIni)
                    .addGroup(panelJadwalHariIniLayout.createSequentialGroup()
                        .addComponent(lblJadwalHariIni)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnIsiPresensi)))
                .addGap(12, 12, 12))
        );
        panelJadwalHariIniLayout.setVerticalGroup(
            panelJadwalHariIniLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelJadwalHariIniLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelJadwalHariIniLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJadwalHariIni)
                    .addComponent(btnIsiPresensi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollJadwalHariIni, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        lblTugasPending.setText("Tugas Pending Perlu Penilaian");

        btnNilaiTugas.setText("Nilai Sekarang");
        btnNilaiTugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNilaiTugasActionPerformed(evt);
            }
        });

        tblTugasPending.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Judul Tugas", "Materi", "Tenggat", "Belum Dinilai"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblTugasPending.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollTugasPending.setViewportView(tblTugasPending);

        javax.swing.GroupLayout panelTugasPendingLayout = new javax.swing.GroupLayout(panelTugasPending);
        panelTugasPending.setLayout(panelTugasPendingLayout);
        panelTugasPendingLayout.setHorizontalGroup(
            panelTugasPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTugasPendingLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelTugasPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTugasPending, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                    .addGroup(panelTugasPendingLayout.createSequentialGroup()
                        .addComponent(lblTugasPending)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnNilaiTugas)))
                .addGap(12, 12, 12))
        );
        panelTugasPendingLayout.setVerticalGroup(
            panelTugasPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTugasPendingLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelTugasPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTugasPending)
                    .addComponent(btnNilaiTugas))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollTugasPending, javax.swing.GroupLayout.DEFAULT_SIZE, 155, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        lblPeringatanSiswa.setText("Peringatan Siswa Bermasalah (Nilai / Presensi)");

        cmbFilterMasalah.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Masalah", "Nilai Rendah", "Presensi Kurang" }));
        cmbFilterMasalah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterMasalahActionPerformed(evt);
            }
        });

        tblPeringatanSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nama Siswa", "Angkatan", "Kategori", "Keterangan"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPeringatanSiswa.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollPeringatanSiswa.setViewportView(tblPeringatanSiswa);

        javax.swing.GroupLayout panelPeringatanSiswaLayout = new javax.swing.GroupLayout(panelPeringatanSiswa);
        panelPeringatanSiswa.setLayout(panelPeringatanSiswaLayout);
        panelPeringatanSiswaLayout.setHorizontalGroup(
            panelPeringatanSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPeringatanSiswaLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelPeringatanSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollPeringatanSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                    .addGroup(panelPeringatanSiswaLayout.createSequentialGroup()
                        .addComponent(lblPeringatanSiswa)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cmbFilterMasalah, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );
        panelPeringatanSiswaLayout.setVerticalGroup(
            panelPeringatanSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPeringatanSiswaLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelPeringatanSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPeringatanSiswa)
                    .addComponent(cmbFilterMasalah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollPeringatanSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 155, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelRingkasan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelJadwalHariIni, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panelTugasPending, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(panelPeringatanSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelRingkasan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(panelJadwalHariIni, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelTugasPending, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelPeringatanSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshDashboardActionPerformed
        // TODO: Query ulang jadwal hari ini, tugas pending, dan siswa bermasalah dari SQLite berdasarkan id_guru login
        setTanggalHariIni();
        perbaruiTampilan();
    }//GEN-LAST:event_btnRefreshDashboardActionPerformed

    private void btnIsiPresensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIsiPresensiActionPerformed
        if (aksiBukaTabPresensi != null) {
            aksiBukaTabPresensi.run();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Arahkan ke Tab Presensi untuk mengisi kehadiran siswa.",
                    "Navigasi Presensi", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnIsiPresensiActionPerformed

    private void btnNilaiTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNilaiTugasActionPerformed
        if (aksiBukaTabTugas != null) {
            aksiBukaTabTugas.run();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Arahkan ke Tab Tugas untuk memberikan nilai tugas & ujian siswa.",
                    "Navigasi Penilaian", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnNilaiTugasActionPerformed

    private void cmbFilterMasalahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterMasalahActionPerformed
        perbaruiTabelPeringatan();
    }//GEN-LAST:event_cmbFilterMasalahActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnIsiPresensi;
    private javax.swing.JButton btnNilaiTugas;
    private javax.swing.JButton btnRefreshDashboard;
    private javax.swing.JComboBox<String> cmbFilterMasalah;
    private javax.swing.JLabel lblJadwalHariIni;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblPeringatanSiswa;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTanggalHariIni;
    private javax.swing.JLabel lblTitleJadwal;
    private javax.swing.JLabel lblTitlePeringatan;
    private javax.swing.JLabel lblTitleTugas;
    private javax.swing.JLabel lblTugasPending;
    private javax.swing.JLabel lblValJadwal;
    private javax.swing.JLabel lblValPeringatan;
    private javax.swing.JLabel lblValTugas;
    private javax.swing.JPanel panelCardJadwal;
    private javax.swing.JPanel panelCardPeringatan;
    private javax.swing.JPanel panelCardTugas;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelJadwalHariIni;
    private javax.swing.JPanel panelPeringatanSiswa;
    private javax.swing.JPanel panelRingkasan;
    private javax.swing.JPanel panelTugasPending;
    private javax.swing.JScrollPane scrollJadwalHariIni;
    private javax.swing.JScrollPane scrollPeringatanSiswa;
    private javax.swing.JScrollPane scrollTugasPending;
    private javax.swing.JTable tblJadwalHariIni;
    private javax.swing.JTable tblPeringatanSiswa;
    private javax.swing.JTable tblTugasPending;
    // End of variables declaration//GEN-END:variables
}