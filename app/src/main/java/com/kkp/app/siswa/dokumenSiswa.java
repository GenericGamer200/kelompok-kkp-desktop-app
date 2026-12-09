package com.kkp.app.siswa;

import java.awt.Desktop;
import java.awt.Image;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

public class dokumenSiswa extends javax.swing.JPanel {

    public static class DokumenItem {
        public final String kode;
        public final String judulLengkap;
        public File file;
        public String status;
        public String tanggalUpload;

        public DokumenItem(String kode, String judulLengkap, String status) {
            this.kode = kode;
            this.judulLengkap = judulLengkap;
            this.status = status;
            this.tanggalUpload = "-";
        }
    }

    private final Map<String, DokumenItem> daftarDokumen = new LinkedHashMap<>();
    private String kodeAktif = "SKBN";

    private String namaSiswa = "Peserta LPK";
    private String nikSiswa = "-";
    private String programBelajar = "Bahasa Jepang N5 & N4";
    private boolean sertifikatTersedia = true;

    public dokumenSiswa() {
        initComponents();
        inisialisasiDataDokumen();
        tampilkanDokumen("SKBN");
    }

    private void inisialisasiDataDokumen() {
        daftarDokumen.put("SKBN", new DokumenItem("SKBN", "Surat Keterangan Bebas Narkoba (SKBN)", "Belum Diunggah"));
        daftarDokumen.put("SKS", new DokumenItem("SKS", "Surat Keterangan Sehat (SKS)", "Belum Diunggah"));
        daftarDokumen.put("KTP", new DokumenItem("KTP", "Kartu Tanda Penduduk (KTP)", "Belum Diunggah"));
        daftarDokumen.put("IJAZAH", new DokumenItem("IJAZAH", "Ijazah Pendidikan Terakhir", "Belum Diunggah"));
        daftarDokumen.put("KK", new DokumenItem("KK", "Kartu Keluarga (KK)", "Belum Diunggah"));
        daftarDokumen.put("AKTA", new DokumenItem("AKTA", "Akta Kelahiran", "Belum Diunggah"));
        daftarDokumen.put("SERTIFIKAT", new DokumenItem("SERTIFIKAT", "Sertifikat Kelulusan LPK", "Terverifikasi"));
    }

    public void setDokumenDariUpload(String kode, File file, String statusVerifikasi) {
        DokumenItem item = daftarDokumen.get(kode);
        if (item != null && file != null && file.exists()) {
            item.file = file;
            item.status = (statusVerifikasi != null && !statusVerifikasi.isEmpty())
                    ? statusVerifikasi
                    : "Menunggu Verifikasi";
            item.tanggalUpload = new SimpleDateFormat("dd MMM yyyy HH:mm").format(new Date(file.lastModified()));
            perbaruiLabelTombolNavigasi(kode);
            if (kode.equals(kodeAktif)) {
                tampilkanDokumen(kode);
            }
        }
    }

    public void setDataSiswa(String namaSiswa, String nikSiswa, String programBelajar, boolean sertifikatTersedia) {
        this.namaSiswa = namaSiswa;
        this.nikSiswa = nikSiswa;
        this.programBelajar = programBelajar;
        this.sertifikatTersedia = sertifikatTersedia;
        if ("SERTIFIKAT".equals(kodeAktif)) {
            tampilkanDokumen("SERTIFIKAT");
        }
    }

    private void perbaruiLabelTombolNavigasi(String kode) {
        DokumenItem item = daftarDokumen.get(kode);
        if (item == null) return;
        String tanda = (item.file != null) ? " [OK]" : "";
        switch (kode) {
            case "SKBN":
                btnNavSkbn.setText("1. Surat Bebas Narkoba (SKBN)" + tanda);
                break;
            case "SKS":
                btnNavSks.setText("2. Surat Keterangan Sehat (SKS)" + tanda);
                break;
            case "KTP":
                btnNavKtp.setText("3. Kartu Tanda Penduduk (KTP)" + tanda);
                break;
            case "IJAZAH":
                btnNavIjazah.setText("4. Ijazah Terakhir" + tanda);
                break;
            case "KK":
                btnNavKk.setText("5. Kartu Keluarga (KK)" + tanda);
                break;
            case "AKTA":
                btnNavAkta.setText("6. Akta Kelahiran" + tanda);
                break;
            case "SERTIFIKAT":
                btnNavSertifikat.setText("7. Sertifikat Kelulusan LPK" + tanda);
                break;
            default:
                break;
        }
    }

