package com.kkp.app.admin;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class keuanganAdmin extends javax.swing.JPanel {

    public static class TagihanItem {
        public final int idTagihan;
        public String kodeTagihan;
        public String npsSiswa;
        public String namaSiswa;
        public String angkatan;
        public String jenisTagihan;
        public String keteranganCicilan;
        public double nominal;
        public String jatuhTempo; // format YYYY-MM-DD
        public String tanggalBayar;
        public String metodeBayar;
        public String status; // "Lunas" atau "Pending"

        public TagihanItem(
                int idTagihan,
                String kodeTagihan,
                String npsSiswa,
                String namaSiswa,
                String angkatan,
                String jenisTagihan,
                String keteranganCicilan,
                double nominal,
                String jatuhTempo,
                String tanggalBayar,
                String metodeBayar,
                String status) {
            this.idTagihan = idTagihan;
            this.kodeTagihan = kodeTagihan;
            this.npsSiswa = npsSiswa;
            this.namaSiswa = namaSiswa;
            this.angkatan = angkatan;
            this.jenisTagihan = jenisTagihan;
            this.keteranganCicilan = keteranganCicilan;
            this.nominal = nominal;
            this.jatuhTempo = jatuhTempo;
            this.tanggalBayar = tanggalBayar;
            this.metodeBayar = metodeBayar;
            this.status = status;
        }
    }

    private final List<TagihanItem> daftarTagihan = new ArrayList<>();
    private final List<TagihanItem> daftarTampil = new ArrayList<>();
    private final NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public keuanganAdmin() {
        initComponents();
        formatRupiah.setMaximumFractionDigits(0);
        aturLebarKolomTabel();
        hitungPreviewCicilan();
        muatDataContoh();
    }

    private void aturLebarKolomTabel() {
        tblTagihan.getColumnModel().getColumn(0).setPreferredWidth(35);
        tblTagihan.getColumnModel().getColumn(1).setPreferredWidth(105);
        tblTagihan.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblTagihan.getColumnModel().getColumn(3).setPreferredWidth(85);
        tblTagihan.getColumnModel().getColumn(4).setPreferredWidth(165);
        tblTagihan.getColumnModel().getColumn(5).setPreferredWidth(115);
        tblTagihan.getColumnModel().getColumn(6).setPreferredWidth(115);
        tblTagihan.getColumnModel().getColumn(7).setPreferredWidth(95);
        tblTagihan.getColumnModel().getColumn(8).setPreferredWidth(85);
    }

    public void setDaftarTagihan(List<TagihanItem> dataBaru) {
        daftarTagihan.clear();
        if (dataBaru != null) {
            daftarTagihan.addAll(dataBaru);
        }
        perbaruiRingkasanKeuangan();
        terapkanFilterDanTampilkan();
    }

    public List<TagihanItem> getDaftarTagihan() {
        return daftarTagihan;
    }

    private void muatDataContoh() {
        List<TagihanItem> contoh = new ArrayList<>();
        contoh.add(new TagihanItem(
                301, "INV-2026-001", "LPK-2026-001", "Rizky Pratama", "Angkatan 12",
                "Biaya Pendidikan & Pelatihan", "Cicilan 1 dari 3", 2500000,
                "2026-12-10", "2026-12-03", "Midtrans QRIS", "Lunas"));
        contoh.add(new TagihanItem(
                302, "INV-2026-002", "LPK-2026-001", "Rizky Pratama", "Angkatan 12",
                "Biaya Pendidikan & Pelatihan", "Cicilan 2 dari 3", 2500000,
                "2027-01-10", "-", "-", "Pending"));
        contoh.add(new TagihanItem(
                303, "INV-2026-003", "LPK-2026-002", "Nadia Putri Maharani", "Angkatan 12",
                "Biaya Pendidikan & Pelatihan", "Lunas Penuh (1x)", 7500000,
                "2026-12-10", "2026-12-01", "Midtrans VA BCA", "Lunas"));
        contoh.add(new TagihanItem(
                304, "INV-2026-004", "LPK-2026-003", "Fajar Nugroho", "Angkatan 12",
                "Registrasi & Daftar Ulang", "Termasuk Asrama (Resident)", 2350000,
                "2026-12-15", "-", "-", "Pending"));
        contoh.add(new TagihanItem(
                305, "INV-2026-005", "LPK-2026-004", "Dimas Saputra", "Angkatan 12",
                "Registrasi & Daftar Ulang", "Lunas Penuh (1x)", 1500000,
                "2026-11-25", "2026-11-22", "Tunai / Admin", "Lunas"));
        contoh.add(new TagihanItem(
                306, "INV-2026-006", "LPK-2025-019", "Siti Nurhaliza", "Angkatan 11",
                "Biaya Pemberangkatan & Visa", "Cicilan 2 dari 2", 3000000,
                "2026-12-08", "-", "-", "Pending"));

        setDaftarTagihan(contoh);
    }

    private void perbaruiRingkasanKeuangan() {
        String bulanIni = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String tahunIni = String.valueOf(LocalDate.now().getYear());

        double pemasukanBulanIni = 0;
        double pemasukanTahunIni = 0;
        double totalPending = 0;
        int jumlahLunas = 0;
        int jumlahPending = 0;

        for (TagihanItem t : daftarTagihan) {
            if ("Lunas".equalsIgnoreCase(t.status)) {
                jumlahLunas++;
                if (t.tanggalBayar != null && t.tanggalBayar.startsWith(bulanIni)) {
                    pemasukanBulanIni += t.nominal;
                }
                if (t.tanggalBayar != null && t.tanggalBayar.startsWith(tahunIni)) {
                    pemasukanTahunIni += t.nominal;
                }
            } else {
                jumlahPending++;
                totalPending += t.nominal;
            }
        }

        lblNilaiPemasukanBulanan.setText(formatRupiah.format(pemasukanBulanIni));
        lblNilaiPemasukanTahunan.setText(formatRupiah.format(pemasukanTahunIni));
        lblNilaiTotalPending.setText(formatRupiah.format(totalPending) + " (" + jumlahPending + " tagihan)");
        lblNilaiTotalLunas.setText(jumlahLunas + " Transaksi Lunas");
    }

    private void hitungPreviewCicilan() {
        try {
            String rawNominal = txtTotalNominal.getText().replaceAll("[^0-9]", "");
            if (rawNominal.isEmpty()) {
                lblPreviewCicilan.setText("Estimasi per bulan: Rp 0");
                return;
            }
            double total = Double.parseDouble(rawNominal);
            int tenor = Integer.parseInt(cmbTenorCicilan.getSelectedItem().toString().split(" ")[0]);
            double perBulan = total / tenor;
            lblPreviewCicilan.setText("Estimasi per bulan: " + formatRupiah.format(perBulan) + " (" + tenor + "x)");
        } catch (NumberFormatException ex) {
            lblPreviewCicilan.setText("Estimasi per bulan: Rp 0");
        }
    }

    private void terapkanFilterDanTampilkan() {
        String filterStatus = (cmbFilterStatus.getSelectedItem() != null)
                ? cmbFilterStatus.getSelectedItem().toString()
                : "Semua Status";
        String filterBulan = (cmbFilterBulan.getSelectedItem() != null)
                ? cmbFilterBulan.getSelectedItem().toString()
                : "Semua Bulan";
        String keyword = txtCariTagihan.getText().trim().toLowerCase();

        String kodeBulan = konversiNamaBulanKeAngka(filterBulan);

        daftarTampil.clear();
        for (TagihanItem t : daftarTagihan) {
            boolean cocokStatus = "Semua Status".equals(filterStatus)
                    || t.status.equalsIgnoreCase(filterStatus);
            boolean cocokBulan = "Semua Bulan".equals(filterBulan)
                    || (t.jatuhTempo != null && t.jatuhTempo.length() >= 7
                    && t.jatuhTempo.substring(5, 7).equals(kodeBulan));
            boolean cocokCari = keyword.isEmpty()
                    || t.namaSiswa.toLowerCase().contains(keyword)
                    || t.npsSiswa.toLowerCase().contains(keyword)
                    || t.kodeTagihan.toLowerCase().contains(keyword)
                    || t.jenisTagihan.toLowerCase().contains(keyword);

            if (cocokStatus && cocokBulan && cocokCari) {
                daftarTampil.add(t);
            }
        }

        DefaultTableModel model = (DefaultTableModel) tblTagihan.getModel();
        model.setRowCount(0);

        int no = 1;
        for (TagihanItem t : daftarTampil) {
            model.addRow(new Object[]{
                no++,
                t.kodeTagihan,
                t.namaSiswa + " (" + t.npsSiswa + ")",
                t.angkatan,
                t.jenisTagihan,
                t.keteranganCicilan,
                formatRupiah.format(t.nominal),
                t.jatuhTempo,
                t.status
            });
        }

        lblTotalTagihanTampil.setText("Menampilkan " + daftarTampil.size() + " dari " + daftarTagihan.size() + " tagihan");
    }

    private String konversiNamaBulanKeAngka(String namaBulan) {
        switch (namaBulan) {
            case "Januari": return "01";
            case "Februari": return "02";
            case "Maret": return "03";
            case "April": return "04";
            case "Mei": return "05";
            case "Juni": return "06";
            case "Juli": return "07";
            case "Agustus": return "08";
            case "September": return "09";
            case "Oktober": return "10";
            case "November": return "11";
            case "Desember": return "12";
            default: return "";
        }
    }

    private void resetFormTagihan() {
        if (cmbTargetSiswa.getItemCount() > 0) {
            cmbTargetSiswa.setSelectedIndex(0);
        }
        if (cmbJenisTagihan.getItemCount() > 0) {
            cmbJenisTagihan.setSelectedIndex(0);
        }
        txtTotalNominal.setText("");
        if (cmbTenorCicilan.getItemCount() > 0) {
            cmbTenorCicilan.setSelectedIndex(0);
        }
        txtJatuhTempoAwal.setText(LocalDate.now().plusDays(14).toString());
        txtCatatanTagihan.setText("");
        hitungPreviewCicilan();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        btnCetakLaporanBulanan = new javax.swing.JButton();
        btnCetakLaporanTahunan = new javax.swing.JButton();
        btnRefreshData = new javax.swing.JButton();
        panelRingkasan = new javax.swing.JPanel();
        cardPemasukanBulanan = new javax.swing.JPanel();
        lblTitlePemasukanBulanan = new javax.swing.JLabel();
        lblNilaiPemasukanBulanan = new javax.swing.JLabel();
        cardPemasukanTahunan = new javax.swing.JPanel();
        lblTitlePemasukanTahunan = new javax.swing.JLabel();
        lblNilaiPemasukanTahunan = new javax.swing.JLabel();
        cardTotalPending = new javax.swing.JPanel();
        lblTitleTotalPending = new javax.swing.JLabel();
        lblNilaiTotalPending = new javax.swing.JLabel();
        cardTotalLunas = new javax.swing.JPanel();
        lblTitleTotalLunas = new javax.swing.JLabel();
        lblNilaiTotalLunas = new javax.swing.JLabel();
        panelFormTagihan = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        scrollFormIsian = new javax.swing.JScrollPane();
        panelIsianDalam = new javax.swing.JPanel();
        lblTargetSiswa = new javax.swing.JLabel();
        cmbTargetSiswa = new javax.swing.JComboBox<>();
        lblJenisTagihan = new javax.swing.JLabel();
        cmbJenisTagihan = new javax.swing.JComboBox<>();
        lblTotalNominal = new javax.swing.JLabel();
        txtTotalNominal = new javax.swing.JTextField();
        lblTenorCicilan = new javax.swing.JLabel();
        cmbTenorCicilan = new javax.swing.JComboBox<>();
        lblPreviewCicilan = new javax.swing.JLabel();
        lblJatuhTempoAwal = new javax.swing.JLabel();
        txtJatuhTempoAwal = new javax.swing.JTextField();
        lblCatatanTagihan = new javax.swing.JLabel();
        txtCatatanTagihan = new javax.swing.JTextField();
        btnResetForm = new javax.swing.JButton();
        btnBuatTagihan = new javax.swing.JButton();
        panelDaftarTagihan = new javax.swing.JPanel();
        lblFilterStatus = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        lblFilterBulan = new javax.swing.JLabel();
        cmbFilterBulan = new javax.swing.JComboBox<>();
        lblCariTagihan = new javax.swing.JLabel();
        txtCariTagihan = new javax.swing.JTextField();
        scrollTabelTagihan = new javax.swing.JScrollPane();
        tblTagihan = new javax.swing.JTable();
        lblTotalTagihanTampil = new javax.swing.JLabel();
        btnTandaiLunas = new javax.swing.JButton();
        btnHapusTagihan = new javax.swing.JButton();

        lblJudul.setText("MANAJEMEN KEUANGAN & TAGIHAN PESERTA");

        lblSubJudul.setText("Pantau status lunas/pending siswa, pemasukan bulanan, pembuatan tagihan cicilan, dan cetak laporan PDF");

        btnCetakLaporanBulanan.setText("Cetak Laporan Bulanan");
        btnCetakLaporanBulanan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakLaporanBulananActionPerformed(evt);
            }
        });

        btnCetakLaporanTahunan.setText("Cetak Laporan Tahunan");
        btnCetakLaporanTahunan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakLaporanTahunanActionPerformed(evt);
            }
        });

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
                .addComponent(btnCetakLaporanBulanan)
                .addGap(8, 8, 8)
                .addComponent(btnCetakLaporanTahunan)
                .addGap(8, 8, 8)
                .addComponent(btnRefreshData)
                .addGap(16, 16, 16))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnRefreshData)
                        .addComponent(btnCetakLaporanTahunan)
                        .addComponent(btnCetakLaporanBulanan))
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubJudul)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        panelRingkasan.setLayout(new java.awt.GridLayout(1, 4, 12, 0));

        lblTitlePemasukanBulanan.setText("Pemasukan Bulan Ini");

        lblNilaiPemasukanBulanan.setText("Rp 0");

        javax.swing.GroupLayout cardPemasukanBulananLayout = new javax.swing.GroupLayout(cardPemasukanBulanan);
        cardPemasukanBulanan.setLayout(cardPemasukanBulananLayout);
        cardPemasukanBulananLayout.setHorizontalGroup(
            cardPemasukanBulananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPemasukanBulananLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(cardPemasukanBulananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitlePemasukanBulanan)
                    .addComponent(lblNilaiPemasukanBulanan))
                .addContainerGap(78, Short.MAX_VALUE))
        );
        cardPemasukanBulananLayout.setVerticalGroup(
            cardPemasukanBulananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPemasukanBulananLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitlePemasukanBulanan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNilaiPemasukanBulanan)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        panelRingkasan.add(cardPemasukanBulanan);

        lblTitlePemasukanTahunan.setText("Pemasukan Tahun Ini");

        lblNilaiPemasukanTahunan.setText("Rp 0");

        javax.swing.GroupLayout cardPemasukanTahunanLayout = new javax.swing.GroupLayout(cardPemasukanTahunan);
        cardPemasukanTahunan.setLayout(cardPemasukanTahunanLayout);
        cardPemasukanTahunanLayout.setHorizontalGroup(
            cardPemasukanTahunanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPemasukanTahunanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(cardPemasukanTahunanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitlePemasukanTahunan)
                    .addComponent(lblNilaiPemasukanTahunan))
                .addContainerGap(74, Short.MAX_VALUE))
        );
        cardPemasukanTahunanLayout.setVerticalGroup(
            cardPemasukanTahunanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPemasukanTahunanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitlePemasukanTahunan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNilaiPemasukanTahunan)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        panelRingkasan.add(cardPemasukanTahunan);

        lblTitleTotalPending.setText("Total Tagihan Pending");

        lblNilaiTotalPending.setText("Rp 0 (0 tagihan)");

        javax.swing.GroupLayout cardTotalPendingLayout = new javax.swing.GroupLayout(cardTotalPending);
        cardTotalPending.setLayout(cardTotalPendingLayout);
        cardTotalPendingLayout.setHorizontalGroup(
            cardTotalPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTotalPendingLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(cardTotalPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleTotalPending)
                    .addComponent(lblNilaiTotalPending))
                .addContainerGap(73, Short.MAX_VALUE))
        );
        cardTotalPendingLayout.setVerticalGroup(
            cardTotalPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTotalPendingLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitleTotalPending)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNilaiTotalPending)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        panelRingkasan.add(cardTotalPending);

        lblTitleTotalLunas.setText("Status Pembayaran Lunas");

        lblNilaiTotalLunas.setText("0 Transaksi Lunas");

        javax.swing.GroupLayout cardTotalLunasLayout = new javax.swing.GroupLayout(cardTotalLunas);
        cardTotalLunas.setLayout(cardTotalLunasLayout);
        cardTotalLunasLayout.setHorizontalGroup(
            cardTotalLunasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTotalLunasLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(cardTotalLunasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleTotalLunas)
                    .addComponent(lblNilaiTotalLunas))
                .addContainerGap(55, Short.MAX_VALUE))
        );
        cardTotalLunasLayout.setVerticalGroup(
            cardTotalLunasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTotalLunasLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitleTotalLunas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNilaiTotalLunas)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        panelRingkasan.add(cardTotalLunas);

        lblFormTitle.setText("Buat Tagihan Baru (Tunai / Cicilan)");

        lblTargetSiswa.setText("Target Peserta:");

        cmbTargetSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "LPK-2026-001 - Rizky Pratama (Angkatan 12)", "LPK-2026-002 - Nadia Putri Maharani (Angkatan 12)", "LPK-2026-003 - Fajar Nugroho (Angkatan 12)", "LPK-2026-004 - Dimas Saputra (Angkatan 12)", "Semua Siswa Aktif - Angkatan 12" }));

        lblJenisTagihan.setText("Jenis Tagihan:");

        cmbJenisTagihan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Biaya Pendidikan & Pelatihan", "Registrasi & Daftar Ulang", "Biaya Pemberangkatan & Visa", "Ujian JLPT / JFT-Basic & SSW" }));

        lblTotalNominal.setText("Total Nominal Tagihan (Rp):");

        txtTotalNominal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalNominalKeyReleased(evt);
            }
        });

        lblTenorCicilan.setText("Skema Pembayaran / Cicilan:");

        cmbTenorCicilan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1 Bulan (Lunas Sekali Bayar)", "2 Bulan (Cicilan 2x)", "3 Bulan (Cicilan 3x)", "6 Bulan (Cicilan 6x)", "12 Bulan (Cicilan 12x)" }));
        cmbTenorCicilan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTenorCicilanActionPerformed(evt);
            }
        });

        lblPreviewCicilan.setText("Estimasi per bulan: Rp 0");

        lblJatuhTempoAwal.setText("Jatuh Tempo Pertama (YYYY-MM-DD):");

        txtJatuhTempoAwal.setText("2026-12-25");

        lblCatatanTagihan.setText("Catatan / Keterangan (Opsional):");

        javax.swing.GroupLayout panelIsianDalamLayout = new javax.swing.GroupLayout(panelIsianDalam);
        panelIsianDalam.setLayout(panelIsianDalamLayout);
        panelIsianDalamLayout.setHorizontalGroup(
            panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIsianDalamLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbTargetSiswa, 0, 280, Short.MAX_VALUE)
                    .addComponent(cmbJenisTagihan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTotalNominal)
                    .addComponent(cmbTenorCicilan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtJatuhTempoAwal)
                    .addComponent(txtCatatanTagihan)
                    .addGroup(panelIsianDalamLayout.createSequentialGroup()
                        .addGroup(panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTargetSiswa)
                            .addComponent(lblJenisTagihan)
                            .addComponent(lblTotalNominal)
                            .addComponent(lblTenorCicilan)
                            .addComponent(lblPreviewCicilan)
                            .addComponent(lblJatuhTempoAwal)
                            .addComponent(lblCatatanTagihan))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(8, 8, 8))
        );
        panelIsianDalamLayout.setVerticalGroup(
            panelIsianDalamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelIsianDalamLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblTargetSiswa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbTargetSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblJenisTagihan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbJenisTagihan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblTotalNominal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTotalNominal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblTenorCicilan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbTenorCicilan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPreviewCicilan)
                .addGap(8, 8, 8)
                .addComponent(lblJatuhTempoAwal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtJatuhTempoAwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblCatatanTagihan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCatatanTagihan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        scrollFormIsian.setViewportView(panelIsianDalam);

        btnResetForm.setText("Reset");
        btnResetForm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetFormActionPerformed(evt);
            }
        });

        btnBuatTagihan.setText("Terbitkan Tagihan");
        btnBuatTagihan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuatTagihanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelFormTagihanLayout = new javax.swing.GroupLayout(panelFormTagihan);
        panelFormTagihan.setLayout(panelFormTagihanLayout);
        panelFormTagihanLayout.setHorizontalGroup(
            panelFormTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormTagihanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelFormTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollFormIsian, javax.swing.GroupLayout.DEFAULT_SIZE, 315, Short.MAX_VALUE)
                    .addGroup(panelFormTagihanLayout.createSequentialGroup()
                        .addComponent(lblFormTitle)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFormTagihanLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnResetForm)
                        .addGap(8, 8, 8)
                        .addComponent(btnBuatTagihan)))
                .addGap(12, 12, 12))
        );
        panelFormTagihanLayout.setVerticalGroup(
            panelFormTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormTagihanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblFormTitle)
                .addGap(8, 8, 8)
                .addComponent(scrollFormIsian, javax.swing.GroupLayout.DEFAULT_SIZE, 355, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(panelFormTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBuatTagihan)
                    .addComponent(btnResetForm))
                .addGap(10, 10, 10))
        );

        lblFilterStatus.setText("Status:");

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Pending", "Lunas" }));
        cmbFilterStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterStatusActionPerformed(evt);
            }
        });

        lblFilterBulan.setText("Bulan:");

        cmbFilterBulan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Bulan", "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember" }));
        cmbFilterBulan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterBulanActionPerformed(evt);
            }
        });

        lblCariTagihan.setText("Cari:");

        txtCariTagihan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariTagihanKeyReleased(evt);
            }
        });

        tblTagihan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "No. Tagihan", "Nama Siswa", "Angkatan", "Jenis Tagihan", "Keterangan", "Nominal", "Jatuh Tempo", "Status"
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
        tblTagihan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollTabelTagihan.setViewportView(tblTagihan);

        lblTotalTagihanTampil.setText("Menampilkan 0 tagihan");

        btnTandaiLunas.setText("Konfirmasi Lunas");
        btnTandaiLunas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTandaiLunasActionPerformed(evt);
            }
        });

        btnHapusTagihan.setText("Hapus Tagihan");
        btnHapusTagihan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusTagihanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelDaftarTagihanLayout = new javax.swing.GroupLayout(panelDaftarTagihan);
        panelDaftarTagihan.setLayout(panelDaftarTagihanLayout);
        panelDaftarTagihanLayout.setHorizontalGroup(
            panelDaftarTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarTagihanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelDaftarTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTabelTagihan, javax.swing.GroupLayout.DEFAULT_SIZE, 545, Short.MAX_VALUE)
                    .addGroup(panelDaftarTagihanLayout.createSequentialGroup()
                        .addComponent(lblFilterStatus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblFilterBulan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilterBulan, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblCariTagihan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCariTagihan))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelDaftarTagihanLayout.createSequentialGroup()
                        .addComponent(lblTotalTagihanTampil)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTandaiLunas)
                        .addGap(8, 8, 8)
                        .addComponent(btnHapusTagihan)))
                .addGap(12, 12, 12))
        );
        panelDaftarTagihanLayout.setVerticalGroup(
            panelDaftarTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarTagihanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelDaftarTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilterStatus)
                    .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFilterBulan)
                    .addComponent(cmbFilterBulan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCariTagihan)
                    .addComponent(txtCariTagihan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(scrollTabelTagihan, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(panelDaftarTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHapusTagihan)
                    .addComponent(btnTandaiLunas)
                    .addComponent(lblTotalTagihanTampil))
                .addGap(10, 10, 10))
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
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panelFormTagihan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)
                        .addComponent(panelDaftarTagihan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelRingkasan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelFormTagihan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelDaftarTagihan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCetakLaporanBulananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakLaporanBulananActionPerformed
        String periodeBulan = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("id", "ID")));
        // TODO: Generate PDF Laporan Pemasukan & Rekap Tagihan Bulanan menggunakan library OpenPDF
        JOptionPane.showMessageDialog(this,
                "Menyiapkan cetak Laporan Keuangan Bulanan (" + periodeBulan + ") ke format PDF (OpenPDF).",
                "Cetak Laporan Bulanan", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnCetakLaporanBulananActionPerformed

    private void btnCetakLaporanTahunanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakLaporanTahunanActionPerformed
        String tahun = String.valueOf(LocalDate.now().getYear());
        // TODO: Generate PDF Laporan Rekapitulasi Pemasukan Tahunan menggunakan library OpenPDF
        JOptionPane.showMessageDialog(this,
                "Menyiapkan cetak Laporan Keuangan Tahunan (Tahun " + tahun + ") ke format PDF (OpenPDF).",
                "Cetak Laporan Tahunan", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnCetakLaporanTahunanActionPerformed

    private void btnRefreshDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshDataActionPerformed
        // TODO: Query ulang data tagihan & pemasukan dari SQLite
        perbaruiRingkasanKeuangan();
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_btnRefreshDataActionPerformed

    private void txtTotalNominalKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalNominalKeyReleased
        hitungPreviewCicilan();
    }//GEN-LAST:event_txtTotalNominalKeyReleased

    private void cmbTenorCicilanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTenorCicilanActionPerformed
        hitungPreviewCicilan();
    }//GEN-LAST:event_cmbTenorCicilanActionPerformed

    private void btnResetFormActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetFormActionPerformed
        resetFormTagihan();
    }//GEN-LAST:event_btnResetFormActionPerformed

    private void btnBuatTagihanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuatTagihanActionPerformed
        String target = (cmbTargetSiswa.getSelectedItem() != null) ? cmbTargetSiswa.getSelectedItem().toString() : "";
        String jenis = (cmbJenisTagihan.getSelectedItem() != null) ? cmbJenisTagihan.getSelectedItem().toString() : "";
        String rawNominal = txtTotalNominal.getText().replaceAll("[^0-9]", "");
        String jatuhTempoStr = txtJatuhTempoAwal.getText().trim();

        if (rawNominal.isEmpty() || jatuhTempoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Total nominal tagihan dan tanggal jatuh tempo wajib diisi.",
                    "Validasi Tagihan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double totalNominal;
        LocalDate tglJatuhTempoAwal;
        try {
            totalNominal = Double.parseDouble(rawNominal);
            tglJatuhTempoAwal = LocalDate.parse(jatuhTempoStr);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Format nominal harus berupa angka dan jatuh tempo harus berformat YYYY-MM-DD.",
                    "Format Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (totalNominal <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Nominal tagihan harus lebih besar dari 0.",
                    "Validasi Nominal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int tenor = Integer.parseInt(cmbTenorCicilan.getSelectedItem().toString().split(" ")[0]);
        double nominalPerCicilan = Math.round(totalNominal / tenor);

        String nps = "LPK-2026-001";
        String nama = target;
        String angkatan = "Angkatan 12";
        if (target.contains(" - ")) {
            String[] bagian = target.split(" - ");
            nps = bagian[0].trim();
            if (bagian.length > 1) {
                nama = bagian[1].replace("(Angkatan 12)", "").trim();
            }
        }

        for (int i = 1; i <= tenor; i++) {
            int newId = daftarTagihan.size() + 301;
            String kodeInv = String.format("INV-%d-%03d", LocalDate.now().getYear(), newId);
            String ketCicilan = (tenor == 1) ? "Lunas Penuh (1x)" : ("Cicilan " + i + " dari " + tenor);
            LocalDate jatuhTempoCicilan = tglJatuhTempoAwal.plusMonths(i - 1);

            // TODO: Jalankan INSERT INTO tagihan_siswa (...) VALUES (...) ke SQLite
            daftarTagihan.add(new TagihanItem(
                    newId,
                    kodeInv,
                    nps,
                    nama,
                    angkatan,
                    jenis,
                    ketCicilan,
                    nominalPerCicilan,
                    jatuhTempoCicilan.toString(),
                    "-",
                    "-",
                    "Pending"));
        }

        JOptionPane.showMessageDialog(this,
                "Berhasil menerbitkan " + tenor + " tagihan untuk " + nama + ".",
                "Tagihan Diterbitkan", JOptionPane.INFORMATION_MESSAGE);

        resetFormTagihan();
        perbaruiRingkasanKeuangan();
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_btnBuatTagihanActionPerformed

    private void cmbFilterStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterStatusActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbFilterStatusActionPerformed

    private void cmbFilterBulanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterBulanActionPerformed
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_cmbFilterBulanActionPerformed

    private void txtCariTagihanKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariTagihanKeyReleased
        terapkanFilterDanTampilkan();
    }//GEN-LAST:event_txtCariTagihanKeyReleased

    private void btnTandaiLunasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTandaiLunasActionPerformed
        int row = tblTagihan.getSelectedRow();
        if (row < 0 || row >= daftarTampil.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu tagihan pada tabel terlebih dahulu.",
                    "Pilih Tagihan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TagihanItem t = daftarTampil.get(row);
        if ("Lunas".equalsIgnoreCase(t.status)) {
            JOptionPane.showMessageDialog(this,
                    "Tagihan " + t.kodeTagihan + " sudah berstatus Lunas.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Konfirmasi pelunasan manual untuk " + t.kodeTagihan + " (" + t.namaSiswa + " - " + formatRupiah.format(t.nominal) + ")?",
                "Konfirmasi Pelunasan", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            t.status = "Lunas";
            t.tanggalBayar = LocalDate.now().toString();
            t.metodeBayar = "Verifikasi Admin";
            // TODO: Jalankan UPDATE tagihan_siswa SET status = 'Lunas', tanggal_bayar = ... WHERE id_tagihan = t.idTagihan
            perbaruiRingkasanKeuangan();
            terapkanFilterDanTampilkan();
        }
    }//GEN-LAST:event_btnTandaiLunasActionPerformed

    private void btnHapusTagihanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusTagihanActionPerformed
        int row = tblTagihan.getSelectedRow();
        if (row < 0 || row >= daftarTampil.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu tagihan yang ingin dihapus.",
                    "Pilih Tagihan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TagihanItem t = daftarTampil.get(row);
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus tagihan \"" + t.kodeTagihan + "\" milik " + t.namaSiswa + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            // TODO: Jalankan DELETE FROM tagihan_siswa WHERE id_tagihan = t.idTagihan di SQLite
            daftarTagihan.remove(t);
            perbaruiRingkasanKeuangan();
            terapkanFilterDanTampilkan();
        }
    }//GEN-LAST:event_btnHapusTagihanActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuatTagihan;
    private javax.swing.JButton btnCetakLaporanBulanan;
    private javax.swing.JButton btnCetakLaporanTahunan;
    private javax.swing.JButton btnHapusTagihan;
    private javax.swing.JButton btnRefreshData;
    private javax.swing.JButton btnResetForm;
    private javax.swing.JButton btnTandaiLunas;
    private javax.swing.JPanel cardPemasukanBulanan;
    private javax.swing.JPanel cardPemasukanTahunan;
    private javax.swing.JPanel cardTotalLunas;
    private javax.swing.JPanel cardTotalPending;
    private javax.swing.JComboBox<String> cmbFilterBulan;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JComboBox<String> cmbJenisTagihan;
    private javax.swing.JComboBox<String> cmbTargetSiswa;
    private javax.swing.JComboBox<String> cmbTenorCicilan;
    private javax.swing.JLabel lblCariTagihan;
    private javax.swing.JLabel lblCatatanTagihan;
    private javax.swing.JLabel lblFilterBulan;
    private javax.swing.JLabel lblFilterStatus;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblJatuhTempoAwal;
    private javax.swing.JLabel lblJenisTagihan;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblNilaiPemasukanBulanan;
    private javax.swing.JLabel lblNilaiPemasukanTahunan;
    private javax.swing.JLabel lblNilaiTotalLunas;
    private javax.swing.JLabel lblNilaiTotalPending;
    private javax.swing.JLabel lblPreviewCicilan;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTargetSiswa;
    private javax.swing.JLabel lblTenorCicilan;
    private javax.swing.JLabel lblTitlePemasukanBulanan;
    private javax.swing.JLabel lblTitlePemasukanTahunan;
    private javax.swing.JLabel lblTitleTotalLunas;
    private javax.swing.JLabel lblTitleTotalPending;
    private javax.swing.JLabel lblTotalNominal;
    private javax.swing.JLabel lblTotalTagihanTampil;
    private javax.swing.JPanel panelDaftarTagihan;
    private javax.swing.JPanel panelFormTagihan;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelIsianDalam;
    private javax.swing.JPanel panelRingkasan;
    private javax.swing.JScrollPane scrollFormIsian;
    private javax.swing.JScrollPane scrollTabelTagihan;
    private javax.swing.JTable tblTagihan;
    private javax.swing.JTextField txtCariTagihan;
    private javax.swing.JTextField txtCatatanTagihan;
    private javax.swing.JTextField txtJatuhTempoAwal;
    private javax.swing.JTextField txtTotalNominal;
    // End of variables declaration//GEN-END:variables
}