package com.kkp.app.siswa;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class pembayaranSiswa extends javax.swing.JPanel {

    public static class TagihanItem {
        public final String kodeTagihan;
        public final String keterangan;
        public final String jatuhTempo;
        public final double nominal;
        public String status; // "Belum Lunas", "Menunggu Pembayaran", "Lunas"
        public String orderIdMidtrans;
        public String nomorVA;

        public TagihanItem(String kodeTagihan, String keterangan, String jatuhTempo, double nominal, String status) {
            this.kodeTagihan = kodeTagihan;
            this.keterangan = keterangan;
            this.jatuhTempo = jatuhTempo;
            this.nominal = nominal;
            this.status = status;
            this.orderIdMidtrans = "";
            this.nomorVA = "";
        }
    }

    private final List<TagihanItem> daftarTagihan = new ArrayList<>();
    private final NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private TagihanItem tagihanTerpilih = null;

    public pembayaranSiswa() {
        initComponents();
        formatRupiah.setMaximumFractionDigits(0);
        inisialisasiListenerTabel();
        muatDataContoh();
    }

    public void setDaftarTagihan(List<TagihanItem> dataBaru) {
        daftarTagihan.clear();
        if (dataBaru != null) {
            daftarTagihan.addAll(dataBaru);
        }
        perbaruiRingkasanDanTabel();
    }

    public List<TagihanItem> getDaftarTagihan() {
        return daftarTagihan;
    }

    public TagihanItem getTagihanTerpilih() {
        return tagihanTerpilih;
    }

    private void muatDataContoh() {
        List<TagihanItem> contoh = new ArrayList<>();
        contoh.add(new TagihanItem("INV-2026-001", "Biaya Registrasi & Daftar Ulang (Tahap 1)", "10 Jan 2026", 1500000, "Lunas"));
        contoh.add(new TagihanItem("INV-2026-002", "Pelatihan Bahasa Jepang N5 - Cicilan 1", "10 Feb 2026", 2500000, "Lunas"));
        contoh.add(new TagihanItem("INV-2026-003", "Pelatihan Bahasa Jepang N5 - Cicilan 2", "10 Mar 2026", 2500000, "Belum Lunas"));
        contoh.add(new TagihanItem("INV-2026-004", "Pelatihan Bahasa Jepang N4 - Cicilan 3", "10 Mei 2026", 3000000, "Belum Lunas"));
        setDaftarTagihan(contoh);
    }

    private void inisialisasiListenerTabel() {
        tblTagihan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetailBarisTerpilih();
            }
        });
    }

    private void perbaruiRingkasanDanTabel() {
        double totalBiaya = 0;
        double sudahDibayar = 0;
        double tunggakan = 0;

        for (TagihanItem item : daftarTagihan) {
            totalBiaya += item.nominal;
            if ("Lunas".equalsIgnoreCase(item.status)) {
                sudahDibayar += item.nominal;
            } else {
                tunggakan += item.nominal;
            }
        }

        lblValTotal.setText(formatRupiah.format(totalBiaya));
        lblValTerbayar.setText(formatRupiah.format(sudahDibayar));
        lblValTunggakan.setText(formatRupiah.format(tunggakan));

        String filter = (cmbFilterStatus.getSelectedItem() != null)
                ? cmbFilterStatus.getSelectedItem().toString()
                : "Semua Status";

        DefaultTableModel model = (DefaultTableModel) tblTagihan.getModel();
        model.setRowCount(0);

        for (TagihanItem item : daftarTagihan) {
            if (!"Semua Status".equals(filter) && !item.status.equalsIgnoreCase(filter)) {
                continue;
            }
            model.addRow(new Object[]{
                item.kodeTagihan,
                item.keterangan,
                item.jatuhTempo,
                formatRupiah.format(item.nominal),
                item.status
            });
        }

        if (model.getRowCount() > 0) {
            tblTagihan.setRowSelectionInterval(0, 0);
        } else {
            kosongkanPanelDetail();
        }
    }

    private void kosongkanPanelDetail() {
        tagihanTerpilih = null;
        txtKodeTagihan.setText("");
        txtKeteranganTagihan.setText("");
        txtNominalBayar.setText("");
        txtNomorVA.setText("");
        btnBayarMidtrans.setEnabled(false);
        btnCekStatus.setEnabled(false);
        btnCetakKwitansi.setEnabled(false);
    }

    private void tampilkanDetailBarisTerpilih() {
        int row = tblTagihan.getSelectedRow();
        if (row < 0) {
            kosongkanPanelDetail();
            return;
        }

        String kode = tblTagihan.getValueAt(row, 0).toString();
        tagihanTerpilih = null;
        for (TagihanItem item : daftarTagihan) {
            if (item.kodeTagihan.equals(kode)) {
                tagihanTerpilih = item;
                break;
            }
        }

        if (tagihanTerpilih == null) {
            kosongkanPanelDetail();
            return;
        }

        txtKodeTagihan.setText(tagihanTerpilih.kodeTagihan);
        txtKeteranganTagihan.setText(tagihanTerpilih.keterangan);
        txtNominalBayar.setText(formatRupiah.format(tagihanTerpilih.nominal));

        boolean lunas = "Lunas".equalsIgnoreCase(tagihanTerpilih.status);
        boolean menunggu = "Menunggu Pembayaran".equalsIgnoreCase(tagihanTerpilih.status);
        boolean adaVA = tagihanTerpilih.nomorVA != null && !tagihanTerpilih.nomorVA.isEmpty();

        txtNomorVA.setText(adaVA ? tagihanTerpilih.nomorVA : "");
        btnBayarMidtrans.setEnabled(!lunas);
        btnCekStatus.setEnabled(menunggu);
        btnCetakKwitansi.setEnabled(lunas);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        btnRefreshTagihan = new javax.swing.JButton();
        panelRingkasan = new javax.swing.JPanel();
        panelCardTotal = new javax.swing.JPanel();
        lblTitleTotal = new javax.swing.JLabel();
        lblValTotal = new javax.swing.JLabel();
        panelCardTerbayar = new javax.swing.JPanel();
        lblTitleTerbayar = new javax.swing.JLabel();
        lblValTerbayar = new javax.swing.JLabel();
        panelCardTunggakan = new javax.swing.JPanel();
        lblTitleTunggakan = new javax.swing.JLabel();
        lblValTunggakan = new javax.swing.JLabel();
        panelTabelTagihan = new javax.swing.JPanel();
        lblDaftarTagihan = new javax.swing.JLabel();
        lblFilter = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        scrollTagihan = new javax.swing.JScrollPane();
        tblTagihan = new javax.swing.JTable();
        panelProsesBayar = new javax.swing.JPanel();
        lblDetailBayar = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        lblKodeTagihan = new javax.swing.JLabel();
        txtKodeTagihan = new javax.swing.JTextField();
        lblKeterangan = new javax.swing.JLabel();
        txtKeteranganTagihan = new javax.swing.JTextField();
        lblNominal = new javax.swing.JLabel();
        txtNominalBayar = new javax.swing.JTextField();
        lblMetode = new javax.swing.JLabel();
        cmbMetodeBayar = new javax.swing.JComboBox<>();
        lblNomorVA = new javax.swing.JLabel();
        txtNomorVA = new javax.swing.JTextField();
        btnBayarMidtrans = new javax.swing.JButton();
        btnCekStatus = new javax.swing.JButton();
        btnCetakKwitansi = new javax.swing.JButton();

        lblJudul.setText("PEMBAYARAN & RINCIAN TAGIHAN SISWA");

        lblSubJudul.setText("Kelola tagihan registrasi, cicilan pelatihan N5/N4, dan pembayaran online via Midtrans Sandbox");

        btnRefreshTagihan.setText("Muat Ulang Tagihan");
        btnRefreshTagihan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshTagihanActionPerformed(evt);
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
                .addComponent(btnRefreshTagihan)
                .addGap(16, 16, 16))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRefreshTagihan)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubJudul)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblTitleTotal.setText("Total Biaya Pelatihan");

        lblValTotal.setText("Rp 0");

        javax.swing.GroupLayout panelCardTotalLayout = new javax.swing.GroupLayout(panelCardTotal);
        panelCardTotal.setLayout(panelCardTotalLayout);
        panelCardTotalLayout.setHorizontalGroup(
            panelCardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTotalLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleTotal)
                    .addComponent(lblValTotal))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardTotalLayout.setVerticalGroup(
            panelCardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTotalLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitleTotal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValTotal)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        lblTitleTerbayar.setText("Sudah Dibayar (Lunas)");

        lblValTerbayar.setText("Rp 0");

        javax.swing.GroupLayout panelCardTerbayarLayout = new javax.swing.GroupLayout(panelCardTerbayar);
        panelCardTerbayar.setLayout(panelCardTerbayarLayout);
        panelCardTerbayarLayout.setHorizontalGroup(
            panelCardTerbayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTerbayarLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardTerbayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleTerbayar)
                    .addComponent(lblValTerbayar))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardTerbayarLayout.setVerticalGroup(
            panelCardTerbayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTerbayarLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitleTerbayar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValTerbayar)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        lblTitleTunggakan.setText("Sisa Tunggakan Aktif");

        lblValTunggakan.setText("Rp 0");

        javax.swing.GroupLayout panelCardTunggakanLayout = new javax.swing.GroupLayout(panelCardTunggakan);
        panelCardTunggakan.setLayout(panelCardTunggakanLayout);
        panelCardTunggakanLayout.setHorizontalGroup(
            panelCardTunggakanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTunggakanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCardTunggakanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleTunggakan)
                    .addComponent(lblValTunggakan))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCardTunggakanLayout.setVerticalGroup(
            panelCardTunggakanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCardTunggakanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitleTunggakan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblValTunggakan)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelRingkasanLayout = new javax.swing.GroupLayout(panelRingkasan);
        panelRingkasan.setLayout(panelRingkasanLayout);
        panelRingkasanLayout.setHorizontalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(panelCardTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardTerbayar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(panelCardTunggakan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        panelRingkasanLayout.setVerticalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelCardTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCardTerbayar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCardTunggakan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        lblDaftarTagihan.setText("Daftar Tagihan & Cicilan");

        lblFilter.setText("Filter:");

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Belum Lunas", "Menunggu Pembayaran", "Lunas" }));
        cmbFilterStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterStatusActionPerformed(evt);
            }
        });

        tblTagihan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode Tagihan", "Keterangan / Cicilan", "Jatuh Tempo", "Nominal", "Status"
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
        tblTagihan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollTagihan.setViewportView(tblTagihan);

        javax.swing.GroupLayout panelTabelTagihanLayout = new javax.swing.GroupLayout(panelTabelTagihan);
        panelTabelTagihan.setLayout(panelTabelTagihanLayout);
        panelTabelTagihanLayout.setHorizontalGroup(
            panelTabelTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelTagihanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelTabelTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTagihan, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
                    .addGroup(panelTabelTagihanLayout.createSequentialGroup()
                        .addComponent(lblDaftarTagihan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblFilter)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );
        panelTabelTagihanLayout.setVerticalGroup(
            panelTabelTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelTagihanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelTabelTagihanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDaftarTagihan)
                    .addComponent(lblFilter)
                    .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollTagihan, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        lblDetailBayar.setText("Rincian & Proses Pembayaran");

        lblKodeTagihan.setText("Kode Tagihan:");

        txtKodeTagihan.setEditable(false);

        lblKeterangan.setText("Keterangan Tagihan:");

        txtKeteranganTagihan.setEditable(false);

        lblNominal.setText("Nominal Pembayaran:");

        txtNominalBayar.setEditable(false);

        lblMetode.setText("Metode Pembayaran (Midtrans Sandbox):");

        cmbMetodeBayar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "BCA Virtual Account", "BNI Virtual Account", "BRI Virtual Account", "QRIS (All E-Wallet & M-Banking)", "GoPay / ShopeePay" }));

        lblNomorVA.setText("Nomor Virtual Account / Kode Bayar:");

        txtNomorVA.setEditable(false);

        btnBayarMidtrans.setText("Bayar via Midtrans Sandbox");
        btnBayarMidtrans.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBayarMidtransActionPerformed(evt);
            }
        });

        btnCekStatus.setText("Cek Status Transaksi");
        btnCekStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekStatusActionPerformed(evt);
            }
        });

        btnCetakKwitansi.setText("Cetak Bukti Bayar (PDF)");
        btnCetakKwitansi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakKwitansiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelProsesBayarLayout = new javax.swing.GroupLayout(panelProsesBayar);
        panelProsesBayar.setLayout(panelProsesBayarLayout);
        panelProsesBayarLayout.setHorizontalGroup(
            panelProsesBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelProsesBayarLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelProsesBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator1)
                    .addComponent(txtKodeTagihan)
                    .addComponent(txtKeteranganTagihan)
                    .addComponent(txtNominalBayar)
                    .addComponent(cmbMetodeBayar, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBayarMidtrans, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCekStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCetakKwitansi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelProsesBayarLayout.createSequentialGroup()
                        .addGroup(panelProsesBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDetailBayar)
                            .addComponent(lblKodeTagihan)
                            .addComponent(lblKeterangan)
                            .addComponent(lblNominal)
                            .addComponent(lblMetode)
                            .addComponent(lblNomorVA))
                        .addGap(0, 58, Short.MAX_VALUE))
                    .addComponent(txtNomorVA))
                .addGap(12, 12, 12))
        );
        panelProsesBayarLayout.setVerticalGroup(
            panelProsesBayarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelProsesBayarLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblDetailBayar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblKodeTagihan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtKodeTagihan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblKeterangan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtKeteranganTagihan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblNominal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNominalBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblMetode)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbMetodeBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblNomorVA)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNomorVA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnBayarMidtrans)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCekStatus)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCetakKwitansi)
                .addContainerGap(12, Short.MAX_VALUE))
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
                        .addComponent(panelTabelTagihan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(panelProsesBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
                    .addComponent(panelTabelTagihan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelProsesBayar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cmbFilterStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterStatusActionPerformed
        perbaruiRingkasanDanTabel();
    }//GEN-LAST:event_cmbFilterStatusActionPerformed

    private void btnRefreshTagihanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshTagihanActionPerformed
        // TODO: Panggil query SELECT dari SQLite berdasarkan id_siswa yang sedang login
        perbaruiRingkasanDanTabel();
    }//GEN-LAST:event_btnRefreshTagihanActionPerformed

    private void btnBayarMidtransActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBayarMidtransActionPerformed
        if (tagihanTerpilih == null) return;

        String orderId = "MID-" + tagihanTerpilih.kodeTagihan + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String nomorVaSimulasi = "88010" + String.format("%011d", Math.abs(orderId.hashCode()));

        tagihanTerpilih.orderIdMidtrans = orderId;
        tagihanTerpilih.nomorVA = nomorVaSimulasi;
        tagihanTerpilih.status = "Menunggu Pembayaran";

        // TODO: Kirim HTTP POST ke https://api.sandbox.midtrans.com/v2/charge atau Snap API
        // lalu simpan orderIdMidtrans, nomorVA, & status ke tabel pembayaran di SQLite

        perbaruiRingkasanDanTabel();
        JOptionPane.showMessageDialog(this,
                "Nomor Virtual Account berhasil dibuat: " + nomorVaSimulasi,
                "Menunggu Pembayaran", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnBayarMidtransActionPerformed

    private void btnCekStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekStatusActionPerformed
        if (tagihanTerpilih == null) return;

        // TODO: Kirim HTTP GET ke https://api.sandbox.midtrans.com/v2/{order_id}/status
        // Jika transaction_status == "settlement" atau "capture", ubah status menjadi "Lunas"
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Cek status Order ID: " + tagihanTerpilih.orderIdMidtrans + "\nSimulasikan status 'settlement' (Lunas) dari Midtrans Sandbox?",
                "Konfirmasi Status Midtrans", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            tagihanTerpilih.status = "Lunas";
            perbaruiRingkasanDanTabel();
        }
    }//GEN-LAST:event_btnCekStatusActionPerformed

    private void btnCetakKwitansiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakKwitansiActionPerformed
        if (tagihanTerpilih == null || !"Lunas".equalsIgnoreCase(tagihanTerpilih.status)) return;

        // TODO: Generate bukti pembayaran menggunakan library OpenPDF
        JOptionPane.showMessageDialog(this,
                "Mencetak bukti pembayaran PDF untuk tagihan " + tagihanTerpilih.kodeTagihan + ".",
                "Cetak Bukti Bayar", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnCetakKwitansiActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBayarMidtrans;
    private javax.swing.JButton btnCekStatus;
    private javax.swing.JButton btnCetakKwitansi;
    private javax.swing.JButton btnRefreshTagihan;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JComboBox<String> cmbMetodeBayar;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblDaftarTagihan;
    private javax.swing.JLabel lblDetailBayar;
    private javax.swing.JLabel lblFilter;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKeterangan;
    private javax.swing.JLabel lblKodeTagihan;
    private javax.swing.JLabel lblMetode;
    private javax.swing.JLabel lblNominal;
    private javax.swing.JLabel lblNomorVA;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTitleTerbayar;
    private javax.swing.JLabel lblTitleTotal;
    private javax.swing.JLabel lblTitleTunggakan;
    private javax.swing.JLabel lblValTerbayar;
    private javax.swing.JLabel lblValTotal;
    private javax.swing.JLabel lblValTunggakan;
    private javax.swing.JPanel panelCardTerbayar;
    private javax.swing.JPanel panelCardTotal;
    private javax.swing.JPanel panelCardTunggakan;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelProsesBayar;
    private javax.swing.JPanel panelRingkasan;
    private javax.swing.JPanel panelTabelTagihan;
    private javax.swing.JScrollPane scrollTagihan;
    private javax.swing.JTable tblTagihan;
    private javax.swing.JTextField txtKeteranganTagihan;
    private javax.swing.JTextField txtKodeTagihan;
    private javax.swing.JTextField txtNominalBayar;
    private javax.swing.JTextField txtNomorVA;
    // End of variables declaration//GEN-END:variables
}