    private void tampilkanDokumen(String kode) {
        this.kodeAktif = kode;
        DokumenItem item = daftarDokumen.get(kode);
        if (item == null) return;

        lblNamaJenisDokumen.setText(item.judulLengkap);
        lblStatusBadge.setText("Status: " + item.status);

        boolean adalahSertifikat = "SERTIFIKAT".equals(kode);
        btnUploadGanti.setText(adalahSertifikat ? "Unggah Sertifikat Manual" : "Unggah / Ganti Dokumen");

        if (item.file != null && item.file.exists()) {
            String nama = item.file.getName();
            String ekstensi = ambilEkstensi(nama).toUpperCase();
            String ukuran = formatUkuranFile(item.file.length());

            lblNamaFile.setText("Nama File: " + nama);
            lblInfoFile.setText("Format: " + ekstensi + "  |  Ukuran: " + ukuran + "  |  Diunggah: " + item.tanggalUpload);

            btnLihatFile.setEnabled(true);
            btnHapusDokumen.setEnabled(true);

            if (ekstensi.equals("JPG") || ekstensi.equals("JPEG") || ekstensi.equals("PNG")) {
                ImageIcon iconAsli = new ImageIcon(item.file.getAbsolutePath());
                int lebarTarget = Math.max(420, scrollPreview.getWidth() - 40);
                int tinggiTarget = Math.max(280, scrollPreview.getHeight() - 40);
                Image scaled = skalaProporsional(iconAsli.getImage(), iconAsli.getIconWidth(), iconAsli.getIconHeight(), lebarTarget, tinggiTarget);
                lblPreviewKonten.setText("");
                lblPreviewKonten.setIcon(new ImageIcon(scaled));
            } else {
                lblPreviewKonten.setIcon(null);
                lblPreviewKonten.setText("<html><div style='text-align:center;'>"
                        + "<b>PRATINJAU BERKAS PDF</b><br>"
                        + nama + "<br>"
                        + "Ukuran: " + ukuran + " | Status: " + item.status + "<br><br>"
                        + "Klik Buka File Eksternal untuk membaca isi PDF secara penuh."
                        + "</div></html>");
            }
        } else {
            lblNamaFile.setText("Nama File: -");
            lblInfoFile.setText("Format: -  |  Ukuran: -  |  Diunggah: -");
            lblPreviewKonten.setIcon(null);
            btnLihatFile.setEnabled(false);
            btnHapusDokumen.setEnabled(false);

            if (adalahSertifikat) {
                lblPreviewKonten.setText("<html><div style='text-align:center;'>"
                        + "<b>SERTIFIKAT KELULUSAN LPK</b><br>"
                        + "Nama Peserta: " + namaSiswa + "<br>"
                        + "Program Pelatihan: " + programBelajar + "<br><br>"
                        + "Klik tombol Cetak Sertifikat di kanan atas untuk mengunduh PDF."
                        + "</div></html>");
            } else {
                lblPreviewKonten.setText("<html><div style='text-align:center;'>"
                        + "Belum ada berkas untuk " + item.judulLengkap + ".<br>"
                        + "Klik Unggah / Ganti Dokumen untuk memilih file (JPG, JPEG, PNG, atau PDF)."
                        + "</div></html>");
            }
        }
    }

    private Image skalaProporsional(Image img, int origW, int origH, int maxW, int maxH) {
        if (origW <= 0 || origH <= 0) return img;
        double rasio = Math.min((double) maxW / origW, (double) maxH / origH);
        int wBaru = Math.max(1, (int) (origW * rasio));
        int hBaru = Math.max(1, (int) (origH * rasio));
        return img.getScaledInstance(wBaru, hBaru, Image.SCALE_SMOOTH);
    }

