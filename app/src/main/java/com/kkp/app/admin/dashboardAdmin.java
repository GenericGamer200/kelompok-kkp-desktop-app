package com.kkp.app.admin;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class dashboardAdmin extends javax.swing.JPanel {

    public static class BayarPendingItem {
        public final String nps; // Nomor Pokok Siswa
        public final String namaSiswa;
        public final String namaTagihan;
        public final double nominal;
        public final String status;

        public BayarPendingItem(String nps, String namaSiswa, String namaTagihan, double nominal, String status) {
            this.nps = nps;
            this.namaSiswa = namaSiswa;
            this.namaTagihan = namaTagihan;
            this.nominal = nominal;
            this.status = status;
        }
    }

    public static class DokumenPendingItem {
        public final String nps; // Nomor Pokok Siswa
        public final String namaSiswa;
        public final String jenisBerkas;
        public final String tanggalUnggah;
        public final String status;

        public DokumenPendingItem(String nps, String namaSiswa, String jenisBerkas, String tanggalUnggah, String status) {
            this.nps = nps;
            this.namaSiswa = namaSiswa;
            this.jenisBerkas = jenisBerkas;
            this.tanggalUnggah = tanggalUnggah;
            this.status = status;
        }
    }

    private Runnable onBukaTabUang;
    private Runnable onBukaTabDokumen;
    private final NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public dashboardAdmin() {
        initComponents();
        aturLebarKolomTabel();
        tampilkanTanggalHariIni();
        muatDataContoh();
    }

    private void tampilkanTanggalHariIni() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        lblTanggalHariIni.setText(LocalDate.now().format(fmt));
    }

    private void aturLebarKolomTabel() {
        tblBayarPending.getColumnModel().getColumn(0).setPreferredWidth(105);
        tblBayarPending.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblBayarPending.getColumnModel().getColumn(2).setPreferredWidth(135);
        tblBayarPending.getColumnModel().getColumn(3).setPreferredWidth(115);
        tblBayarPending.getColumnModel().getColumn(4).setPreferredWidth(95);

        tblDokumenPending.getColumnModel().getColumn(0).setPreferredWidth(105);
        tblDokumenPending.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblDokumenPending.getColumnModel().getColumn(2).setPreferredWidth(135);
        tblDokumenPending.getColumnModel().getColumn(3).setPreferredWidth(95);
        tblDokumenPending.getColumnModel().getColumn(4).setPreferredWidth(115);
    }

    public void setNavigasiCallbacks(Runnable bukaTabUang, Runnable bukaTabDokumen) {
        this.onBukaTabUang = bukaTabUang;
        this.onBukaTabDokumen = bukaTabDokumen;
    }

    public void setStatistikDashboard(int totalSiswaAktif, int totalGuruAktif, int jumlahBayarPending, int jumlahDokumenPending) {
        lblValSiswaAktif.setText(totalSiswaAktif + " Siswa");
        lblValGuruAktif.setText(totalGuruAktif + " Pengajar");
        lblValBayarPending.setText(jumlahBayarPending + " Siswa");
        lblValDokumenPending.setText(jumlahDokumenPending + " Berkas");
    }

    public void setDaftarBayarPending(List<BayarPendingItem> daftar) {
        DefaultTableModel model = (DefaultTableModel) tblBayarPending.getModel();
        model.setRowCount(0);
        if (daftar != null) {
            for (BayarPendingItem item : daftar) {
                model.addRow(new Object[]{
                    item.nps,
                    item.namaSiswa,
                    item.namaTagihan,
                    formatRupiah.format(item.nominal),
                    item.status
                });
            }
        }
    }

    public void setDaftarDokumenPending(List<DokumenPendingItem> daftar) {
        DefaultTableModel model = (DefaultTableModel) tblDokumenPending.getModel();
        model.setRowCount(0);
        if (daftar != null) {
            for (DokumenPendingItem item : daftar) {
                model.addRow(new Object[]{
                    item.nps,
                    item.namaSiswa,
                    item.jenisBerkas,
                    item.tanggalUnggah,
                    item.status
                });
            }
        }
    }

    private void muatDataContoh() {
        List<BayarPendingItem> contohBayar = new ArrayList<>();
        contohBayar.add(new BayarPendingItem("LPK-2026-001", "Rizky Pratama", "Cicilan Pelatihan N5 (2/3)", 1500000, "Pending"));
        contohBayar.add(new BayarPendingItem("LPK-2026-004", "Dimas Saputra", "Daftar Ulang & Modul", 750000, "Pending"));
        contohBayar.add(new BayarPendingItem("LPK-2026-007", "Bagas Ramadhan", "Cicilan Pelatihan N4 (1/3)", 1750000, "Menunggu Midtrans"));

        List<DokumenPendingItem> contohDokumen = new ArrayList<>();
        contohDokumen.add(new DokumenPendingItem("LPK-2026-002", "Nadia Putri Maharani", "KTP & Kartu Keluarga", "09-12-2026", "Menunggu Verifikasi"));
        contohDokumen.add(new DokumenPendingItem("LPK-2026-003", "Fajar Nugroho", "Ijazah Terakhir & SKCK", "09-12-2026", "Menunggu Verifikasi"));
        contohDokumen.add(new DokumenPendingItem("LPK-2026-005", "Aulia Rahma", "Surat Keterangan Sehat", "10-12-2026", "Menunggu Verifikasi"));
        contohDokumen.add(new DokumenPendingItem("LPK-2026-008", "Taufik Hidayat", "Paspor & Foto 4x6", "10-12-2026", "Menunggu Verifikasi"));

        setStatistikDashboard(48, 6, contohBayar.size(), contohDokumen.size());
        setDaftarBayarPending(contohBayar);
        setDaftarDokumenPending(contohDokumen);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        lblTanggalHariIni = new javax.swing.JLabel();
        btnRefreshDashboard = new javax.swing.JButton();
        panelKartuStatistik = new javax.swing.JPanel();
        panelCardSiswaAktif = new javax.swing.JPanel();
        lblTitleSiswaAktif = new javax.swing.JLabel();
        lblValSiswaAktif = new javax.swing.JLabel();
        lblKetSiswaAktif = new javax.swing.JLabel();
        panelCardGuruAktif = new javax.swing.JPanel();
        lblTitleGuruAktif = new javax.swing.JLabel();
        lblValGuruAktif = new javax.swing.JLabel();
        lblKetGuruAktif = new javax.swing.JLabel();
        panelCardBayarPending = new javax.swing.JPanel();
        lblTitleBayarPending = new javax.swing.JLabel();
        lblValBayarPending = new javax.swing.JLabel();
        lblKetBayarPending = new javax.swing.JLabel();
        panelCardDokumenPending = new javax.swing.JPanel();
        lblTitleDokumenPending = new javax.swing.JLabel();
        lblValDokumenPending = new javax.swing.JLabel();
        lblKetDokumenPending = new javax.swing.JLabel();
        panelTengah = new javax.swing.JPanel();
        panelBayarPendingList = new javax.swing.JPanel();
        lblJudulBayarPending = new javax.swing.JLabel();
        btnBukaTabUang = new javax.swing.JButton();
        scrollBayarPending = new javax.swing.JScrollPane();
        tblBayarPending = new javax.swing.JTable();
        panelDokumenPendingList = new javax.swing.JPanel();
        lblJudulDokumenPending = new javax.swing.JLabel();
        btnBukaTabDokumen = new javax.swing.JButton();
        scrollDokumenPending = new javax.swing.JScrollPane();
        tblDokumenPending = new javax.swing.JTable();
        panelAksiLaporan = new javax.swing.JPanel();
        lblJudulLaporan = new javax.swing.JLabel();
        btnLapKeuangan = new javax.swing.JButton();
        btnLapMutu = new javax.swing.JButton();
        btnLapWawancara = new javax.swing.JButton();
        btnLapKeberangkatan = new javax.swing.JButton();

        lblJudul.setText("DASHBOARD ADMINISTRATOR LPK");

        lblSubJudul.setText("Ringkasan operasional siswa aktif, tenaga pengajar, tagihan pending, dan verifikasi berkas");

        lblTanggalHariIni.setText("Kamis, 10 Desember 2026");

        btnRefreshDashboard.setText("Muat Ulang");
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

        lblTitleSiswaAktif.setText("Total Siswa Aktif");

        lblValSiswaAktif.setText("0 Siswa");

        lblKetSiswaAktif.setText("Tahap N5, N4 & Pelatihan Industri");

        javax.swing.GroupLayout panelCardSiswaAktifLayout = new javax.swing.GroupLayout(panelCardSiswaAktif);
        panelCardSiswaAktif.setLayout(panelCardSiswaAktifLayout);
        panelCardSiswaAktifLayout.setHorizontalGroup(
            panelCardSiswaAktifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardSiswaAktifLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelCardSiswaAktifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleSiswaAktif)
                    .addComponent(lblValSiswaAktif)
                    .addComponent(lblKetSiswaAktif))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardSiswaAktifLayout.setVerticalGroup(
            panelCardSiswaAktifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardSiswaAktifLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTitleSiswaAktif)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValSiswaAktif)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblKetSiswaAktif)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblTitleGuruAktif.setText("Guru Aktif");

        lblValGuruAktif.setText("0 Pengajar");

        lblKetGuruAktif.setText("Instruktur Bahasa & Budaya");

        javax.swing.GroupLayout panelCardGuruAktifLayout = new javax.swing.GroupLayout(panelCardGuruAktif);
        panelCardGuruAktif.setLayout(panelCardGuruAktifLayout);
        panelCardGuruAktifLayout.setHorizontalGroup(
            panelCardGuruAktifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardGuruAktifLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelCardGuruAktifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleGuruAktif)
                    .addComponent(lblValGuruAktif)
                    .addComponent(lblKetGuruAktif))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardGuruAktifLayout.setVerticalGroup(
            panelCardGuruAktifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardGuruAktifLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTitleGuruAktif)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValGuruAktif)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblKetGuruAktif)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblTitleBayarPending.setText("Siswa Bayar Pending");

        lblValBayarPending.setText("0 Siswa");

        lblKetBayarPending.setText("Menunggu pelunasan / cicilan");

        javax.swing.GroupLayout panelCardBayarPendingLayout = new javax.swing.GroupLayout(panelCardBayarPending);
        panelCardBayarPending.setLayout(panelCardBayarPendingLayout);
        panelCardBayarPendingLayout.setHorizontalGroup(
            panelCardBayarPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardBayarPendingLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelCardBayarPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleBayarPending)
                    .addComponent(lblValBayarPending)
                    .addComponent(lblKetBayarPending))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardBayarPendingLayout.setVerticalGroup(
            panelCardBayarPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardBayarPendingLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTitleBayarPending)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValBayarPending)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblKetBayarPending)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblTitleDokumenPending.setText("Dokumen Siswa Pending");

        lblValDokumenPending.setText("0 Berkas");

        lblKetDokumenPending.setText("Perlu verifikasi & persetujuan");

        javax.swing.GroupLayout panelCardDokumenPendingLayout = new javax.swing.GroupLayout(panelCardDokumenPending);
        panelCardDokumenPending.setLayout(panelCardDokumenPendingLayout);
        panelCardDokumenPendingLayout.setHorizontalGroup(
            panelCardDokumenPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardDokumenPendingLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelCardDokumenPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleDokumenPending)
                    .addComponent(lblValDokumenPending)
                    .addComponent(lblKetDokumenPending))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardDokumenPendingLayout.setVerticalGroup(
            panelCardDokumenPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardDokumenPendingLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTitleDokumenPending)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValDokumenPending)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblKetDokumenPending)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelKartuStatistikLayout = new javax.swing.GroupLayout(panelKartuStatistik);
        panelKartuStatistik.setLayout(panelKartuStatistikLayout);
        panelKartuStatistikLayout.setHorizontalGroup(
            panelKartuStatistikLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKartuStatistikLayout.createSequentialGroup()
                .addComponent(panelCardSiswaAktif, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardGuruAktif, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardBayarPending, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardDokumenPending, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelKartuStatistikLayout.setVerticalGroup(
            panelKartuStatistikLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelCardSiswaAktif, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelCardGuruAktif, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelCardBayarPending, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelCardDokumenPending, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        lblJudulBayarPending.setText("Antrean Tagihan & Pembayaran Pending");

        btnBukaTabUang.setText("Kelola Keuangan");
        btnBukaTabUang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBukaTabUangActionPerformed(evt);
            }
        });

        tblBayarPending.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NPS", "Nama Siswa", "Tagihan", "Nominal", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblBayarPending.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollBayarPending.setViewportView(tblBayarPending);

        javax.swing.GroupLayout panelBayarPendingListLayout = new javax.swing.GroupLayout(panelBayarPendingList);
        panelBayarPendingList.setLayout(panelBayarPendingListLayout);
        panelBayarPendingListLayout.setHorizontalGroup(
            panelBayarPendingListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBayarPendingListLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelBayarPendingListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollBayarPending, javax.swing.GroupLayout.DEFAULT_SIZE, 415, Short.MAX_VALUE)
                    .addGroup(panelBayarPendingListLayout.createSequentialGroup()
                        .addComponent(lblJudulBayarPending)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnBukaTabUang)))
                .addGap(12, 12, 12))
        );
        panelBayarPendingListLayout.setVerticalGroup(
            panelBayarPendingListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBayarPendingListLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelBayarPendingListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudulBayarPending)
                    .addComponent(btnBukaTabUang))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollBayarPending, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                .addGap(10, 10, 10))
        );

        lblJudulDokumenPending.setText("Antrean Verifikasi Dokumen Siswa");

        btnBukaTabDokumen.setText("Verifikasi Dokumen");
        btnBukaTabDokumen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBukaTabDokumenActionPerformed(evt);
            }
        });

        tblDokumenPending.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NPS", "Nama Siswa", "Jenis Berkas", "Tgl Unggah", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDokumenPending.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollDokumenPending.setViewportView(tblDokumenPending);

        javax.swing.GroupLayout panelDokumenPendingListLayout = new javax.swing.GroupLayout(panelDokumenPendingList);
        panelDokumenPendingList.setLayout(panelDokumenPendingListLayout);
        panelDokumenPendingListLayout.setHorizontalGroup(
            panelDokumenPendingListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDokumenPendingListLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelDokumenPendingListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollDokumenPending, javax.swing.GroupLayout.DEFAULT_SIZE, 415, Short.MAX_VALUE)
                    .addGroup(panelDokumenPendingListLayout.createSequentialGroup()
                        .addComponent(lblJudulDokumenPending)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnBukaTabDokumen)))
                .addGap(12, 12, 12))
        );
        panelDokumenPendingListLayout.setVerticalGroup(
            panelDokumenPendingListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDokumenPendingListLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelDokumenPendingListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudulDokumenPending)
                    .addComponent(btnBukaTabDokumen))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollDokumenPending, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                .addGap(10, 10, 10))
        );

        javax.swing.GroupLayout panelTengahLayout = new javax.swing.GroupLayout(panelTengah);
        panelTengah.setLayout(panelTengahLayout);
        panelTengahLayout.setHorizontalGroup(
            panelTengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTengahLayout.createSequentialGroup()
                .addComponent(panelBayarPendingList, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelDokumenPendingList, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelTengahLayout.setVerticalGroup(
            panelTengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelBayarPendingList, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelDokumenPendingList, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        lblJudulLaporan.setText("Cetak Laporan Admin (PDF):");

        btnLapKeuangan.setText("Pemasukan Bulanan & Tahunan");
        btnLapKeuangan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLapKeuanganActionPerformed(evt);
            }
        });

        btnLapMutu.setText("Evaluasi Mutu LPK & Guru");
        btnLapMutu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLapMutuActionPerformed(evt);
            }
        });

        btnLapWawancara.setText("Kelayakan Wawancara");
        btnLapWawancara.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLapWawancaraActionPerformed(evt);
            }
        });

        btnLapKeberangkatan.setText("Laporan Keberangkatan");
        btnLapKeberangkatan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLapKeberangkatanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelAksiLaporanLayout = new javax.swing.GroupLayout(panelAksiLaporan);
        panelAksiLaporan.setLayout(panelAksiLaporanLayout);
        panelAksiLaporanLayout.setHorizontalGroup(
            panelAksiLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAksiLaporanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblJudulLaporan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnLapKeuangan)
                .addGap(8, 8, 8)
                .addComponent(btnLapMutu)
                .addGap(8, 8, 8)
                .addComponent(btnLapWawancara)
                .addGap(8, 8, 8)
                .addComponent(btnLapKeberangkatan)
                .addGap(12, 12, 12))
        );
        panelAksiLaporanLayout.setVerticalGroup(
            panelAksiLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAksiLaporanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelAksiLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudulLaporan)
                    .addComponent(btnLapKeuangan)
                    .addComponent(btnLapMutu)
                    .addComponent(btnLapWawancara)
                    .addComponent(btnLapKeberangkatan))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelKartuStatistik, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelTengah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelAksiLaporan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelKartuStatistik, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(panelTengah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelAksiLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshDashboardActionPerformed
        // TODO: Query ulang COUNT siswa aktif, guru aktif, tagihan pending, dan dokumen pending dari SQLite
        tampilkanTanggalHariIni();
    }//GEN-LAST:event_btnRefreshDashboardActionPerformed

    private void btnBukaTabUangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBukaTabUangActionPerformed
        if (onBukaTabUang != null) {
            onBukaTabUang.run();
        }
    }//GEN-LAST:event_btnBukaTabUangActionPerformed

    private void btnBukaTabDokumenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBukaTabDokumenActionPerformed
        if (onBukaTabDokumen != null) {
            onBukaTabDokumen.run();
        }
    }//GEN-LAST:event_btnBukaTabDokumenActionPerformed

    private void btnLapKeuanganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLapKeuanganActionPerformed
        // TODO: Generate PDF Laporan Pemasukan Bulanan & Tahunan menggunakan OpenPDF
        JOptionPane.showMessageDialog(this,
                "Mencetak Laporan Pemasukan Bulanan dan Tahunan (PDF).",
                "Laporan Keuangan Admin", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnLapKeuanganActionPerformed

    private void btnLapMutuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLapMutuActionPerformed
        // TODO: Generate PDF Laporan Evaluasi Mutu LPK & Guru menggunakan OpenPDF
        JOptionPane.showMessageDialog(this,
                "Mencetak Laporan Evaluasi Mutu LPK & Guru (PDF).",
                "Laporan Evaluasi Mutu", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnLapMutuActionPerformed

    private void btnLapWawancaraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLapWawancaraActionPerformed
        // TODO: Generate PDF Laporan Kelayakan Wawancara siswa menggunakan OpenPDF
        JOptionPane.showMessageDialog(this,
                "Mencetak Laporan Kelayakan Wawancara Siswa (PDF).",
                "Laporan Kelayakan Wawancara", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnLapWawancaraActionPerformed

    private void btnLapKeberangkatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLapKeberangkatanActionPerformed
        // TODO: Generate PDF Laporan Keberangkatan peserta ke Jepang menggunakan OpenPDF
        JOptionPane.showMessageDialog(this,
                "Mencetak Laporan Keberangkatan Peserta (PDF).",
                "Laporan Keberangkatan", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnLapKeberangkatanActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBukaTabDokumen;
    private javax.swing.JButton btnBukaTabUang;
    private javax.swing.JButton btnLapKeberangkatan;
    private javax.swing.JButton btnLapKeuangan;
    private javax.swing.JButton btnLapMutu;
    private javax.swing.JButton btnLapWawancara;
    private javax.swing.JButton btnRefreshDashboard;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJudulBayarPending;
    private javax.swing.JLabel lblJudulDokumenPending;
    private javax.swing.JLabel lblJudulLaporan;
    private javax.swing.JLabel lblKetBayarPending;
    private javax.swing.JLabel lblKetDokumenPending;
    private javax.swing.JLabel lblKetGuruAktif;
    private javax.swing.JLabel lblKetSiswaAktif;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTanggalHariIni;
    private javax.swing.JLabel lblTitleBayarPending;
    private javax.swing.JLabel lblTitleDokumenPending;
    private javax.swing.JLabel lblTitleGuruAktif;
    private javax.swing.JLabel lblTitleSiswaAktif;
    private javax.swing.JLabel lblValBayarPending;
    private javax.swing.JLabel lblValDokumenPending;
    private javax.swing.JLabel lblValGuruAktif;
    private javax.swing.JLabel lblValSiswaAktif;
    private javax.swing.JPanel panelAksiLaporan;
    private javax.swing.JPanel panelBayarPendingList;
    private javax.swing.JPanel panelCardBayarPending;
    private javax.swing.JPanel panelCardDokumenPending;
    private javax.swing.JPanel panelCardGuruAktif;
    private javax.swing.JPanel panelCardSiswaAktif;
    private javax.swing.JPanel panelDokumenPendingList;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKartuStatistik;
    private javax.swing.JPanel panelTengah;
    private javax.swing.JScrollPane scrollBayarPending;
    private javax.swing.JScrollPane scrollDokumenPending;
    private javax.swing.JTable tblBayarPending;
    private javax.swing.JTable tblDokumenPending;
    // End of variables declaration//GEN-END:variables
}