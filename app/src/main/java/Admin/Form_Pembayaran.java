/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package Admin;

/**
 *
 * @author Ahmad Faisal
 */
public class Form_Pembayaran extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Form_Pembayaran.class.getName());

    /**
     * Creates new form Form_Pembayaran
     */
    private final Controller.SiswaController ctrl = new Controller.SiswaController();
    private String idPendaftaranEdit = null;

    // Constructor 1: Mode Tambah / Cicilan Baru
    public Form_Pembayaran(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        inisialisasiForm();
        pasangKursorTangan();
    }
    
     private void pasangKursorTangan() {
    java.awt.Cursor hand = new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR);
    jComboBox1.setCursor(hand);
    jButton1.setCursor(hand);
    jButton2.setCursor(hand);
}

    // Constructor 2: Mode Edit Pembayaran Peserta (3 Parameter)
    public Form_Pembayaran(java.awt.Frame parent, boolean modal, String idPendaftaranEdit) {
        this(parent, modal);
        this.idPendaftaranEdit = idPendaftaranEdit;
        if (idPendaftaranEdit != null) {
            jLabel1.setText("EDIT DATA PEMBAYARAN");
            jButton1.setText("Update Pembayaran");
            pilihPesertaDiDropdown(idPendaftaranEdit);
            jComboBox1.setEnabled(false);
            muatDataEditPeserta(idPendaftaranEdit);
        }
    }

    private void inisialisasiForm() {
        setResizable(false);
        jDateChooser1.setDate(new java.util.Date());
        jRadioButton1.setSelected(true);
        jTextField1.putClientProperty(
            com.formdev.flatlaf.FlatClientProperties.PLACEHOLDER_TEXT,
            "Contoh: BCA - Ref 882910 / Angsuran tahap 1"
        );

        jComboBox1.removeAllItems();
        jComboBox1.addItem("-- Pilih Peserta --");
        for (String item : ctrl.getDaftarPesertaDropdown()) {
            jComboBox1.addItem(item);
        }

        jComboBox1.addActionListener(e -> {
            if (idPendaftaranEdit == null) {
                muatStatusKomponenCicilan();
            }
        });

        javax.swing.JCheckBox[] semuaKomponen = {
            jCheckBox1, jCheckBox4, jCheckBox5, jCheckBox7, jCheckBox6, jCheckBox8, jCheckBox9
        };
        for (javax.swing.JCheckBox cb : semuaKomponen) {
            cb.addActionListener(e -> perbaruiLabelTombolSimpan());
        }

        jButton1.addActionListener(e -> simpanAtauUpdateTransaksi());
        jButton2.addActionListener(e -> dispose());

        perbaruiLabelTombolSimpan();
    }

    private void pilihPesertaDiDropdown(String idPendaftaran) {
        for (int i = 0; i < jComboBox1.getItemCount(); i++) {
            String item = jComboBox1.getItemAt(i);
            if (item != null && item.startsWith(idPendaftaran + " - ")) {
                jComboBox1.setSelectedIndex(i);
                break;
            }
        }
    }

    private void resetSemuaCheckbox(boolean enabled) {
        javax.swing.JCheckBox[] semua = {
            jCheckBox1, jCheckBox4, jCheckBox5, jCheckBox7, jCheckBox6, jCheckBox8, jCheckBox9
        };
        for (javax.swing.JCheckBox cb : semua) {
            cb.setSelected(false);
            cb.setEnabled(enabled);
        }
    }

    private void muatStatusKomponenCicilan() {
        resetSemuaCheckbox(true);
        if (jComboBox1.getSelectedIndex() <= 0 || jComboBox1.getSelectedItem() == null) {
            perbaruiLabelTombolSimpan();
            return;
        }

        String idReg = jComboBox1.getSelectedItem().toString().split(" - ")[0].trim();
        String sudahBayar = ctrl.getKomponenTerbayarSiswa(idReg);

        tandaiCheckboxDariRiwayat(sudahBayar, true);
        perbaruiLabelTombolSimpan();
    }

    private void muatDataEditPeserta(String idReg) {
        resetSemuaCheckbox(true);
        String sudahBayar = ctrl.getKomponenTerbayarSiswa(idReg);
        tandaiCheckboxDariRiwayat(sudahBayar, false);

        java.util.Map<String, String> terakhir = ctrl.getPembayaranTerakhirSiswa(idReg);
        if (!terakhir.isEmpty()) {
            String tgl = terakhir.get("tanggal_bayar");
            if (tgl != null && !tgl.isEmpty()) {
                try {
                    jDateChooser1.setDate(new java.text.SimpleDateFormat("yyyy-MM-dd").parse(tgl));
                } catch (java.text.ParseException ignored) {}
            }
            String metode = terakhir.get("metode_pembayaran");
            if ("Transfer Bank".equalsIgnoreCase(metode)) {
                jRadioButton2.setSelected(true);
            } else {
                jRadioButton1.setSelected(true);
            }
            jTextField1.setText(terakhir.getOrDefault("catatan", ""));
        }
        perbaruiLabelTombolSimpan();
    }

    private void tandaiCheckboxDariRiwayat(String sudahBayar, boolean kunciYangSudahBayar) {
        if (sudahBayar == null || sudahBayar.isEmpty()) return;

        if (sudahBayar.contains("Pendaftaran & Daftar Ulang")) {
            jCheckBox1.setSelected(true);
            if (kunciYangSudahBayar) jCheckBox1.setEnabled(false);
        }
        if (sudahBayar.contains("Pelatihan Bln-2")) {
            jCheckBox4.setSelected(true);
            if (kunciYangSudahBayar) jCheckBox4.setEnabled(false);
        }
        if (sudahBayar.contains("Pelatihan Bln-3")) {
            jCheckBox5.setSelected(true);
            if (kunciYangSudahBayar) jCheckBox5.setEnabled(false);
        }
        if (sudahBayar.contains("Pelatihan Bln-4")) {
            jCheckBox7.setSelected(true);
            if (kunciYangSudahBayar) jCheckBox7.setEnabled(false);
        }
        if (sudahBayar.contains("Pelatihan Bln-5")) {
            jCheckBox6.setSelected(true);
            if (kunciYangSudahBayar) jCheckBox6.setEnabled(false);
        }
        if (sudahBayar.contains("Pelatihan Bln-6")) {
            jCheckBox8.setSelected(true);
            if (kunciYangSudahBayar) jCheckBox8.setEnabled(false);
        }
        if (sudahBayar.contains("Pemantapan, Penjurusan & Pemberangkatan")) {
            jCheckBox9.setSelected(true);
            if (kunciYangSudahBayar) jCheckBox9.setEnabled(false);
        }
    }

    private boolean isDipilihUntukDisimpan(javax.swing.JCheckBox cb) {
        return (idPendaftaranEdit != null) ? cb.isSelected() : (cb.isSelected() && cb.isEnabled());
    }

    private long hitungTotalNominal() {
        long total = 0;
        if (isDipilihUntukDisimpan(jCheckBox1)) total += 2_500_000L;
        if (isDipilihUntukDisimpan(jCheckBox4)) total += 1_600_000L;
        if (isDipilihUntukDisimpan(jCheckBox5)) total += 1_600_000L;
        if (isDipilihUntukDisimpan(jCheckBox7)) total += 1_600_000L;
        if (isDipilihUntukDisimpan(jCheckBox6)) total += 1_600_000L;
        if (isDipilihUntukDisimpan(jCheckBox8)) total += 1_600_000L;
        if (isDipilihUntukDisimpan(jCheckBox9)) total += 35_000_000L;
        return total;
    }

    private void perbaruiLabelTombolSimpan() {
        long total = hitungTotalNominal();
        String prefix = (idPendaftaranEdit != null) ? "Update" : "Simpan";
        if (total > 0) {
            jButton1.setText(prefix + " (" + ctrl.formatRupiah(total) + ")");
        } else {
            jButton1.setText(idPendaftaranEdit != null ? "Update Pembayaran" : "Simpan Pembayaran");
        }
    }

    private String getDaftarKomponenTerpilih() {
        java.util.List<String> list = new java.util.ArrayList<>();
        if (isDipilihUntukDisimpan(jCheckBox1)) list.add("Pendaftaran & Daftar Ulang");
        if (isDipilihUntukDisimpan(jCheckBox4)) list.add("Pelatihan Bln-2");
        if (isDipilihUntukDisimpan(jCheckBox5)) list.add("Pelatihan Bln-3");
        if (isDipilihUntukDisimpan(jCheckBox7)) list.add("Pelatihan Bln-4");
        if (isDipilihUntukDisimpan(jCheckBox6)) list.add("Pelatihan Bln-5");
        if (isDipilihUntukDisimpan(jCheckBox8)) list.add("Pelatihan Bln-6");
        if (isDipilihUntukDisimpan(jCheckBox9)) list.add("Pemantapan, Penjurusan & Pemberangkatan");
        return String.join(", ", list);
    }

    private void simpanAtauUpdateTransaksi() {
        boolean modeEdit = (idPendaftaranEdit != null);

        if (!modeEdit && (jComboBox1.getSelectedIndex() <= 0 || jComboBox1.getSelectedItem() == null)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Pilih peserta terlebih dahulu!",
                    "Validasi", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        long totalNominal = hitungTotalNominal();
        if (!modeEdit && totalNominal <= 0) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Pilih minimal satu komponen pembayaran baru (atau peserta sudah lunas semua komponen)!",
                    "Validasi", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (modeEdit && totalNominal == 0) {
            int yakin = javax.swing.JOptionPane.showConfirmDialog(this,
                    "Tidak ada komponen yang dicentang. Data pembayaran peserta ini akan direset menjadi Belum Bayar. Lanjutkan?",
                    "Konfirmasi Reset Pembayaran", javax.swing.JOptionPane.YES_NO_OPTION);
            if (yakin != javax.swing.JOptionPane.YES_OPTION) return;
        }

        String tanggalBayar = ctrl.formatTanggal(jDateChooser1);
        if (tanggalBayar.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Tanggal transaksi wajib diisi!",
                    "Validasi", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        String pilihanPeserta = jComboBox1.getSelectedItem().toString();
        String idPendaftaran = modeEdit ? idPendaftaranEdit : pilihanPeserta.split(" - ")[0].trim();

        String metode = jRadioButton2.isSelected() ? "Transfer Bank" : "Tunai / Cash";
        String komponen = getDaftarKomponenTerpilih();
        String catatan = jTextField1.getText().trim();
        String keteranganLengkap = catatan.isEmpty() ? komponen : komponen + " | Catatan: " + catatan;

        boolean sukses = modeEdit
                ? ctrl.updatePembayaranSiswa(idPendaftaran, tanggalBayar, totalNominal, metode, keteranganLengkap)
                : ctrl.simpanPembayaran(idPendaftaran, tanggalBayar, totalNominal, metode, keteranganLengkap);

        if (sukses) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    (modeEdit ? "Data pembayaran berhasil diperbarui!\n" : "Cicilan/pembayaran berhasil dicatat!\n")
                    + "Peserta: " + pilihanPeserta + "\n"
                    + "Nominal: " + ctrl.formatRupiah(totalNominal),
                    "Sukses", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan data pembayaran ke database.",
                    "Error Database", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jCheckBox1 = new javax.swing.JCheckBox();
        jLabel8 = new javax.swing.JLabel();
        jCheckBox4 = new javax.swing.JCheckBox();
        jCheckBox5 = new javax.swing.JCheckBox();
        jCheckBox6 = new javax.swing.JCheckBox();
        jCheckBox7 = new javax.swing.JCheckBox();
        jCheckBox8 = new javax.swing.JCheckBox();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jCheckBox9 = new javax.swing.JCheckBox();
        jPanel6 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jTextField1 = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        jPanel8 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(11, 111, 164));
        jPanel1.setPreferredSize(new java.awt.Dimension(726, 80));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("FORMULIR CATAT PEMBAYARAN");

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Catat transaksi pembayaran biaya program peserta LPK Astha Academy Japan School");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addContainerGap(283, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setPreferredSize(new java.awt.Dimension(739, 80));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Data Peserta");

        jLabel4.setText("Pilih Peserta");

        jComboBox1.addActionListener(this::jComboBox1ActionPerformed);

        jLabel5.setText("Tanggal Transaksi");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(jLabel3)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 42, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(144, 144, 144))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jDateChooser1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jComboBox1))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel3, java.awt.BorderLayout.PAGE_START);

        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setPreferredSize(new java.awt.Dimension(726, 225));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Komponen Pembayaran");

        jLabel7.setText("Pilih Komponen Biaya yang Dibayar (Bisa pilih lebih dari satu):");

        jCheckBox1.setText("Pendaftaran (Rp 500.000) + Daftar Ulang (Rp 2.000.000)");
        jCheckBox1.addActionListener(this::jCheckBox1ActionPerformed);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setText("Pelatihan (Rp 8.000.000)");

        jCheckBox4.setText("Bulan Ke-2(Rp 1.600.000)");
        jCheckBox4.addActionListener(this::jCheckBox4ActionPerformed);

        jCheckBox5.setText("Bulan Ke-3(Rp 1.600.000)");

        jCheckBox6.setText("Bulan Ke-5(Rp 1.600.000)");

        jCheckBox7.setText("Bulan Ke-4(Rp 1.600.000)");
        jCheckBox7.addActionListener(this::jCheckBox7ActionPerformed);

        jCheckBox8.setText("Bulan Ke-6(Rp 1.600.000)");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setText("Pendaftaran + Daftar Ulang (Rp 2.500.000)");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setText("Pemantapan + Penjurusan + Pemberangkatan (Rp 35.000.000)");

        jCheckBox9.setText("Rp 35.000.000");
        jCheckBox9.addActionListener(this::jCheckBox9ActionPerformed);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel9)
                                    .addComponent(jLabel8)
                                    .addGroup(jPanel5Layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jCheckBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 332, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGroup(jPanel5Layout.createSequentialGroup()
                                                .addComponent(jCheckBox6)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(jCheckBox8))
                                            .addGroup(jPanel5Layout.createSequentialGroup()
                                                .addComponent(jCheckBox4)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(jCheckBox5)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(jCheckBox7)))))))
                        .addGap(0, 210, Short.MAX_VALUE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(jCheckBox9)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jCheckBox4)
                    .addComponent(jCheckBox5)
                    .addComponent(jCheckBox7))
                .addGap(12, 12, 12)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jCheckBox8)
                    .addComponent(jCheckBox6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox9))
        );

        jPanel4.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel6.setLayout(new java.awt.BorderLayout());

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setPreferredSize(new java.awt.Dimension(739, 110));

        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jLabel12.setText("Bank / No. Referensi & Catatan");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("Metode Pembayaran");

        buttonGroup1.add(jRadioButton1);
        jRadioButton1.setText("Tunai / Cash (Kasir LPK)");
        jRadioButton1.addActionListener(this::jRadioButton1ActionPerformed);

        buttonGroup1.add(jRadioButton2);
        jRadioButton2.setText("Transfer Bank (BRI/BNI/Mandiri / BCA)");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addComponent(jRadioButton2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jRadioButton1))
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addGap(21, 21, 21)
                                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 543, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel12))))))
                .addContainerGap(129, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jRadioButton2)
                    .addComponent(jRadioButton1))
                .addGap(4, 4, 4)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(9, Short.MAX_VALUE))
        );

        jPanel6.add(jPanel7, java.awt.BorderLayout.PAGE_START);

        jPanel8.setBackground(new java.awt.Color(248, 250, 252));

        jButton1.setBackground(new java.awt.Color(11, 111, 164));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Simpan Pembayaran");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("Batal");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap(498, Short.MAX_VALUE)
                .addComponent(jButton2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton1)
                .addGap(18, 18, 18))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(59, Short.MAX_VALUE))
        );

        jPanel6.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel4.add(jPanel6, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel4, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jCheckBox4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox4ActionPerformed

    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox1ActionPerformed

    private void jCheckBox9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox9ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox9ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jRadioButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton1ActionPerformed

    private void jCheckBox7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox7ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                Form_Pembayaran dialog = new Form_Pembayaran(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox4;
    private javax.swing.JCheckBox jCheckBox5;
    private javax.swing.JCheckBox jCheckBox6;
    private javax.swing.JCheckBox jCheckBox7;
    private javax.swing.JCheckBox jCheckBox8;
    private javax.swing.JCheckBox jCheckBox9;
    private javax.swing.JComboBox<String> jComboBox1;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