    private String ambilEkstensi(String namaFile) {
        int idx = namaFile.lastIndexOf('.');
        return (idx > 0 && idx < namaFile.length() - 1) ? namaFile.substring(idx + 1) : "";
    }

    private String formatUkuranFile(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format("%.1f KB", kb);
        return String.format("%.2f MB", kb / 1024.0);
    }

    private void eksporSertifikatPdf(File tujuanPdf) throws Exception {
        String tanggalCetak = new SimpleDateFormat("dd MMMM yyyy").format(new Date());
        String noSertifikat = "LPK-CERT-" + new SimpleDateFormat("yyyyMMddHHmm").format(new Date());

        String[] barisTeks = new String[]{
            "BT /F2 22 Tf 140 730 Td (SERTIFIKAT KELULUSAN PELATIHAN) Tj ET",
            "BT /F1 12 Tf 205 705 Td (Nomor: " + escapePdf(noSertifikat) + ") Tj ET",
            "BT /F1 13 Tf 190 655 Td (Diberikan kepada peserta pelatihan:) Tj ET",
            "BT /F2 18 Tf 190 625 Td (" + escapePdf(namaSiswa) + ") Tj ET",
            "BT /F1 12 Tf 190 600 Td (NIK: " + escapePdf(nikSiswa) + ") Tj ET",
            "BT /F1 13 Tf 120 555 Td (Telah menyelesaikan program: " + escapePdf(programBelajar) + ") Tj ET",
            "BT /F1 12 Tf 120 530 Td (Dengan hasil kelayakan keberangkatan dan kompetensi bahasa yang baik.) Tj ET",
            "BT /F1 11 Tf 360 450 Td (Diterbitkan pada: " + escapePdf(tanggalCetak) + ") Tj ET",
            "BT /F2 12 Tf 360 390 Td (Direktur LPK) Tj ET"
        };

        StringBuilder stream = new StringBuilder();
        stream.append("2 w 45 340 505 440 re S\n");
        for (String baris : barisTeks) {
            stream.append(baris).append("\n");
        }
        byte[] streamBytes = stream.toString().getBytes(StandardCharsets.US_ASCII);

        StringBuilder pdf = new StringBuilder();
        pdf.append("%PDF-1.4\n");
        int obj1 = pdf.length();
        pdf.append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n");
        int obj2 = pdf.length();
        pdf.append("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n");
        int obj3 = pdf.length();
        pdf.append("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] ")
           .append("/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >> endobj\n");
        int obj4 = pdf.length();
        pdf.append("4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n");
        int obj5 = pdf.length();
        pdf.append("5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >> endobj\n");
        int obj6 = pdf.length();
        pdf.append("6 0 obj << /Length ").append(streamBytes.length).append(" >> stream\n")
           .append(stream)
           .append("endstream endobj\n");

        int xrefOffset = pdf.length();
        pdf.append("xref\n0 7\n");
        pdf.append("0000000000 65535 f \n");
        pdf.append(String.format("%010d 00000 n \n", obj1));
        pdf.append(String.format("%010d 00000 n \n", obj2));
        pdf.append(String.format("%010d 00000 n \n", obj3));
        pdf.append(String.format("%010d 00000 n \n", obj4));
        pdf.append(String.format("%010d 00000 n \n", obj5));
        pdf.append(String.format("%010d 00000 n \n", obj6));
        pdf.append("trailer << /Size 7 /Root 1 0 R >>\nstartxref\n")
           .append(xrefOffset).append("\n%%EOF");

        try (FileOutputStream fos = new FileOutputStream(tujuanPdf)) {
            fos.write(pdf.toString().getBytes(StandardCharsets.US_ASCII));
        }
    }

