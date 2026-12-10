package com.kkp.app.admin;

import com.kkp.app.db.DatabaseHelper;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

public class jadwalAdmin extends javax.swing.JPanel {

    private DefaultTableModel modelTabelJadwal;
    private final Map<String, Integer> mapGuru = new LinkedHashMap<>();
    private int idJadwalTerpilih = -1;

    public jadwalAdmin() {
        initComponents();
        siapkanTabelJadwal();
        pastikanTabelDatabase();
        muatComboGuru();
        muatDataJadwal();
    }

    private void siapkanTabelJadwal() {
        modelTabelJadwal = new DefaultTableModel(
                new Object[]{"ID", "Hari", "Waktu", "Tahap", "Materi", "Guru Pengajar", "Angkatan", "Ruang"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblJadwal.setModel(modelTabelJadwal);
        tblJadwal.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblJadwal.getColumnModel().getColumn(1).setPreferredWidth(70);
        tblJadwal.getColumnModel().getColumn(2).setPreferredWidth(95);
        tblJadwal.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblJadwal.getColumnModel().getColumn(4).setPreferredWidth(145);
        tblJadwal.getColumnModel().getColumn(5).setPreferredWidth(135);
        tblJadwal.getColumnModel().getColumn(6).setPreferredWidth(95);
        tblJadwal.getColumnModel().getColumn(7).setPreferredWidth(85);

        tblJadwal.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tblJadwal.getSelectedRow();
                if (baris >= 0) {
                    isiFormDariTabel(baris);
                }
            }
        });
    }

    private void pastikanTabelDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS jadwal_kelas ("
                + "id_jadwal INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_guru INTEGER, "
                + "nama_guru TEXT NOT NULL, "
                + "tahap TEXT NOT NULL, "
                + "materi TEXT NOT NULL, "
                + "angkatan TEXT, "
                + "hari TEXT NOT NULL, "
                + "jam_mulai TEXT NOT NULL, "
                + "jam_selesai TEXT NOT NULL, "
                + "ruangan TEXT)";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal inisialisasi tabel jadwal: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void muatComboGuru() {
        mapGuru.clear();
        cmbGuru.removeAllItems();
        String sql = "SELECT id_guru, npg, nama_lengkap FROM guru ORDER BY nama_lengkap ASC";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int idGuru = rs.getInt("id_guru");
                String npg = rs.getString("npg");
                String nama = rs.getString("nama_lengkap");
                String label = (npg != null && !npg.isEmpty()) ? npg + " - " + nama : nama;
                mapGuru.put(label, idGuru);
                cmbGuru.addItem(label);
            }
        } catch (Exception ignored) {
            // Jika tabel guru belum terisi, combo tetap aman dan bisa diisi setelah data guru ada
        }
    }

    public void muatDataJadwal() {
        modelTabelJadwal.setRowCount(0);
        String filterHari = (cmbFilterHari.getSelectedItem() != null)
                ? cmbFilterHari.getSelectedItem().toString() : "Semua Hari";
        String keyword = txtCariJadwal.getText() == null ? "" : txtCariJadwal.getText().trim();

        StringBuilder sql = new StringBuilder(
                "SELECT id_jadwal, hari, jam_mulai, jam_selesai, tahap, materi, nama_guru, angkatan, ruangan "
                + "FROM jadwal_kelas WHERE 1=1 ");

        if (!"Semua Hari".equalsIgnoreCase(filterHari)) {
            sql.append("AND hari = ? ");
        }
        if (!keyword.isEmpty()) {
            sql.append("AND (nama_guru LIKE ? OR materi LIKE ? OR tahap LIKE ? OR angkatan LIKE ? OR ruangan LIKE ?) ");
        }
        sql.append("ORDER BY CASE hari "
                + "WHEN 'Senin' THEN 1 WHEN 'Selasa' THEN 2 WHEN 'Rabu' THEN 3 "
                + "WHEN 'Kamis' THEN 4 WHEN 'Jumat' THEN 5 WHEN 'Sabtu' THEN 6 ELSE 7 END, jam_mulai ASC");

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (!"Semua Hari".equalsIgnoreCase(filterHari)) {
                ps.setString(idx++, filterHari);
            }
            if (!keyword.isEmpty()) {
                String pola = "%" + keyword + "%";
                ps.setString(idx++, pola);
                ps.setString(idx++, pola);
                ps.setString(idx++, pola);
                ps.setString(idx++, pola);
                ps.setString(idx++, pola);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String waktu = rs.getString("jam_mulai") + " - " + rs.getString("jam_selesai");
                    modelTabelJadwal.addRow(new Object[]{
                        rs.getInt("id_jadwal"),
                        rs.getString("hari"),
                        waktu,
                        rs.getString("tahap"),
                        rs.getString("materi"),
                        rs.getString("nama_guru"),
                        rs.getString("angkatan"),
                        rs.getString("ruangan")
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data jadwal: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void isiFormDariTabel(int baris) {
        idJadwalTerpilih = Integer.parseInt(modelTabelJadwal.getValueAt(baris, 0).toString());
        String hari = String.valueOf(modelTabelJadwal.getValueAt(baris, 1));
        String waktu = String.valueOf(modelTabelJadwal.getValueAt(baris, 2));
        String tahap = String.valueOf(modelTabelJadwal.getValueAt(baris, 3));
        String materi = String.valueOf(modelTabelJadwal.getValueAt(baris, 4));
        String guru = String.valueOf(modelTabelJadwal.getValueAt(baris, 5));
        String angkatan = String.valueOf(modelTabelJadwal.getValueAt(baris, 6));
        String ruangan = String.valueOf(modelTabelJadwal.getValueAt(baris, 7));

        cmbHari.setSelectedItem(hari);
        cmbTahap.setSelectedItem(tahap);
        txtMateri.setText(materi);
        txtAngkatan.setText("null".equals(angkatan) ? "" : angkatan);
        txtRuangan.setText("null".equals(ruangan) ? "" : ruangan);

        if (waktu.contains(" - ")) {
            String[] bagian = waktu.split(" - ");
            txtJamMulai.setText(bagian[0].trim());
            if (bagian.length > 1) txtJamSelesai.setText(bagian[1].trim());
        }

        for (int i = 0; i < cmbGuru.getItemCount(); i++) {
            String item = cmbGuru.getItemAt(i);
            if (item.equals(guru) || item.endsWith(" - " + guru)) {
                cmbGuru.setSelectedIndex(i);
                break;
            }
        }

        btnTambah.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void resetForm() {
        idJadwalTerpilih = -1;
        if (cmbGuru.getItemCount() > 0) cmbGuru.setSelectedIndex(0);
        cmbTahap.setSelectedIndex(0);
        txtMateri.setText("");
        txtAngkatan.setText("");
        cmbHari.setSelectedIndex(0);
        txtJamMulai.setText("08:00");
        txtJamSelesai.setText("10:00");
        txtRuangan.setText("");
        tblJadwal.clearSelection();

        btnTambah.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private boolean validasiInput() {
        if (cmbGuru.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih guru pengajar terlebih dahulu (pastikan data guru sudah tersedia).");
            return false;
        }
        if (txtMateri.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama materi / mata pelajaran wajib diisi.");
            txtMateri.requestFocus();
            return false;
        }
        if (txtJamMulai.getText().trim().isEmpty() || txtJamSelesai.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Jam mulai dan jam selesai wajib diisi.");
            return false;
        }
        return true;
    }

    private String ekstrakNamaGuru(String labelCombo) {
        int idx = labelCombo.indexOf(" - ");
        return (idx >= 0) ? labelCombo.substring(idx + 3).trim() : labelCombo.trim();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        cmbFilterHari = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        panelFormJadwal = new javax.swing.JPanel();
        lblFormJudul = new javax.swing.JLabel();
        lblGuru = new javax.swing.JLabel();
        cmbGuru = new javax.swing.JComboBox<>();
        lblTahap = new javax.swing.JLabel();
        cmbTahap = new javax.swing.JComboBox<>();
        lblMateri = new javax.swing.JLabel();
        txtMateri = new javax.swing.JTextField();
        lblAngkatan = new javax.swing.JLabel();
        txtAngkatan = new javax.swing.JTextField();
        lblHari = new javax.swing.JLabel();
        cmbHari = new javax.swing.JComboBox<>();
        lblJamMulai = new javax.swing.JLabel();
        txtJamMulai = new javax.swing.JTextField();
        lblJamSelesai = new javax.swing.JLabel();
        txtJamSelesai = new javax.swing.JTextField();
        lblRuangan = new javax.swing.JLabel();
        txtRuangan = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        panelTabelJadwal = new javax.swing.JPanel();
        lblDaftarJadwal = new javax.swing.JLabel();
        txtCariJadwal = new javax.swing.JTextField();
        scrollTblJadwal = new javax.swing.JScrollPane();
        tblJadwal = new javax.swing.JTable();

        lblJudul.setText("MANAJEMEN JADWAL PEMBELAJARAN & MENGAJAR GURU");

        lblSubJudul.setText("Kelola jadwal kelas N5, N4, dan pelatihan industri serta penugasan pengajar");

        cmbFilterHari.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Hari", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu" }));
        cmbFilterHari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterHariActionPerformed(evt);
            }
        });

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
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
                .addComponent(cmbFilterHari, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRefresh)
                .addGap(16, 16, 16))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubJudul))
                    .addComponent(cmbFilterHari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblFormJudul.setText("Form Input / Edit Jadwal");

        lblGuru.setText("Guru Pengajar");

        lblTahap.setText("Tahap / Program Belajar");

        cmbTahap.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Bahasa Jepang N5", "Bahasa Jepang N4", "Pelatihan Industri & Budaya Kerja" }));

        lblMateri.setText("Materi / Mata Pelajaran");

        txtMateri.setToolTipText("Contoh: Bunpou Bab 1-10, Kanji Dasar, Kaiwa");

        lblAngkatan.setText("Angkatan / Kelas");

        txtAngkatan.setToolTipText("Contoh: Angkatan 2026-A");

        lblHari.setText("Hari");

        cmbHari.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu" }));

        lblJamMulai.setText("Jam Mulai (HH:mm)");

        txtJamMulai.setText("08:00");

        lblJamSelesai.setText("Jam Selesai (HH:mm)");

        txtJamSelesai.setText("10:00");

        lblRuangan.setText("Ruang Kelas");

        txtRuangan.setToolTipText("Contoh: Ruang Sakura 1");

        btnTambah.setText("Tambah");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        btnUbah.setText("Ubah");
        btnUbah.setEnabled(false);
        btnUbah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahActionPerformed(evt);
            }
        });

        btnHapus.setText("Hapus");
        btnHapus.setEnabled(false);
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelFormJadwalLayout = new javax.swing.GroupLayout(panelFormJadwal);
        panelFormJadwal.setLayout(panelFormJadwalLayout);
        panelFormJadwalLayout.setHorizontalGroup(
            panelFormJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormJadwalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelFormJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbGuru, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtMateri)
                    .addComponent(cmbTahap, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbHari, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtRuangan)
                    .addComponent(txtAngkatan)
                    .addGroup(panelFormJadwalLayout.createSequentialGroup()
                        .addGroup(panelFormJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblFormJudul)
                            .addComponent(lblGuru)
                            .addComponent(lblMateri)
                            .addComponent(lblTahap)
                            .addComponent(lblHari)
                            .addComponent(lblRuangan)
                            .addComponent(lblAngkatan))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panelFormJadwalLayout.createSequentialGroup()
                        .addGroup(panelFormJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblJamMulai)
                            .addComponent(txtJamMulai, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                        .addGroup(panelFormJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblJamSelesai)
                            .addComponent(txtJamSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panelFormJadwalLayout.createSequentialGroup()
                        .addComponent(btnTambah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnReset)))
                .addContainerGap())
        );
        panelFormJadwalLayout.setVerticalGroup(
            panelFormJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormJadwalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblFormJudul)
                .addGap(12, 12, 12)
                .addComponent(lblGuru)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbGuru, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblTahap)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbTahap, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblMateri)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtMateri, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblAngkatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtAngkatan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblHari)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbHari, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(panelFormJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJamMulai)
                    .addComponent(lblJamSelesai))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFormJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtJamMulai, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJamSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(lblRuangan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtRuangan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(panelFormJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblDaftarJadwal.setText("Daftar Jadwal Mengajar Aktif");

        txtCariJadwal.setToolTipText("Cari guru, materi, angkatan, atau ruang...");
        txtCariJadwal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariJadwalKeyReleased(evt);
            }
        });

        tblJadwal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"ID", "Hari", "Waktu", "Tahap", "Materi", "Guru Pengajar", "Angkatan", "Ruang"}
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollTblJadwal.setViewportView(tblJadwal);

        javax.swing.GroupLayout panelTabelJadwalLayout = new javax.swing.GroupLayout(panelTabelJadwal);
        panelTabelJadwal.setLayout(panelTabelJadwalLayout);
        panelTabelJadwalLayout.setHorizontalGroup(
            panelTabelJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelJadwalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelTabelJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTblJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
                    .addGroup(panelTabelJadwalLayout.createSequentialGroup()
                        .addComponent(lblDaftarJadwal)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtCariJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        panelTabelJadwalLayout.setVerticalGroup(
            panelTabelJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelJadwalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelTabelJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblDaftarJadwal)
                    .addComponent(txtCariJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollTblJadwal)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(panelFormJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(panelTabelJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelFormJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelTabelJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cmbFilterHariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterHariActionPerformed
        muatDataJadwal();
    }//GEN-LAST:event_cmbFilterHariActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        muatComboGuru();
        muatDataJadwal();
        resetForm();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void txtCariJadwalKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariJadwalKeyReleased
        muatDataJadwal();
    }//GEN-LAST:event_txtCariJadwalKeyReleased

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        if (!validasiInput()) return;

        String labelGuru = cmbGuru.getSelectedItem().toString();
        int idGuru = mapGuru.getOrDefault(labelGuru, 0);
        String namaGuru = ekstrakNamaGuru(labelGuru);

        String sql = "INSERT INTO jadwal_kelas "
                + "(id_guru, nama_guru, tahap, materi, angkatan, hari, jam_mulai, jam_selesai, ruangan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGuru);
            ps.setString(2, namaGuru);
            ps.setString(3, cmbTahap.getSelectedItem().toString());
            ps.setString(4, txtMateri.getText().trim());
            ps.setString(5, txtAngkatan.getText().trim());
            ps.setString(6, cmbHari.getSelectedItem().toString());
            ps.setString(7, txtJamMulai.getText().trim());
            ps.setString(8, txtJamSelesai.getText().trim());
            ps.setString(9, txtRuangan.getText().trim());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Jadwal berhasil ditambahkan.");
            muatDataJadwal();
            resetForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menambahkan jadwal: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        if (idJadwalTerpilih < 0 || !validasiInput()) return;

        String labelGuru = cmbGuru.getSelectedItem().toString();
        int idGuru = mapGuru.getOrDefault(labelGuru, 0);
        String namaGuru = ekstrakNamaGuru(labelGuru);

        String sql = "UPDATE jadwal_kelas SET "
                + "id_guru = ?, nama_guru = ?, tahap = ?, materi = ?, angkatan = ?, "
                + "hari = ?, jam_mulai = ?, jam_selesai = ?, ruangan = ? "
                + "WHERE id_jadwal = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGuru);
            ps.setString(2, namaGuru);
            ps.setString(3, cmbTahap.getSelectedItem().toString());
            ps.setString(4, txtMateri.getText().trim());
            ps.setString(5, txtAngkatan.getText().trim());
            ps.setString(6, cmbHari.getSelectedItem().toString());
            ps.setString(7, txtJamMulai.getText().trim());
            ps.setString(8, txtJamSelesai.getText().trim());
            ps.setString(9, txtRuangan.getText().trim());
            ps.setInt(10, idJadwalTerpilih);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Jadwal berhasil diperbarui.");
            muatDataJadwal();
            resetForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui jadwal: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        if (idJadwalTerpilih < 0) return;
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus jadwal terpilih dari sistem?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM jadwal_kelas WHERE id_jadwal = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJadwalTerpilih);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Jadwal berhasil dihapus.");
            muatDataJadwal();
            resetForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menghapus jadwal: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        resetForm();
    }//GEN-LAST:event_btnResetActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cmbFilterHari;
    private javax.swing.JComboBox<String> cmbGuru;
    private javax.swing.JComboBox<String> cmbHari;
    private javax.swing.JComboBox<String> cmbTahap;
    private javax.swing.JLabel lblAngkatan;
    private javax.swing.JLabel lblDaftarJadwal;
    private javax.swing.JLabel lblFormJudul;
    private javax.swing.JLabel lblGuru;
    private javax.swing.JLabel lblHari;
    private javax.swing.JLabel lblJamMulai;
    private javax.swing.JLabel lblJamSelesai;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblMateri;
    private javax.swing.JLabel lblRuangan;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTahap;
    private javax.swing.JPanel panelFormJadwal;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelTabelJadwal;
    private javax.swing.JScrollPane scrollTblJadwal;
    private javax.swing.JTable tblJadwal;
    private javax.swing.JTextField txtAngkatan;
    private javax.swing.JTextField txtCariJadwal;
    private javax.swing.JTextField txtJamMulai;
    private javax.swing.JTextField txtJamSelesai;
    private javax.swing.JTextField txtMateri;
    private javax.swing.JTextField txtRuangan;
    // End of variables declaration//GEN-END:variables
}