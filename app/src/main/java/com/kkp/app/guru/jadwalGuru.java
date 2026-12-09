package com.kkp.app.guru;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class jadwalGuru extends javax.swing.JPanel {

    public static class JadwalMengajarItem {
        public final int idJadwal;
        public final String hari;
        public final String jam;
        public final String kodeMateri;
        public final String namaMateri;
        public final String tahapBelajar;
        public final String angkatan;
        public final String ruangKelas;

        public JadwalMengajarItem(
                int idJadwal,
                String hari,
                String jam,
                String kodeMateri,
                String namaMateri,
                String tahapBelajar,
                String angkatan,
                String ruangKelas) {
            this.idJadwal = idJadwal;
            this.hari = hari;
            this.jam = jam;
            this.kodeMateri = kodeMateri;
            this.namaMateri = namaMateri;
            this.tahapBelajar = tahapBelajar;
            this.angkatan = angkatan;
            this.ruangKelas = ruangKelas;
        }
    }

    private final List<JadwalMengajarItem> daftarJadwal = new ArrayList<>();
    private final List<JadwalMengajarItem> daftarTampil = new ArrayList<>();
    private Consumer<JadwalMengajarItem> aksiBukaPresensi;

    public jadwalGuru() {
        initComponents();
        aturLebarKolomTabel();
        muatDataContoh();
    }

    private void aturLebarKolomTabel() {
        tblJadwal.getColumnModel().getColumn(0).setPreferredWidth(85);
        tblJadwal.getColumnModel().getColumn(1).setPreferredWidth(115);
        tblJadwal.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblJadwal.getColumnModel().getColumn(3).setPreferredWidth(230);
        tblJadwal.getColumnModel().getColumn(4).setPreferredWidth(175);
        tblJadwal.getColumnModel().getColumn(5).setPreferredWidth(105);
        tblJadwal.getColumnModel().getColumn(6).setPreferredWidth(120);
    }

    public void setAksiBukaPresensi(Consumer<JadwalMengajarItem> aksi) {
        this.aksiBukaPresensi = aksi;
    }

    public void setDaftarJadwal(List<JadwalMengajarItem> dataBaru) {
        daftarJadwal.clear();
        if (dataBaru != null) {
            daftarJadwal.addAll(dataBaru);
        }
        terapkanFilterDanTampilkan();
    }

    public List<JadwalMengajarItem> getDaftarJadwal() {
        return daftarJadwal;
    }

    public JadwalMengajarItem getJadwalTerpilih() {
        int row = tblJadwal.getSelectedRow();
        if (row < 0 || row >= daftarTampil.size()) {
            return null;
        }
        return daftarTampil.get(row);
    }

    private void muatDataContoh() {
        List<JadwalMengajarItem> contoh = new ArrayList<>();
        contoh.add(new JadwalMengajarItem(1, "Senin", "08:00 - 10:00", "JPN-N5-01", "Bunpou & Tata Bahasa Dasar", "Tahap 2 - N5 (3 Bulan)", "Angkatan 12", "Ruang Kelas A"));
        contoh.add(new JadwalMengajarItem(2, "Senin", "13:00 - 15:00", "JPN-N5-02", "Choukai & Kaiwa Percakapan", "Tahap 2 - N5 (3 Bulan)", "Angkatan 12", "Lab Bahasa 1"));
        contoh.add(new JadwalMengajarItem(3, "Rabu", "08:00 - 10:00", "JPN-N4-01", "Dokkai & Pemahaman Bacaan", "Tahap 2 - N4 (3 Bulan)", "Angkatan 11", "Ruang Kelas B"));
        contoh.add(new JadwalMengajarItem(4, "Kamis", "10:15 - 12:15", "JPN-N4-02", "Kanji & Kosakata Menengah", "Tahap 2 - N4 (3 Bulan)", "Angkatan 11", "Ruang Kelas B"));
        contoh.add(new JadwalMengajarItem(5, "Jumat", "09:00 - 11:00", "IND-01", "Bunka & Etika Kerja Industri Jepang", "Tahap 3 - Pelatihan Industri", "Angkatan 11", "Aula LPK"));
        setDaftarJadwal(contoh);
    }

    private void terapkanFilterDanTampilkan() {
        String filterHari = (cmbFilterHari.getSelectedItem() != null)
                ? cmbFilterHari.getSelectedItem().toString()
                : "Semua Hari";
        String filterTahap = (cmbFilterTahap.getSelectedItem() != null)
                ? cmbFilterTahap.getSelectedItem().toString()
                : "Semua Tahap";
        String filterAngkatan = (cmbFilterAngkatan.getSelectedItem() != null)
                ? cmbFilterAngkatan.getSelectedItem().toString()
                : "Semua Angkatan";
        String kataKunci = txtCariMateri.getText().trim().toLowerCase();

        daftarTampil.clear();
        for (JadwalMengajarItem item : daftarJadwal) {
            boolean cocokHari = "Semua Hari".equals(filterHari)
                    || item.hari.equalsIgnoreCase(filterHari);
            boolean cocokTahap = "Semua Tahap".equals(filterTahap)
                    || item.tahapBelajar.equalsIgnoreCase(filterTahap);
            boolean cocokAngkatan = "Semua Angkatan".equals(filterAngkatan)
                    || item.angkatan.equalsIgnoreCase(filterAngkatan);
            boolean cocokCari = kataKunci.isEmpty()
                    || item.namaMateri.toLowerCase().contains(kataKunci)
                    || item.kodeMateri.toLowerCase().contains(kataKunci)
                    || item.ruangKelas.toLowerCase().contains(kataKunci);

            if (cocokHari && cocokTahap && cocokAngkatan && cocokCari) {
                daftarTampil.add(item);
            }
        }

        DefaultTableModel model = (DefaultTableModel) tblJadwal.getModel();
        model.setRowCount(0);

        for (JadwalMengajarItem item : daftarTampil) {
            model.addRow(new Object[]{
                item.hari,
                item.jam,
                item.kodeMateri,
                item.namaMateri,
                item.tahapBelajar,
                item.angkatan,
                item.ruangKelas
            });
        }

        perbaruiRingkasan();
    }

    private void perbaruiRingkasan() {
        Set<String> materiUnik = new HashSet<>();
        Set<String> angkatanUnik = new HashSet<>();

        for (JadwalMengajarItem item : daftarTampil) {
            materiUnik.add(item.kodeMateri);
            angkatanUnik.add(item.angkatan);
        }

        lblValTotalSesi.setText(daftarTampil.size() + " Sesi");
        lblValMateri.setText(materiUnik.size() + " Materi");
        lblValAngkatan.setText(angkatanUnik.size() + " Angkatan");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        btnRefreshJadwal = new javax.swing.JButton();
        panelFilter = new javax.swing.JPanel();
        lblFilterHari = new javax.swing.JLabel();
        cmbFilterHari = new javax.swing.JComboBox<>();
        lblFilterTahap = new javax.swing.JLabel();
        cmbFilterTahap = new javax.swing.JComboBox<>();
        lblFilterAngkatan = new javax.swing.JLabel();
        cmbFilterAngkatan = new javax.swing.JComboBox<>();
        lblCari = new javax.swing.JLabel();
        txtCariMateri = new javax.swing.JTextField();
        panelRingkasan = new javax.swing.JPanel();
        panelCardTotalSesi = new javax.swing.JPanel();
        lblTitleTotalSesi = new javax.swing.JLabel();
        lblValTotalSesi = new javax.swing.JLabel();
        panelCardMateri = new javax.swing.JPanel();
        lblTitleMateri = new javax.swing.JLabel();
        lblValMateri = new javax.swing.JLabel();
        panelCardAngkatan = new javax.swing.JPanel();
        lblTitleAngkatan = new javax.swing.JLabel();
        lblValAngkatan = new javax.swing.JLabel();
        panelTabelJadwal = new javax.swing.JPanel();
        lblDaftarJadwal = new javax.swing.JLabel();
        btnBukaPresensi = new javax.swing.JButton();
        scrollJadwal = new javax.swing.JScrollPane();
        tblJadwal = new javax.swing.JTable();

        lblJudul.setText("JADWAL MENGAJAR GURU");

        lblSubJudul.setText("Daftar jadwal pengajaran per hari, materi, ruang kelas, dan angkatan siswa");

        btnRefreshJadwal.setText("Muat Ulang Jadwal");
        btnRefreshJadwal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshJadwalActionPerformed(evt);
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
                .addComponent(btnRefreshJadwal)
                .addGap(16, 16, 16))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRefreshJadwal)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubJudul)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblFilterHari.setText("Hari:");

        cmbFilterHari.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Hari", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu" }));
        cmbFilterHari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterHariActionPerformed(evt);
            }
        });

        lblFilterTahap.setText("Tahap Belajar:");

        cmbFilterTahap.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Tahap", "Tahap 2 - N5 (3 Bulan)", "Tahap 2 - N4 (3 Bulan)", "Tahap 3 - Pelatihan Industri" }));
        cmbFilterTahap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterTahapActionPerformed(evt);
            }
        });

        lblFilterAngkatan.setText("Angkatan:");

        cmbFilterAngkatan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Angkatan", "Angkatan 12", "Angkatan 11" }));
        cmbFilterAngkatan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterAngkatanActionPerformed(evt);
            }
        });

        lblCari.setText("Cari:");

        txtCariMateri.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariMateriKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout panelFilterLayout = new javax.swing.GroupLayout(panelFilter);
        panelFilter.setLayout(panelFilterLayout);
        panelFilterLayout.setHorizontalGroup(
            panelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFilterLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblFilterHari)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbFilterHari, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblFilterTahap)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbFilterTahap, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblFilterAngkatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbFilterAngkatan, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblCari)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCariMateri, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        panelFilterLayout.setVerticalGroup(
            panelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFilterLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilterHari)
                    .addComponent(cmbFilterHari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFilterTahap)
                    .addComponent(cmbFilterTahap, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFilterAngkatan)
                    .addComponent(cmbFilterAngkatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCari)
                    .addComponent(txtCariMateri, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        lblTitleTotalSesi.setText("Total Sesi Mengajar / Minggu");

        lblValTotalSesi.setText("0 Sesi");

        javax.swing.GroupLayout panelCardTotalSesiLayout = new javax.swing.GroupLayout(panelCardTotalSesi);
        panelCardTotalSesi.setLayout(panelCardTotalSesiLayout);
        panelCardTotalSesiLayout.setHorizontalGroup(
            panelCardTotalSesiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTotalSesiLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardTotalSesiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleTotalSesi)
                    .addComponent(lblValTotalSesi))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardTotalSesiLayout.setVerticalGroup(
            panelCardTotalSesiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTotalSesiLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblTitleTotalSesi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValTotalSesi)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        lblTitleMateri.setText("Materi Diampu");

        lblValMateri.setText("0 Materi");

        javax.swing.GroupLayout panelCardMateriLayout = new javax.swing.GroupLayout(panelCardMateri);
        panelCardMateri.setLayout(panelCardMateriLayout);
        panelCardMateriLayout.setHorizontalGroup(
            panelCardMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardMateriLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleMateri)
                    .addComponent(lblValMateri))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardMateriLayout.setVerticalGroup(
            panelCardMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardMateriLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblTitleMateri)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValMateri)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        lblTitleAngkatan.setText("Angkatan Aktif Diampu");

        lblValAngkatan.setText("0 Angkatan");

        javax.swing.GroupLayout panelCardAngkatanLayout = new javax.swing.GroupLayout(panelCardAngkatan);
        panelCardAngkatan.setLayout(panelCardAngkatanLayout);
        panelCardAngkatanLayout.setHorizontalGroup(
            panelCardAngkatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardAngkatanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardAngkatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleAngkatan)
                    .addComponent(lblValAngkatan))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardAngkatanLayout.setVerticalGroup(
            panelCardAngkatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardAngkatanLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblTitleAngkatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValAngkatan)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelRingkasanLayout = new javax.swing.GroupLayout(panelRingkasan);
        panelRingkasan.setLayout(panelRingkasanLayout);
        panelRingkasanLayout.setHorizontalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(panelCardTotalSesi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardMateri, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardAngkatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        panelRingkasanLayout.setVerticalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelCardTotalSesi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCardMateri, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCardAngkatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(6, Short.MAX_VALUE))
        );

        lblDaftarJadwal.setText("Daftar Jadwal Pembelajaran");

        btnBukaPresensi.setText("Isi Presensi Sesi Terpilih");
        btnBukaPresensi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBukaPresensiActionPerformed(evt);
            }
        });

        tblJadwal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Hari", "Jam", "Kode Materi", "Materi Pembelajaran", "Tahap Belajar", "Angkatan", "Ruang Kelas"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblJadwal.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollJadwal.setViewportView(tblJadwal);

        javax.swing.GroupLayout panelTabelJadwalLayout = new javax.swing.GroupLayout(panelTabelJadwal);
        panelTabelJadwal.setLayout(panelTabelJadwalLayout);
        panelTabelJadwalLayout.setHorizontalGroup(
            panelTabelJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelJadwalLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelTabelJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollJadwal)
                    .addGroup(panelTabelJadwalLayout.createSequentialGroup()
                        .addComponent(lblDaftarJadwal)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnBukaPresensi)))
                .addGap(12, 12, 12))
        );
        panelTabelJadwalLayout.setVerticalGroup(
            panelTabelJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelJadwalLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelTabelJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDaftarJadwal)
                    .addComponent(btnBukaPresensi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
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
                    .addComponent(panelFilter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelRingkasan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelTabelJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(panelRingkasan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(panelTabelJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshJadwalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshJadwalActionPerformed
        // TODO: Query ulang jadwal mengajar guru dari SQLite berdasarkan id_guru yang login
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_btnRefreshJadwalActionPerformed

    private void cmbFilterHariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterHariActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbFilterHariActionPerformed

    private void cmbFilterTahapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterTahapActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbFilterTahapActionPerformed

    private void cmbFilterAngkatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterAngkatanActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbFilterAngkatanActionPerformed

    private void txtCariMateriKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariMateriKeyReleased
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_txtCariMateriKeyReleased

    private void btnBukaPresensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBukaPresensiActionPerformed
        JadwalMengajarItem terpilih = getJadwalTerpilih();
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu baris jadwal terlebih dahulu.",
                    "Pilih Jadwal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (aksiBukaPresensi != null) {
            aksiBukaPresensi.accept(terpilih);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Membuka presensi untuk materi: " + terpilih.namaMateri + " (" + terpilih.angkatan + ")",
                    "Navigasi Presensi", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnBukaPresensiActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBukaPresensi;
    private javax.swing.JButton btnRefreshJadwal;
    private javax.swing.JComboBox<String> cmbFilterAngkatan;
    private javax.swing.JComboBox<String> cmbFilterHari;
    private javax.swing.JComboBox<String> cmbFilterTahap;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblDaftarJadwal;
    private javax.swing.JLabel lblFilterAngkatan;
    private javax.swing.JLabel lblFilterHari;
    private javax.swing.JLabel lblFilterTahap;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTitleAngkatan;
    private javax.swing.JLabel lblTitleMateri;
    private javax.swing.JLabel lblTitleTotalSesi;
    private javax.swing.JLabel lblValAngkatan;
    private javax.swing.JLabel lblValMateri;
    private javax.swing.JLabel lblValTotalSesi;
    private javax.swing.JPanel panelCardAngkatan;
    private javax.swing.JPanel panelCardMateri;
    private javax.swing.JPanel panelCardTotalSesi;
    private javax.swing.JPanel panelFilter;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelRingkasan;
    private javax.swing.JPanel panelTabelJadwal;
    private javax.swing.JScrollPane scrollJadwal;
    private javax.swing.JTable tblJadwal;
    private javax.swing.JTextField txtCariMateri;
    // End of variables declaration//GEN-END:variables
}