    private String escapePdf(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgDokumen = new javax.swing.ButtonGroup();
        panelHeader = new javax.swing.JPanel();
        lblJudulDokumen = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        btnCetakSertifikat = new javax.swing.JButton();
        panelDaftarDokumen = new javax.swing.JPanel();
        lblPilihDokumen = new javax.swing.JLabel();
        btnNavSkbn = new javax.swing.JToggleButton();
        btnNavSks = new javax.swing.JToggleButton();
        btnNavKtp = new javax.swing.JToggleButton();
        btnNavIjazah = new javax.swing.JToggleButton();
        btnNavKk = new javax.swing.JToggleButton();
        btnNavAkta = new javax.swing.JToggleButton();
        jSeparator1 = new javax.swing.JSeparator();
        btnNavSertifikat = new javax.swing.JToggleButton();
        panelDetailDokumen = new javax.swing.JPanel();
        lblNamaJenisDokumen = new javax.swing.JLabel();
        lblStatusBadge = new javax.swing.JLabel();
        lblNamaFile = new javax.swing.JLabel();
        lblInfoFile = new javax.swing.JLabel();
        scrollPreview = new javax.swing.JScrollPane();
        lblPreviewKonten = new javax.swing.JLabel();
        btnUploadGanti = new javax.swing.JButton();
        btnLihatFile = new javax.swing.JButton();
        btnHapusDokumen = new javax.swing.JButton();

        lblJudulDokumen.setText("DOKUMEN LAMPIRAN & SERTIFIKAT");

        lblSubJudul.setText("Pilih jenis dokumen untuk melihat pratinjau berkas atau cetak sertifikat");

        btnCetakSertifikat.setText("Cetak Sertifikat");
        btnCetakSertifikat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakSertifikatActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudulDokumen)
                    .addComponent(lblSubJudul))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCetakSertifikat)
                .addGap(16, 16, 16))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnCetakSertifikat)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudulDokumen)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubJudul)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblPilihDokumen.setText("Daftar Dokumen");

        bgDokumen.add(btnNavSkbn);
        btnNavSkbn.setSelected(true);
        btnNavSkbn.setText("1. Surat Bebas Narkoba (SKBN)");
        btnNavSkbn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSkbn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavSkbnActionPerformed(evt);
            }
        });

        bgDokumen.add(btnNavSks);
        btnNavSks.setText("2. Surat Keterangan Sehat (SKS)");
        btnNavSks.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSks.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavSksActionPerformed(evt);
            }
        });

        bgDokumen.add(btnNavKtp);
        btnNavKtp.setText("3. Kartu Tanda Penduduk (KTP)");
        btnNavKtp.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavKtp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavKtpActionPerformed(evt);
            }
        });

        bgDokumen.add(btnNavIjazah);
        btnNavIjazah.setText("4. Ijazah Terakhir");
        btnNavIjazah.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavIjazah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavIjazahActionPerformed(evt);
            }
        });

        bgDokumen.add(btnNavKk);
        btnNavKk.setText("5. Kartu Keluarga (KK)");
        btnNavKk.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavKk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavKkActionPerformed(evt);
            }
        });

        bgDokumen.add(btnNavAkta);
        btnNavAkta.setText("6. Akta Kelahiran");
        btnNavAkta.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavAkta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavAktaActionPerformed(evt);
            }
        });

        bgDokumen.add(btnNavSertifikat);
        btnNavSertifikat.setText("7. Sertifikat Kelulusan LPK");
        btnNavSertifikat.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSertifikat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavSertifikatActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelDaftarDokumenLayout = new javax.swing.GroupLayout(panelDaftarDokumen);
        panelDaftarDokumen.setLayout(panelDaftarDokumenLayout);
        panelDaftarDokumenLayout.setHorizontalGroup(
            panelDaftarDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarDokumenLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelDaftarDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPilihDokumen)
                    .addComponent(btnNavSkbn, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNavSks, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNavKtp, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNavIjazah, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNavKk, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNavAkta, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNavSertifikat, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        panelDaftarDokumenLayout.setVerticalGroup(
            panelDaftarDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarDokumenLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblPilihDokumen)
                .addGap(12, 12, 12)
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
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNavSertifikat)
                .addContainerGap(180, Short.MAX_VALUE))
        );

        lblNamaJenisDokumen.setText("Surat Keterangan Bebas Narkoba (SKBN)");

        lblStatusBadge.setText("Status: Belum Diunggah");

        lblNamaFile.setText("Nama File: -");

        lblInfoFile.setText("Format: -  |  Ukuran: -  |  Diunggah: -");

        lblPreviewKonten.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPreviewKonten.setText("Belum ada dokumen yang diunggah untuk kategori ini.");
        scrollPreview.setViewportView(lblPreviewKonten);

        btnUploadGanti.setText("Unggah / Ganti Dokumen");
        btnUploadGanti.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUploadGantiActionPerformed(evt);
            }
        });

        btnLihatFile.setText("Buka File Eksternal");
        btnLihatFile.setEnabled(false);
        btnLihatFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLihatFileActionPerformed(evt);
            }
        });

        btnHapusDokumen.setText("Hapus");
        btnHapusDokumen.setEnabled(false);
        btnHapusDokumen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusDokumenActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelDetailDokumenLayout = new javax.swing.GroupLayout(panelDetailDokumen);
        panelDetailDokumen.setLayout(panelDetailDokumenLayout);
        panelDetailDokumenLayout.setHorizontalGroup(
            panelDetailDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDetailDokumenLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelDetailDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollPreview)
                    .addGroup(panelDetailDokumenLayout.createSequentialGroup()
                        .addComponent(lblNamaJenisDokumen)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblStatusBadge))
                    .addGroup(panelDetailDokumenLayout.createSequentialGroup()
                        .addGroup(panelDetailDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNamaFile)
                            .addComponent(lblInfoFile))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panelDetailDokumenLayout.createSequentialGroup()
                        .addComponent(btnUploadGanti)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLihatFile)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 150, Short.MAX_VALUE)
                        .addComponent(btnHapusDokumen)))
                .addGap(16, 16, 16))
        );
        panelDetailDokumenLayout.setVerticalGroup(
            panelDetailDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDetailDokumenLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelDetailDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNamaJenisDokumen)
                    .addComponent(lblStatusBadge))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNamaFile)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblInfoFile)
                .addGap(12, 12, 12)
                .addComponent(scrollPreview)
                .addGap(12, 12, 12)
                .addGroup(panelDetailDokumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUploadGanti)
                    .addComponent(btnLihatFile)
                    .addComponent(btnHapusDokumen))
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(panelDaftarDokumen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(panelDetailDokumen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelDaftarDokumen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelDetailDokumen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnNavSkbnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavSkbnActionPerformed
        tampilkanDokumen("SKBN");
    }//GEN-LAST:event_btnNavSkbnActionPerformed

    private void btnNavSksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavSksActionPerformed
        tampilkanDokumen("SKS");
    }//GEN-LAST:event_btnNavSksActionPerformed

    private void btnNavKtpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavKtpActionPerformed
        tampilkanDokumen("KTP");
    }//GEN-LAST:event_btnNavKtpActionPerformed

    private void btnNavIjazahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavIjazahActionPerformed
        tampilkanDokumen("IJAZAH");
    }//GEN-LAST:event_btnNavIjazahActionPerformed

    private void btnNavKkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavKkActionPerformed
        tampilkanDokumen("KK");
    }//GEN-LAST:event_btnNavKkActionPerformed

    private void btnNavAktaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavAktaActionPerformed
        tampilkanDokumen("AKTA");
    }//GEN-LAST:event_btnNavAktaActionPerformed

    private void btnNavSertifikatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavSertifikatActionPerformed
        tampilkanDokumen("SERTIFIKAT");
    }//GEN-LAST:event_btnNavSertifikatActionPerformed

    private void btnUploadGantiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUploadGantiActionPerformed
        DokumenItem item = daftarDokumen.get(kodeAktif);
        if (item == null) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Berkas " + item.judulLengkap);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Berkas Dokumen (JPG, JPEG, PNG, PDF)", "jpg", "jpeg", "png", "pdf"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            String namaLower = file.getName().toLowerCase();
            boolean valid = namaLower.endsWith(".jpg") || namaLower.endsWith(".jpeg")
                    || namaLower.endsWith(".png") || namaLower.endsWith(".pdf");
            if (!valid) {
                JOptionPane.showMessageDialog(this,
                        "Ekstensi berkas yang diperbolehkan: JPG, JPEG, PNG, PDF",
                        "Format Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            setDokumenDariUpload(kodeAktif, file, "Menunggu Verifikasi");
        }
    }//GEN-LAST:event_btnUploadGantiActionPerformed

    private void btnLihatFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLihatFileActionPerformed
        DokumenItem item = daftarDokumen.get(kodeAktif);
        if (item == null || item.file == null || !item.file.exists()) return;

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(item.file);
            } else {
                JOptionPane.showMessageDialog(this, "Lokasi file: " + item.file.getAbsolutePath());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka file: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnLihatFileActionPerformed

    private void btnHapusDokumenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusDokumenActionPerformed
        DokumenItem item = daftarDokumen.get(kodeAktif);
        if (item == null || item.file == null) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus unggahan berkas \"" + item.file.getName() + "\"?",
                "Konfirmasi Hapus Dokumen", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            item.file = null;
            item.status = "Belum Diunggah";
            item.tanggalUpload = "-";
            perbaruiLabelTombolNavigasi(kodeAktif);
            tampilkanDokumen(kodeAktif);
        }
    }//GEN-LAST:event_btnHapusDokumenActionPerformed

    private void btnCetakSertifikatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakSertifikatActionPerformed
        btnNavSertifikat.setSelected(true);
        tampilkanDokumen("SERTIFIKAT");

        if (!sertifikatTersedia) {
            JOptionPane.showMessageDialog(this,
                    "Sertifikat belum diterbitkan oleh Admin LPK.",
                    "Informasi Sertifikat", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DokumenItem sertifikatItem = daftarDokumen.get("SERTIFIKAT");
        if (sertifikatItem != null && sertifikatItem.file != null && sertifikatItem.file.exists()) {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(sertifikatItem.file);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal membuka file sertifikat: " + ex.getMessage());
            }
            return;
        }

        JFileChooser saver = new JFileChooser();
        saver.setDialogTitle("Simpan & Cetak Sertifikat Kelulusan (PDF)");
        saver.setSelectedFile(new File("Sertifikat_" + namaSiswa.replaceAll("\\s+", "_") + ".pdf"));
        saver.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));

        if (saver.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = saver.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".pdf")) {
                target = new File(target.getAbsolutePath() + ".pdf");
            }
            try {
                eksporSertifikatPdf(target);
                setDokumenDariUpload("SERTIFIKAT", target, "Terverifikasi");
                int buka = JOptionPane.showConfirmDialog(this,
                        "Sertifikat PDF berhasil dibuat di:\n" + target.getAbsolutePath()
                        + "\n\nBuka file PDF sekarang untuk dicetak?",
                        "Cetak Sertifikat Berhasil", JOptionPane.YES_NO_OPTION);
                if (buka == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(target);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal membuat sertifikat PDF: " + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnCetakSertifikatActionPerformed

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgDokumen;
    private javax.swing.JButton btnCetakSertifikat;
    private javax.swing.JButton btnHapusDokumen;
    private javax.swing.JButton btnLihatFile;
    private javax.swing.JToggleButton btnNavAkta;
    private javax.swing.JToggleButton btnNavIjazah;
    private javax.swing.JToggleButton btnNavKk;
    private javax.swing.JToggleButton btnNavKtp;
    private javax.swing.JToggleButton btnNavSertifikat;
    private javax.swing.JToggleButton btnNavSkbn;
    private javax.swing.JToggleButton btnNavSks;
    private javax.swing.JButton btnUploadGanti;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblInfoFile;
    private javax.swing.JLabel lblJudulDokumen;
    private javax.swing.JLabel lblNamaFile;
    private javax.swing.JLabel lblNamaJenisDokumen;
    private javax.swing.JLabel lblPilihDokumen;
    private javax.swing.JLabel lblPreviewKonten;
    private javax.swing.JLabel lblStatusBadge;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JPanel panelDaftarDokumen;
    private javax.swing.JPanel panelDetailDokumen;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JScrollPane scrollPreview;
    // End of variables declaration//GEN-END:variables
}
