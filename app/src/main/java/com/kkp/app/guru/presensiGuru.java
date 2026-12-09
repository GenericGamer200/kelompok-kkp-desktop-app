package com.kkp.app.guru;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class presensiGuru extends javax.swing.JPanel {

    public static class PresensiSiswaItem {
        public final int idSiswa;
        public final String nis;
        public final String namaSiswa;
        public final String angkatan;
        public String statusKehadiran; // "Hadir", "Izin", "Sakit", "Alpa"
        public String catatan;

        public PresensiSiswaItem(int idSiswa, String nis, String namaSiswa, String angkatan, String statusKehadiran, String catatan) {
            this.idSiswa = idSiswa;
            this.nis = nis;
            this.namaSiswa = namaSiswa;
            this.angkatan = angkatan;
            this.statusKehadiran = statusKehadiran;
            this.catatan = catatan;
        }
    }

    private final List<PresensiSiswaItem> daftarPresensi = new ArrayList<>();
    private final List<PresensiSiswaItem> daftarTampil = new ArrayList<>();
    private boolean sedangMemuatTabel = false;

    public presensiGuru() {
        initComponents();
        txtTanggalPertemuan.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        setupEditorKolomStatus();
        setupListenerTabel();
        muatDataContoh();
    }

    private void setupEditorKolomStatus() {
        JComboBox<String> comboStatus = new JComboBox<>(new String[]{"Hadir", "Izin", "Sakit", "Alpa"});
        TableColumn kolomStatus = tblPresensi.getColumnModel().getColumn(4);
        kolomStatus.setCellEditor(new DefaultCellEditor(comboStatus));

        tblPresensi.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblPresensi.getColumnModel().getColumn(1).setPreferredWidth(100);
        tblPresensi.getColumnModel().getColumn(2).setPreferredWidth(210);
        tblPresensi.getColumnModel().getColumn(3).setPreferredWidth(105);
        tblPresensi.getColumnModel().getColumn(4).setPreferredWidth(130);
        tblPresensi.getColumnModel().getColumn(5).setPreferredWidth(210);
    }

    private void setupListenerTabel() {
        tblPresensi.getModel().addTableModelListener(e -> {
            if (sedangMemuatTabel || e.getType() != TableModelEvent.UPDATE) {
                return;
            }
            int row = e.getFirstRow();
            int col = e.getColumn();
            if (row >= 0 && row < daftarTampil.size()) {
                PresensiSiswaItem item = daftarTampil.get(row);
                if (col == 4) {
                    Object val = tblPresensi.getValueAt(row, 4);
                    item.statusKehadiran = (val != null) ? val.toString() : "Hadir";
                    perbaruiRingkasan();
                } else if (col == 5) {
                    Object val = tblPresensi.getValueAt(row, 5);
                    item.catatan = (val != null) ? val.toString() : "";
                }
            }
        });
    }

    public void setDaftarMateri(List<String> materiGuru) {
        cmbMateri.removeAllItems();
        if (materiGuru != null) {
            for (String m : materiGuru) {
                cmbMateri.addItem(m);
            }
        }
    }

    public void setDaftarPresensi(List<PresensiSiswaItem> dataBaru) {
        daftarPresensi.clear();
        if (dataBaru != null) {
            daftarPresensi.addAll(dataBaru);
        }
        terapkanFilterDanTampilkan();
    }

    public List<PresensiSiswaItem> getDaftarPresensi() {
        return daftarPresensi;
    }

    private void muatDataContoh() {
        List<PresensiSiswaItem> contoh = new ArrayList<>();
        contoh.add(new PresensiSiswaItem(101, "LPK-2026-001", "Rizky Pratama", "Angkatan 12", "Hadir", ""));
        contoh.add(new PresensiSiswaItem(102, "LPK-2026-002", "Nadia Putri Maharani", "Angkatan 12", "Hadir", ""));
        contoh.add(new PresensiSiswaItem(103, "LPK-2026-003", "Fajar Nugroho", "Angkatan 12", "Izin", "Surat izin urusan keluarga"));
        contoh.add(new PresensiSiswaItem(104, "LPK-2026-004", "Dimas Saputra", "Angkatan 12", "Alpa", "Tanpa keterangan"));
        contoh.add(new PresensiSiswaItem(105, "LPK-2026-005", "Aulia Rahma", "Angkatan 12", "Sakit", "Surat dokter terlampir"));
        contoh.add(new PresensiSiswaItem(109, "LPK-2025-019", "Siti Nurhaliza", "Angkatan 11", "Hadir", ""));
        setDaftarPresensi(contoh);
    }

    private void terapkanFilterDanTampilkan() {
        String filterAngkatan = (cmbAngkatan.getSelectedItem() != null)
                ? cmbAngkatan.getSelectedItem().toString()
                : "Semua Angkatan";
        String kataKunci = txtCariSiswa.getText().trim().toLowerCase();

        daftarTampil.clear();
        for (PresensiSiswaItem item : daftarPresensi) {
            boolean cocokAngkatan = "Semua Angkatan".equals(filterAngkatan)
                    || item.angkatan.equalsIgnoreCase(filterAngkatan);
            boolean cocokCari = kataKunci.isEmpty()
                    || item.namaSiswa.toLowerCase().contains(kataKunci)
                    || item.nis.toLowerCase().contains(kataKunci);

            if (cocokAngkatan && cocokCari) {
                daftarTampil.add(item);
            }
        }

        sedangMemuatTabel = true;
        DefaultTableModel model = (DefaultTableModel) tblPresensi.getModel();
        model.setRowCount(0);

        int no = 1;
        for (PresensiSiswaItem item : daftarTampil) {
            model.addRow(new Object[]{
                no++,
                item.nis,
                item.namaSiswa,
                item.angkatan,
                item.statusKehadiran,
                item.catatan
            });
        }
        sedangMemuatTabel = false;

        perbaruiRingkasan();
    }

    private void perbaruiRingkasan() {
        int hadir = 0;
        int izin = 0;
        int sakit = 0;
        int alpa = 0;

        for (PresensiSiswaItem item : daftarTampil) {
            if ("Hadir".equalsIgnoreCase(item.statusKehadiran)) {
                hadir++;
            } else if ("Izin".equalsIgnoreCase(item.statusKehadiran)) {
                izin++;
            } else if ("Sakit".equalsIgnoreCase(item.statusKehadiran)) {
                sakit++;
            } else if ("Alpa".equalsIgnoreCase(item.statusKehadiran)) {
                alpa++;
            }
        }

        lblValHadir.setText(hadir + " Siswa");
        lblValIzin.setText(izin + " Siswa");
        lblValSakit.setText(sakit + " Siswa");
        lblValAlpa.setText(alpa + " Siswa");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        btnCetakRekap = new javax.swing.JButton();
        panelFilterSesi = new javax.swing.JPanel();
        lblMateri = new javax.swing.JLabel();
        cmbMateri = new javax.swing.JComboBox<>();
        lblAngkatan = new javax.swing.JLabel();
        cmbAngkatan = new javax.swing.JComboBox<>();
        lblPertemuan = new javax.swing.JLabel();
        cmbPertemuan = new javax.swing.JComboBox<>();
        lblTanggal = new javax.swing.JLabel();
        txtTanggalPertemuan = new javax.swing.JTextField();
        btnMuatPresensi = new javax.swing.JButton();
        panelRingkasan = new javax.swing.JPanel();
        panelCardHadir = new javax.swing.JPanel();
        lblTitleHadir = new javax.swing.JLabel();
        lblValHadir = new javax.swing.JLabel();
        panelCardIzin = new javax.swing.JPanel();
        lblTitleIzin = new javax.swing.JLabel();
        lblValIzin = new javax.swing.JLabel();
        panelCardSakit = new javax.swing.JPanel();
        lblTitleSakit = new javax.swing.JLabel();
        lblValSakit = new javax.swing.JLabel();
        panelCardAlpa = new javax.swing.JPanel();
        lblTitleAlpa = new javax.swing.JLabel();
        lblValAlpa = new javax.swing.JLabel();
        panelTabelPresensi = new javax.swing.JPanel();
        lblDaftarSiswa = new javax.swing.JLabel();
        lblCari = new javax.swing.JLabel();
        txtCariSiswa = new javax.swing.JTextField();
        btnHadirSemua = new javax.swing.JButton();
        scrollPresensi = new javax.swing.JScrollPane();
        tblPresensi = new javax.swing.JTable();
        lblInfoEdit = new javax.swing.JLabel();
        btnSimpanPresensi = new javax.swing.JButton();

        lblJudul.setText("PRESENSI SISWA PER MATERI AJAR");

        lblSubJudul.setText("Kelola kehadiran siswa pada setiap materi dan pertemuan yang diampu");

        btnCetakRekap.setText("Cetak Rekap Presensi (PDF)");
        btnCetakRekap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakRekapActionPerformed(evt);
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
                .addComponent(btnCetakRekap)
                .addGap(16, 16, 16))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnCetakRekap)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubJudul)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblMateri.setText("Materi:");

        cmbMateri.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Bunpou & Tata Bahasa (N5)", "Choukai & Kaiwa (N5)", "Dokkai & Kanji (N4)", "Bunka & Etika Kerja Industri" }));
        cmbMateri.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbMateriActionPerformed(evt);
            }
        });

        lblAngkatan.setText("Angkatan:");

        cmbAngkatan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Angkatan 12", "Angkatan 11", "Semua Angkatan" }));
        cmbAngkatan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAngkatanActionPerformed(evt);
            }
        });

        lblPertemuan.setText("Pertemuan:");

        cmbPertemuan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pertemuan 1", "Pertemuan 2", "Pertemuan 3", "Pertemuan 4", "Pertemuan 5", "Pertemuan 6", "Pertemuan 7", "Pertemuan 8", "Pertemuan 9", "Pertemuan 10", "Pertemuan 11", "Pertemuan 12" }));
        cmbPertemuan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbPertemuanActionPerformed(evt);
            }
        });

        lblTanggal.setText("Tanggal:");

        btnMuatPresensi.setText("Tampilkan");
        btnMuatPresensi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMuatPresensiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelFilterSesiLayout = new javax.swing.GroupLayout(panelFilterSesi);
        panelFilterSesi.setLayout(panelFilterSesiLayout);
        panelFilterSesiLayout.setHorizontalGroup(
            panelFilterSesiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFilterSesiLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblMateri)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbMateri, 0, 220, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(lblAngkatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbAngkatan, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblPertemuan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbPertemuan, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTanggal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTanggalPertemuan, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(btnMuatPresensi)
                .addGap(12, 12, 12))
        );
        panelFilterSesiLayout.setVerticalGroup(
            panelFilterSesiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFilterSesiLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelFilterSesiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMateri)
                    .addComponent(cmbMateri, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAngkatan)
                    .addComponent(cmbAngkatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPertemuan)
                    .addComponent(cmbPertemuan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTanggal)
                    .addComponent(txtTanggalPertemuan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMuatPresensi))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        lblTitleHadir.setText("Hadir");

        lblValHadir.setText("0 Siswa");

        javax.swing.GroupLayout panelCardHadirLayout = new javax.swing.GroupLayout(panelCardHadir);
        panelCardHadir.setLayout(panelCardHadirLayout);
        panelCardHadirLayout.setHorizontalGroup(
            panelCardHadirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardHadirLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardHadirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleHadir)
                    .addComponent(lblValHadir))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardHadirLayout.setVerticalGroup(
            panelCardHadirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardHadirLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblTitleHadir)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValHadir)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        lblTitleIzin.setText("Izin");

        lblValIzin.setText("0 Siswa");

        javax.swing.GroupLayout panelCardIzinLayout = new javax.swing.GroupLayout(panelCardIzin);
        panelCardIzin.setLayout(panelCardIzinLayout);
        panelCardIzinLayout.setHorizontalGroup(
            panelCardIzinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardIzinLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardIzinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleIzin)
                    .addComponent(lblValIzin))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardIzinLayout.setVerticalGroup(
            panelCardIzinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardIzinLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblTitleIzin)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValIzin)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        lblTitleSakit.setText("Sakit");

        lblValSakit.setText("0 Siswa");

        javax.swing.GroupLayout panelCardSakitLayout = new javax.swing.GroupLayout(panelCardSakit);
        panelCardSakit.setLayout(panelCardSakitLayout);
        panelCardSakitLayout.setHorizontalGroup(
            panelCardSakitLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardSakitLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardSakitLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleSakit)
                    .addComponent(lblValSakit))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardSakitLayout.setVerticalGroup(
            panelCardSakitLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardSakitLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblTitleSakit)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValSakit)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        lblTitleAlpa.setText("Alpa");

        lblValAlpa.setText("0 Siswa");

        javax.swing.GroupLayout panelCardAlpaLayout = new javax.swing.GroupLayout(panelCardAlpa);
        panelCardAlpa.setLayout(panelCardAlpaLayout);
        panelCardAlpaLayout.setHorizontalGroup(
            panelCardAlpaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardAlpaLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardAlpaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleAlpa)
                    .addComponent(lblValAlpa))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardAlpaLayout.setVerticalGroup(
            panelCardAlpaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardAlpaLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblTitleAlpa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValAlpa)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelRingkasanLayout = new javax.swing.GroupLayout(panelRingkasan);
        panelRingkasan.setLayout(panelRingkasanLayout);
        panelRingkasanLayout.setHorizontalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(panelCardHadir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardIzin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardSakit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardAlpa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        panelRingkasanLayout.setVerticalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelCardHadir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCardIzin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCardSakit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCardAlpa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(6, Short.MAX_VALUE))
        );

        lblDaftarSiswa.setText("Daftar Kehadiran Siswa");

        lblCari.setText("Cari Siswa:");

        txtCariSiswa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariSiswaKeyReleased(evt);
            }
        });

        btnHadirSemua.setText("Tandai Hadir Semua");
        btnHadirSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHadirSemuaActionPerformed(evt);
            }
        });

        tblPresensi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "ID / NIS", "Nama Lengkap Siswa", "Angkatan", "Status Kehadiran", "Catatan / Keterangan"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPresensi.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollPresensi.setViewportView(tblPresensi);

        lblInfoEdit.setText("Klik kolom Status Kehadiran untuk memilih (Hadir / Izin / Sakit / Alpa)");

        btnSimpanPresensi.setText("Simpan Presensi");
        btnSimpanPresensi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanPresensiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelTabelPresensiLayout = new javax.swing.GroupLayout(panelTabelPresensi);
        panelTabelPresensi.setLayout(panelTabelPresensiLayout);
        panelTabelPresensiLayout.setHorizontalGroup(
            panelTabelPresensiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelPresensiLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelTabelPresensiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollPresensi)
                    .addGroup(panelTabelPresensiLayout.createSequentialGroup()
                        .addComponent(lblDaftarSiswa)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblCari)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCariSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnHadirSemua))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelTabelPresensiLayout.createSequentialGroup()
                        .addComponent(lblInfoEdit)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnSimpanPresensi)))
                .addGap(12, 12, 12))
        );
        panelTabelPresensiLayout.setVerticalGroup(
            panelTabelPresensiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelPresensiLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelTabelPresensiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDaftarSiswa)
                    .addComponent(lblCari)
                    .addComponent(txtCariSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHadirSemua))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollPresensi, javax.swing.GroupLayout.DEFAULT_SIZE, 235, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(panelTabelPresensiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanPresensi)
                    .addComponent(lblInfoEdit))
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
                    .addComponent(panelFilterSesi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelRingkasan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelTabelPresensi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelFilterSesi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(panelRingkasan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(panelTabelPresensi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cmbMateriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMateriActionPerformed
        // TODO: Query daftar siswa & presensi untuk materi terpilih dari SQLite
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbMateriActionPerformed

    private void cmbAngkatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAngkatanActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbAngkatanActionPerformed

    private void cmbPertemuanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPertemuanActionPerformed
        // TODO: Query data presensi berdasarkan pertemuan terpilih di SQLite
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbPertemuanActionPerformed

    private void btnMuatPresensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatPresensiActionPerformed
        // TODO: Muat ulang data presensi dari SQLite sesuai filter Materi, Angkatan, Pertemuan, dan Tanggal
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_btnMuatPresensiActionPerformed

    private void txtCariSiswaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariSiswaKeyReleased
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_txtCariSiswaKeyReleased

    private void btnHadirSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHadirSemuaActionPerformed
        if (tblPresensi.isEditing()) {
            tblPresensi.getCellEditor().stopCellEditing();
        }
        for (PresensiSiswaItem item : daftarTampil) {
            item.statusKehadiran = "Hadir";
        }
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_btnHadirSemuaActionPerformed

    private void btnSimpanPresensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanPresensiActionPerformed
        if (tblPresensi.isEditing()) {
            tblPresensi.getCellEditor().stopCellEditing();
        }
        String materi = (cmbMateri.getSelectedItem() != null) ? cmbMateri.getSelectedItem().toString() : "-";
        String pertemuan = (cmbPertemuan.getSelectedItem() != null) ? cmbPertemuan.getSelectedItem().toString() : "-";
        String tanggal = txtTanggalPertemuan.getText().trim();

        // TODO: Jalankan INSERT OR REPLACE ke tabel presensi SQLite untuk seluruh item di daftarTampil
        JOptionPane.showMessageDialog(this,
                "Presensi berhasil disimpan untuk:\nMateri: " + materi + "\n" + pertemuan + " (" + tanggal + ")",
                "Presensi Tersimpan", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnSimpanPresensiActionPerformed

    private void btnCetakRekapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakRekapActionPerformed
        String materi = (cmbMateri.getSelectedItem() != null) ? cmbMateri.getSelectedItem().toString() : "-";
        // TODO: Generate laporan PDF rekap presensi siswa yang diampu menggunakan OpenPDF
        JOptionPane.showMessageDialog(this,
                "Mencetak Laporan Rekap Presensi Siswa (PDF) untuk materi:\n" + materi,
                "Cetak Laporan Presensi", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnCetakRekapActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCetakRekap;
    private javax.swing.JButton btnHadirSemua;
    private javax.swing.JButton btnMuatPresensi;
    private javax.swing.JButton btnSimpanPresensi;
    private javax.swing.JComboBox<String> cmbAngkatan;
    private javax.swing.JComboBox<String> cmbMateri;
    private javax.swing.JComboBox<String> cmbPertemuan;
    private javax.swing.JLabel lblAngkatan;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblDaftarSiswa;
    private javax.swing.JLabel lblInfoEdit;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblMateri;
    private javax.swing.JLabel lblPertemuan;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTitleAlpa;
    private javax.swing.JLabel lblTitleHadir;
    private javax.swing.JLabel lblTitleIzin;
    private javax.swing.JLabel lblTitleSakit;
    private javax.swing.JLabel lblValAlpa;
    private javax.swing.JLabel lblValHadir;
    private javax.swing.JLabel lblValIzin;
    private javax.swing.JLabel lblValSakit;
    private javax.swing.JPanel panelCardAlpa;
    private javax.swing.JPanel panelCardHadir;
    private javax.swing.JPanel panelCardIzin;
    private javax.swing.JPanel panelCardSakit;
    private javax.swing.JPanel panelFilterSesi;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelRingkasan;
    private javax.swing.JPanel panelTabelPresensi;
    private javax.swing.JScrollPane scrollPresensi;
    private javax.swing.JTable tblPresensi;
    private javax.swing.JTextField txtCariSiswa;
    private javax.swing.JTextField txtTanggalPertemuan;
    // End of variables declaration//GEN-END:variables
}