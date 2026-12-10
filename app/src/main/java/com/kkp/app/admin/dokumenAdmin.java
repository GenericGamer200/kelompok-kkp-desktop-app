package com.kkp.app.admin;

import com.kkp.app.db.DatabaseHelper;
import java.awt.Desktop;
import java.awt.Image;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class dokumenAdmin extends javax.swing.JPanel {

    private DefaultTableModel modelTabelSiswa;
    private List<Map<String, Object>> daftarSiswaCache;
    private Map<String, Map<String, String>> dokumenSiswaAktif = new LinkedHashMap<>();
    private int idSiswaTerpilih = -1;
    private String kodeDokumenAktif = "KTP";

    public dokumenAdmin() {
        initComponents();
        aturTabelSiswa();
        muatDaftarSiswa();
    }

    private void aturTabelSiswa() {
        modelTabelSiswa = new DefaultTableModel(
                new Object[]{"ID", "Nama Siswa", "NIK", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSiswa.setModel(modelTabelSiswa);
        tblSiswa.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblSiswa.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblSiswa.getColumnModel().getColumn(2).setPreferredWidth(115);
        tblSiswa.getColumnModel().getColumn(3).setPreferredWidth(85);

        tblSiswa.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tblSiswa.getSelectedRow();
                if (baris >= 0 && daftarSiswaCache != null && baris < daftarSiswaCache.size()) {
                    pilihSiswa(daftarSiswaCache.get(baris));
                }
            }
        });
    }

    public void muatDaftarSiswa() {
        String filter = (cmbFilterStatus.getSelectedItem() != null)
                ? cmbFilterStatus.getSelectedItem().toString() : "Semua";
        String keyword = txtCariSiswa.getText();

        daftarSiswaCache = DatabaseHelper.getDaftarSiswa(filter, keyword);
        modelTabelSiswa.setRowCount(0);

        for (Map<String, Object> s : daftarSiswaCache) {
            modelTabelSiswa.addRow(new Object[]{
                s.get("id_siswa"),
                s.get("nama_lengkap"),
                s.get("nik"),
                s.get("status_siswa")
            });
        }

        if (!daftarSiswaCache.isEmpty()) {
            tblSiswa.setRowSelectionInterval(0, 0);
        } else {
            resetPanelDetail();
        }
    }

    private void resetPanelDetail() {
        idSiswaTerpilih = -1;
        dokumenSiswaAktif.clear();
        lblNamaSiswaTerpilih.setText("Pilih siswa pada tabel di sebelah kiri");
        lblInfoSiswaTerpilih.setText("NIK: - | Program: -");
        cmbStatusSiswa.setEnabled(false);
        btnSimpanStatusSiswa.setEnabled(false);
        lblPreviewKonten.setIcon(null);
        lblPreviewKonten.setText("Belum ada siswa yang dipilih.");
    }

    private void pilihSiswa(Map<String, Object> dataSiswa) {
        this.idSiswaTerpilih = (int) dataSiswa.get("id_siswa");
        String nama = String.valueOf(dataSiswa.get("nama_lengkap"));
        String nik = String.valueOf(dataSiswa.get("nik"));
        String program = String.valueOf(dataSiswa.get("program_belajar"));
        String status = String.valueOf(dataSiswa.get("status_siswa"));

        lblNamaSiswaTerpilih.setText(nama);
        lblInfoSiswaTerpilih.setText("NIK: " + nik + "  |  Program: " + program);
        cmbStatusSiswa.setSelectedItem(status);
        cmbStatusSiswa.setEnabled(true);
        btnSimpanStatusSiswa.setEnabled(true);

        // Isi Sub-Tab Biodata Pendaftar
        txtBioNama.setText(nama);
        txtBioNik.setText(nik);
        txtBioTelp.setText(String.valueOf(dataSiswa.get("no_telp")));
        txtBioGender.setText(String.valueOf(dataSiswa.get("jenis_kelamin")));
        txtBioTglDaftar.setText(String.valueOf(dataSiswa.get("tanggal_daftar")));
        txtBioAlamat.setText(String.valueOf(dataSiswa.get("alamat")));

        // Sinkronisasi daftar dokumen siswa dari database
        dokumenSiswaAktif = DatabaseHelper.getDokumenSiswa(idSiswaTerpilih);
        perbaruiTombolNavigasiDokumen();
        tampilkanPratinjauDokumen(kodeDokumenAktif);
    }

    private void perbaruiTombolNavigasiDokumen() {
        setTeksTombolNav(btnNavSkbn, "1. SKBN", "SKBN");
        setTeksTombolNav(btnNavSks, "2. SKS", "SKS");
        setTeksTombolNav(btnNavKtp, "3. KTP", "KTP");
        setTeksTombolNav(btnNavIjazah, "4. Ijazah", "IJAZAH");
        setTeksTombolNav(btnNavKk, "5. Kartu Keluarga", "KK");
        setTeksTombolNav(btnNavAkta, "6. Akta Kelahiran", "AKTA");
        setTeksTombolNav(btnNavSertifikat, "7. Sertifikat LPK", "SERTIFIKAT");
    }

    private void setTeksTombolNav(javax.swing.JToggleButton btn, String labelDasar, String kode) {
        Map<String, String> dok = dokumenSiswaAktif.get(kode);
        if (dok == null) {
            btn.setText(labelDasar);
            return;
        }
        String st = dok.get("status_verifikasi");
        String tag = "";
        if ("Terverifikasi".equalsIgnoreCase(st)) tag = " [ACC]";
        else if ("Ditolak".equalsIgnoreCase(st)) tag = " [TOLAK]";
        else if (dok.get("path_file") != null) tag = " [BARU]";
        btn.setText(labelDasar + tag);
    }

    private void tampilkanPratinjauDokumen(String kode) {
        this.kodeDokumenAktif = kode;
        if (idSiswaTerpilih < 0 || !dokumenSiswaAktif.containsKey(kode)) return;

        Map<String, String> dok = dokumenSiswaAktif.get(kode);
        String judul = dok.get("judul_dokumen");
        String namaFile = dok.get("nama_file");
        String pathFile = dok.get("path_file");
        String status = dok.get("status_verifikasi");
        String tgl = dok.get("tanggal_upload");

        lblNamaJenisDokumen.setText(judul);
        lblStatusDokumen.setText("Status: " + status);

        boolean adalahSertifikat = "SERTIFIKAT".equals(kode);
        btnUploadSertifikat.setVisible(adalahSertifikat);

        if (pathFile != null && new File(pathFile).exists()) {
            File file = new File(pathFile);
            String eks = ambilEkstensi(file.getName()).toUpperCase();
            lblInfoFile.setText("File: " + namaFile + "  |  Format: " + eks + "  |  Diunggah: " + tgl);

            btnBukaEksternal.setEnabled(true);
            btnAccDokumen.setEnabled(true);
            btnTolakDokumen.setEnabled(true);

            if (eks.equals("JPG") || eks.equals("JPEG") || eks.equals("PNG")) {
                ImageIcon iconAsli = new ImageIcon(file.getAbsolutePath());
                int maxW = Math.max(400, scrollPreview.getWidth() - 36);
                int maxH = Math.max(260, scrollPreview.getHeight() - 36);
                Image scaled = skalaProporsional(iconAsli.getImage(), iconAsli.getIconWidth(), iconAsli.getIconHeight(), maxW, maxH);
                lblPreviewKonten.setText("");
                lblPreviewKonten.setIcon(new ImageIcon(scaled));
            } else {
                lblPreviewKonten.setIcon(null);
                lblPreviewKonten.setText("<html><div style='text-align:center;'>"
                        + "<b>DOKUMEN PDF TERLAMPIR</b><br><br>"
                        + "Nama Berkas: <b>" + namaFile + "</b><br>"
                        + "Status Verifikasi: " + status + "<br><br>"
                        + "Klik <b>Buka File Eksternal</b> di bawah untuk membaca isi PDF."
                        + "</div></html>");
            }
        } else {
            lblInfoFile.setText("File: Belum diunggah oleh siswa");
            lblPreviewKonten.setIcon(null);
            lblPreviewKonten.setText("<html><div style='text-align:center;'>"
                    + "Siswa belum mengunggah berkas untuk kategori <b>" + judul + "</b>."
                    + "</div></html>");
            btnBukaEksternal.setEnabled(false);
            btnAccDokumen.setEnabled(false);
            btnTolakDokumen.setEnabled(false);
        }
    }

    private Image skalaProporsional(Image img, int origW, int origH, int maxW, int maxH) {
        if (origW <= 0 || origH <= 0) return img;
        double rasio = Math.min((double) maxW / origW, (double) maxH / origH);
        return img.getScaledInstance(
                Math.max(1, (int) (origW * rasio)),
                Math.max(1, (int) (origH * rasio)),
                Image.SCALE_SMOOTH);
    }

    private String ambilEkstensi(String nama) {
        int i = nama.lastIndexOf('.');
        return (i > 0 && i < nama.length() - 1) ? nama.substring(i + 1) : "";
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgSubDokumen = new javax.swing.ButtonGroup();
        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        panelListSiswa = new javax.swing.JPanel();
        lblDaftarSiswa = new javax.swing.JLabel();
        txtCariSiswa = new javax.swing.JTextField();
        scrollTblSiswa = new javax.swing.JScrollPane();
        tblSiswa = new javax.swing.JTable();
        tabSubDokumen = new javax.swing.JTabbedPane();
        panelSubDokumen = new javax.swing.JPanel();
        panelBarStatusSiswa = new javax.swing.JPanel();
        lblNamaSiswaTerpilih = new javax.swing.JLabel();
        lblInfoSiswaTerpilih = new javax.swing.JLabel();
        cmbStatusSiswa = new javax.swing.JComboBox<>();
        btnSimpanStatusSiswa = new javax.swing.JButton();
        panelNavDokumen = new javax.swing.JPanel();
        btnNavSkbn = new javax.swing.JToggleButton();
        btnNavSks = new javax.swing.JToggleButton();
        btnNavKtp = new javax.swing.JToggleButton();
        btnNavIjazah = new javax.swing.JToggleButton();
        btnNavKk = new javax.swing.JToggleButton();
        btnNavAkta = new javax.swing.JToggleButton();
        btnNavSertifikat = new javax.swing.JToggleButton();
        panelPreviewDokumen = new javax.swing.JPanel();
        lblNamaJenisDokumen = new javax.swing.JLabel();
        lblStatusDokumen = new javax.swing.JLabel();
        lblInfoFile = new javax.swing.JLabel();
        scrollPreview = new javax.swing.JScrollPane();
        lblPreviewKonten = new javax.swing.JLabel();
        btnBukaEksternal = new javax.swing.JButton();
        btnAccDokumen = new javax.swing.JButton();
        btnTolakDokumen = new javax.swing.JButton();
        btnUploadSertifikat = new javax.swing.JButton();
        panelSubBiodata = new javax.swing.JPanel();
        lblBio1 = new javax.swing.JLabel();
        txtBioNama = new javax.swing.JTextField();
        lblBio2 = new javax.swing.JLabel();
        txtBioNik = new javax.swing.JTextField();
        lblBio3 = new javax.swing.JLabel();
        txtBioTelp = new javax.swing.JTextField();
        lblBio4 = new javax.swing.JLabel();
        txtBioGender = new javax.swing.JTextField();
        lblBio5 = new javax.swing.JLabel();
        txtBioTglDaftar = new javax.swing.JTextField();
        lblBio6 = new javax.swing.JLabel();
        scrollBioAlamat = new javax.swing.JScrollPane();
        txtBioAlamat = new javax.swing.JTextArea();

        lblJudul.setText("VERIFIKASI DOKUMEN & AKTIVASI SISWA");

        lblSubJudul.setText("Pilih siswa dari daftar untuk memeriksa lampiran berkas dan mengaktifkan status kepesertaan");

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Pending", "Siswa Aktif", "Ditolak" }));
        cmbFilterStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterStatusActionPerformed(evt);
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
                .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblDaftarSiswa.setText("Daftar Siswa Pendaftar");

        txtCariSiswa.setToolTipText("Cari Nama atau NIK siswa...");
        txtCariSiswa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariSiswaKeyReleased(evt);
            }
        });

        tblSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"ID", "Nama Siswa", "NIK", "Status"}
        ));
        scrollTblSiswa.setViewportView(tblSiswa);

        javax.swing.GroupLayout panelListSiswaLayout = new javax.swing.GroupLayout(panelListSiswa);
        panelListSiswa.setLayout(panelListSiswaLayout);
        panelListSiswaLayout.setHorizontalGroup(
            panelListSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelListSiswaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelListSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTblSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)
                    .addComponent(txtCariSiswa)
                    .addGroup(panelListSiswaLayout.createSequentialGroup()
                        .addComponent(lblDaftarSiswa)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        panelListSiswaLayout.setVerticalGroup(
            panelListSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelListSiswaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDaftarSiswa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCariSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollTblSiswa)
                .addContainerGap())
        );

        lblNamaSiswaTerpilih.setText("Pilih siswa pada tabel di sebelah kiri");

        lblInfoSiswaTerpilih.setText("NIK: - | Program: -");

        cmbStatusSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pending", "Siswa Aktif", "Ditolak" }));

        btnSimpanStatusSiswa.setText("Simpan & ACC Status Siswa");
        btnSimpanStatusSiswa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanStatusSiswaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelBarStatusSiswaLayout = new javax.swing.GroupLayout(panelBarStatusSiswa);
        panelBarStatusSiswa.setLayout(panelBarStatusSiswaLayout);
        panelBarStatusSiswaLayout.setHorizontalGroup(
            panelBarStatusSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBarStatusSiswaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelBarStatusSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNamaSiswaTerpilih)
                    .addComponent(lblInfoSiswaTerpilih))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(cmbStatusSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSimpanStatusSiswa)
                .addContainerGap())
        );
        panelBarStatusSiswaLayout.setVerticalGroup(
            panelBarStatusSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBarStatusSiswaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelBarStatusSiswaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addGroup(panelBarStatusSiswaLayout.createSequentialGroup()
                        .addComponent(lblNamaSiswaTerpilih)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblInfoSiswaTerpilih))
                    .addComponent(cmbStatusSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpanStatusSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        bgSubDokumen.add(btnNavSkbn);
        btnNavSkbn.setText("1. SKBN");
        btnNavSkbn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSkbn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavSkbnActionPerformed(evt);
            }
        });

        bgSubDokumen.add(btnNavSks);
        btnNavSks.setText("2. SKS");
        btnNavSks.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSks.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavSksActionPerformed(evt);
            }
        });

        bgSubDokumen.add(btnNavKtp);
        btnNavKtp.setSelected(true);
        btnNavKtp.setText("3. KTP");
        btnNavKtp.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavKtp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavKtpActionPerformed(evt);
            }
        });

        bgSubDokumen.add(btnNavIjazah);
        btnNavIjazah.setText("4. Ijazah");
        btnNavIjazah.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavIjazah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavIjazahActionPerformed(evt);
            }
        });

        bgSubDokumen.add(btnNavKk);
        btnNavKk.setText("5. Kartu Keluarga");
        btnNavKk.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavKk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavKkActionPerformed(evt);
            }
        });

        bgSubDokumen.add(btnNavAkta);
        btnNavAkta.setText("6. Akta Kelahiran");
        btnNavAkta.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavAkta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavAktaActionPerformed(evt);
            }
        });

        bgSubDokumen.add(btnNavSertifikat);
        btnNavSertifikat.setText("7. Sertifikat LPK");
        btnNavSertifikat.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSertifikat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavSertifikatActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelNavDokumenLayout = new javax.swing.GroupLayout(panelNavDokumen);
        panelNavDokumen.setLayout(panelNavDokumenLayout);
        panelNavDokumenLayout.setHorizontalGroup(
            panelNavDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelNavDokumenLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelNavDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnNavSkbn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavSks, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavKtp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavIjazah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavKk, javax.swing.GroupLayout.DEFAULT_SIZE, 178, Short.MAX_VALUE)
                    .addComponent(btnNavAkta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavSertifikat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelNavDokumenLayout.setVerticalGroup(
            panelNavDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelNavDokumenLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnNavSkbn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNavSks)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNavKtp)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNavIjazah)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNavKk)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNavAkta)
                .addGap(12, 12, 12)
                .addComponent(btnNavSertifikat)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblNamaJenisDokumen.setText("Kartu Tanda Penduduk (KTP)");

        lblStatusDokumen.setText("Status: -");

        lblInfoFile.setText("File: -");

        lblPreviewKonten.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPreviewKonten.setText("Pilih dokumen di sebelah kiri untuk melihat isinya.");
        scrollPreview.setViewportView(lblPreviewKonten);

        btnBukaEksternal.setText("Buka File Eksternal");
        btnBukaEksternal.setEnabled(false);
        btnBukaEksternal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBukaEksternalActionPerformed(evt);
            }
        });

        btnAccDokumen.setText("ACC Dokumen");
        btnAccDokumen.setEnabled(false);
        btnAccDokumen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAccDokumenActionPerformed(evt);
            }
        });

        btnTolakDokumen.setText("Tolak Dokumen");
        btnTolakDokumen.setEnabled(false);
        btnTolakDokumen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTolakDokumenActionPerformed(evt);
            }
        });

        btnUploadSertifikat.setText("Upload Sertifikat");
        btnUploadSertifikat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUploadSertifikatActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelPreviewDokumenLayout = new javax.swing.GroupLayout(panelPreviewDokumen);
        panelPreviewDokumen.setLayout(panelPreviewDokumenLayout);
        panelPreviewDokumenLayout.setHorizontalGroup(
            panelPreviewDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPreviewDokumenLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelPreviewDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollPreview)
                    .addGroup(panelPreviewDokumenLayout.createSequentialGroup()
                        .addComponent(lblNamaJenisDokumen)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblStatusDokumen))
                    .addGroup(panelPreviewDokumenLayout.createSequentialGroup()
                        .addComponent(lblInfoFile)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panelPreviewDokumenLayout.createSequentialGroup()
                        .addComponent(btnBukaEksternal)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUploadSertifikat)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                        .addComponent(btnTolakDokumen)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnAccDokumen)))
                .addContainerGap())
        );
        panelPreviewDokumenLayout.setVerticalGroup(
            panelPreviewDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPreviewDokumenLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelPreviewDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNamaJenisDokumen)
                    .addComponent(lblStatusDokumen))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblInfoFile)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollPreview, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelPreviewDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBukaEksternal)
                    .addComponent(btnAccDokumen)
                    .addComponent(btnTolakDokumen)
                    .addComponent(btnUploadSertifikat))
                .addContainerGap())
        );

        javax.swing.GroupLayout panelSubDokumenLayout = new javax.swing.GroupLayout(panelSubDokumen);
        panelSubDokumen.setLayout(panelSubDokumenLayout);
        panelSubDokumenLayout.setHorizontalGroup(
            panelSubDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSubDokumenLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelSubDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelBarStatusSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelSubDokumenLayout.createSequentialGroup()
                        .addComponent(panelNavDokumen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelPreviewDokumen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        panelSubDokumenLayout.setVerticalGroup(
            panelSubDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSubDokumenLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelBarStatusSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelSubDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelNavDokumen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelPreviewDokumen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        tabSubDokumen.addTab("Sub-Tab Dokumen Siswa", panelSubDokumen);

        lblBio1.setText("Nama Lengkap");

        txtBioNama.setEditable(false);

        lblBio2.setText("NIK");

        txtBioNik.setEditable(false);

        lblBio3.setText("No. Telepon");

        txtBioTelp.setEditable(false);

        lblBio4.setText("Jenis Kelamin");

        txtBioGender.setEditable(false);

        lblBio5.setText("Tanggal Pendaftaran");

        txtBioTglDaftar.setEditable(false);

        lblBio6.setText("Alamat Domisili");

        txtBioAlamat.setEditable(false);
        txtBioAlamat.setColumns(20);
        txtBioAlamat.setRows(4);
        scrollBioAlamat.setViewportView(txtBioAlamat);

        javax.swing.GroupLayout panelSubBiodataLayout = new javax.swing.GroupLayout(panelSubBiodata);
        panelSubBiodata.setLayout(panelSubBiodataLayout);
        panelSubBiodataLayout.setHorizontalGroup(
            panelSubBiodataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSubBiodataLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelSubBiodataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblBio6)
                    .addGroup(panelSubBiodataLayout.createSequentialGroup()
                        .addGroup(panelSubBiodataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblBio1)
                            .addComponent(txtBioNama, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                            .addComponent(lblBio2)
                            .addComponent(txtBioNik)
                            .addComponent(lblBio3)
                            .addComponent(txtBioTelp))
                        .addGap(36, 36, 36)
                        .addGroup(panelSubBiodataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblBio4)
                            .addComponent(txtBioGender, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                            .addComponent(lblBio5)
                            .addComponent(txtBioTglDaftar)))
                    .addComponent(scrollBioAlamat, javax.swing.GroupLayout.DEFAULT_SIZE, 556, Short.MAX_VALUE))
                .addContainerGap(146, Short.MAX_VALUE))
        );
        panelSubBiodataLayout.setVerticalGroup(
            panelSubBiodataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSubBiodataLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelSubBiodataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panelSubBiodataLayout.createSequentialGroup()
                        .addComponent(lblBio1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBioNama, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelSubBiodataLayout.createSequentialGroup()
                        .addComponent(lblBio4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBioGender, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12)
                .addGroup(panelSubBiodataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSubBiodataLayout.createSequentialGroup()
                        .addComponent(lblBio2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBioNik, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelSubBiodataLayout.createSequentialGroup()
                        .addComponent(lblBio5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBioTglDaftar, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12)
                .addComponent(lblBio3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtBioTelp, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblBio6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollBioAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(172, Short.MAX_VALUE))
        );

        tabSubDokumen.addTab("Biodata Pendaftar", panelSubBiodata);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(panelListSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(tabSubDokumen)
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelListSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tabSubDokumen))
                .addGap(12, 12, 12))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cmbFilterStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterStatusActionPerformed
        muatDaftarSiswa();
    }//GEN-LAST:event_cmbFilterStatusActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        muatDaftarSiswa();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void txtCariSiswaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariSiswaKeyReleased
        muatDaftarSiswa();
    }//GEN-LAST:event_txtCariSiswaKeyReleased

    private void btnSimpanStatusSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanStatusSiswaActionPerformed
        if (idSiswaTerpilih < 0) return;
        String statusBaru = cmbStatusSiswa.getSelectedItem().toString();
        boolean accOtomatis = "Siswa Aktif".equalsIgnoreCase(statusBaru);

        try {
            DatabaseHelper.updateStatusSiswa(idSiswaTerpilih, statusBaru, accOtomatis);
            JOptionPane.showMessageDialog(this,
                    "Status siswa berhasil diperbarui menjadi: " + statusBaru,
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            int barisTerpilih = tblSiswa.getSelectedRow();
            muatDaftarSiswa();
            if (barisTerpilih >= 0 && barisTerpilih < tblSiswa.getRowCount()) {
                tblSiswa.setRowSelectionInterval(barisTerpilih, barisTerpilih);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui status siswa: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanStatusSiswaActionPerformed

    private void btnNavSkbnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavSkbnActionPerformed
        tampilkanPratinjauDokumen("SKBN");
    }//GEN-LAST:event_btnNavSkbnActionPerformed

    private void btnNavSksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavSksActionPerformed
        tampilkanPratinjauDokumen("SKS");
    }//GEN-LAST:event_btnNavSksActionPerformed

    private void btnNavKtpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavKtpActionPerformed
        tampilkanPratinjauDokumen("KTP");
    }//GEN-LAST:event_btnNavKtpActionPerformed

    private void btnNavIjazahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavIjazahActionPerformed
        tampilkanPratinjauDokumen("IJAZAH");
    }//GEN-LAST:event_btnNavIjazahActionPerformed

    private void btnNavKkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavKkActionPerformed
        tampilkanPratinjauDokumen("KK");
    }//GEN-LAST:event_btnNavKkActionPerformed

    private void btnNavAktaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavAktaActionPerformed
        tampilkanPratinjauDokumen("AKTA");
    }//GEN-LAST:event_btnNavAktaActionPerformed

    private void btnNavSertifikatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavSertifikatActionPerformed
        tampilkanPratinjauDokumen("SERTIFIKAT");
    }//GEN-LAST:event_btnNavSertifikatActionPerformed

    private void btnBukaEksternalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBukaEksternalActionPerformed
        Map<String, String> dok = dokumenSiswaAktif.get(kodeDokumenAktif);
        if (dok == null || dok.get("path_file") == null) return;
        File f = new File(dok.get("path_file"));
        if (!f.exists()) return;

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(f);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka file: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnBukaEksternalActionPerformed

    private void btnAccDokumenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAccDokumenActionPerformed
        ubahVerifikasiDokumenSatuan("Terverifikasi");
    }//GEN-LAST:event_btnAccDokumenActionPerformed

    private void btnTolakDokumenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTolakDokumenActionPerformed
        ubahVerifikasiDokumenSatuan("Ditolak");
    }//GEN-LAST:event_btnTolakDokumenActionPerformed

    private void btnUploadSertifikatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUploadSertifikatActionPerformed
        if (idSiswaTerpilih < 0) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih File Sertifikat Kelulusan (PDF / Gambar)");
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas Sertifikat (PDF, JPG, PNG)", "pdf", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                DatabaseHelper.uploadSertifikatAdmin(idSiswaTerpilih, chooser.getSelectedFile());
                dokumenSiswaAktif = DatabaseHelper.getDokumenSiswa(idSiswaTerpilih);
                perbaruiTombolNavigasiDokumen();
                tampilkanPratinjauDokumen("SERTIFIKAT");
                JOptionPane.showMessageDialog(this, "Sertifikat berhasil diunggah ke profil siswa.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal upload sertifikat: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnUploadSertifikatActionPerformed

    private void ubahVerifikasiDokumenSatuan(String statusDok) {
        if (idSiswaTerpilih < 0) return;
        try {
            DatabaseHelper.updateStatusDokumen(idSiswaTerpilih, kodeDokumenAktif, statusDok);
            dokumenSiswaAktif = DatabaseHelper.getDokumenSiswa(idSiswaTerpilih);
            perbaruiTombolNavigasiDokumen();
            tampilkanPratinjauDokumen(kodeDokumenAktif);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui status dokumen: " + ex.getMessage());
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgSubDokumen;
    private javax.swing.JButton btnAccDokumen;
    private javax.swing.JButton btnBukaEksternal;
    private javax.swing.JToggleButton btnNavAkta;
    private javax.swing.JToggleButton btnNavIjazah;
    private javax.swing.JToggleButton btnNavKk;
    private javax.swing.JToggleButton btnNavKtp;
    private javax.swing.JToggleButton btnNavSertifikat;
    private javax.swing.JToggleButton btnNavSkbn;
    private javax.swing.JToggleButton btnNavSks;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSimpanStatusSiswa;
    private javax.swing.JButton btnTolakDokumen;
    private javax.swing.JButton btnUploadSertifikat;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JComboBox<String> cmbStatusSiswa;
    private javax.swing.JLabel lblBio1;
    private javax.swing.JLabel lblBio2;
    private javax.swing.JLabel lblBio3;
    private javax.swing.JLabel lblBio4;
    private javax.swing.JLabel lblBio5;
    private javax.swing.JLabel lblBio6;
    private javax.swing.JLabel lblDaftarSiswa;
    private javax.swing.JLabel lblInfoFile;
    private javax.swing.JLabel lblInfoSiswaTerpilih;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblNamaJenisDokumen;
    private javax.swing.JLabel lblNamaSiswaTerpilih;
    private javax.swing.JLabel lblPreviewKonten;
    private javax.swing.JLabel lblStatusDokumen;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JPanel panelBarStatusSiswa;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelListSiswa;
    private javax.swing.JPanel panelNavDokumen;
    private javax.swing.JPanel panelPreviewDokumen;
    private javax.swing.JPanel panelSubBiodata;
    private javax.swing.JPanel panelSubDokumen;
    private javax.swing.JScrollPane scrollBioAlamat;
    private javax.swing.JScrollPane scrollPreview;
    private javax.swing.JScrollPane scrollTblSiswa;
    private javax.swing.JTabbedPane tabSubDokumen;
    private javax.swing.JTable tblSiswa;
    private javax.swing.JTextArea txtBioAlamat;
    private javax.swing.JTextField txtBioGender;
    private javax.swing.JTextField txtBioNama;
    private javax.swing.JTextField txtBioNik;
    private javax.swing.JTextField txtBioTelp;
    private javax.swing.JTextField txtBioTglDaftar;
    private javax.swing.JTextField txtCariSiswa;
    // End of variables declaration//GEN-END:variables
}