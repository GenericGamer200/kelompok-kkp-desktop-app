package com.kkp.app.siswa;

import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;

public class kuisionerSiswa extends javax.swing.JPanel {

    public static class HasilEvaluasiGuru {
        public final String namaGuru;
        public final int q1;
        public final int q2;
        public final int q3;
        public final int q4;
        public final String catatan;
        public final String waktuKirim;

        public HasilEvaluasiGuru(String namaGuru, int q1, int q2, int q3, int q4, String catatan, String waktuKirim) {
            this.namaGuru = namaGuru;
            this.q1 = q1;
            this.q2 = q2;
            this.q3 = q3;
            this.q4 = q4;
            this.catatan = catatan;
            this.waktuKirim = waktuKirim;
        }

        public double getRataRata() {
            return (q1 + q2 + q3 + q4) / 4.0;
        }
    }

    public static class HasilEvaluasiLpk {
        public int q1;
        public int q2;
        public int q3;
        public int q4;
        public String saranUmum;
        public String waktuKirim;

        public double getRataRata() {
            return (q1 + q2 + q3 + q4) / 4.0;
        }
    }

    private final Map<String, HasilEvaluasiGuru> riwayatGuru = new LinkedHashMap<>();
    private HasilEvaluasiLpk hasilLpkTersimpan = null;

    public kuisionerSiswa() {
        initComponents();
        pasangListenerSkor();
        perbaruiStatusDanSkor();
    }

    public void setDaftarGuru(List<String> daftarGuru) {
        cmbPilihGuru.removeAllItems();
        if (daftarGuru != null) {
            for (String guru : daftarGuru) {
                cmbPilihGuru.addItem(guru);
            }
        }
        muatPenilaianGuruTerpilih();
    }

    public HasilEvaluasiLpk getHasilEvaluasiLpk() {
        return hasilLpkTersimpan;
    }

    public Map<String, HasilEvaluasiGuru> getRiwayatEvaluasiGuru() {
        return riwayatGuru;
    }

    private void pasangListenerSkor() {
        ActionListener listener = e -> perbaruiStatusDanSkor();
        JRadioButton[] semuaRadio = new JRadioButton[]{
            rbLpk1_1, rbLpk1_2, rbLpk1_3, rbLpk1_4, rbLpk1_5,
            rbLpk2_1, rbLpk2_2, rbLpk2_3, rbLpk2_4, rbLpk2_5,
            rbLpk3_1, rbLpk3_2, rbLpk3_3, rbLpk3_4, rbLpk3_5,
            rbLpk4_1, rbLpk4_2, rbLpk4_3, rbLpk4_4, rbLpk4_5,
            rbGuru1_1, rbGuru1_2, rbGuru1_3, rbGuru1_4, rbGuru1_5,
            rbGuru2_1, rbGuru2_2, rbGuru2_3, rbGuru2_4, rbGuru2_5,
            rbGuru3_1, rbGuru3_2, rbGuru3_3, rbGuru3_4, rbGuru3_5,
            rbGuru4_1, rbGuru4_2, rbGuru4_3, rbGuru4_4, rbGuru4_5
        };
        for (JRadioButton rb : semuaRadio) {
            rb.addActionListener(listener);
        }
    }

    private int ambilSkor(JRadioButton r1, JRadioButton r2, JRadioButton r3, JRadioButton r4, JRadioButton r5) {
        if (r1.isSelected()) return 1;
        if (r2.isSelected()) return 2;
        if (r3.isSelected()) return 3;
        if (r4.isSelected()) return 4;
        if (r5.isSelected()) return 5;
        return 0;
    }

    private void pilihSkor(ButtonGroup group, int skor, JRadioButton r1, JRadioButton r2, JRadioButton r3, JRadioButton r4, JRadioButton r5) {
        group.clearSelection();
        switch (skor) {
            case 1:
                r1.setSelected(true);
                break;
            case 2:
                r2.setSelected(true);
                break;
            case 3:
                r3.setSelected(true);
                break;
            case 4:
                r4.setSelected(true);
                break;
            case 5:
                r5.setSelected(true);
                break;
            default:
                break;
        }
    }

    private void perbaruiStatusDanSkor() {
        int l1 = ambilSkor(rbLpk1_1, rbLpk1_2, rbLpk1_3, rbLpk1_4, rbLpk1_5);
        int l2 = ambilSkor(rbLpk2_1, rbLpk2_2, rbLpk2_3, rbLpk2_4, rbLpk2_5);
        int l3 = ambilSkor(rbLpk3_1, rbLpk3_2, rbLpk3_3, rbLpk3_4, rbLpk3_5);
        int l4 = ambilSkor(rbLpk4_1, rbLpk4_2, rbLpk4_3, rbLpk4_4, rbLpk4_5);

        int g1 = ambilSkor(rbGuru1_1, rbGuru1_2, rbGuru1_3, rbGuru1_4, rbGuru1_5);
        int g2 = ambilSkor(rbGuru2_1, rbGuru2_2, rbGuru2_3, rbGuru2_4, rbGuru2_5);
        int g3 = ambilSkor(rbGuru3_1, rbGuru3_2, rbGuru3_3, rbGuru3_4, rbGuru3_5);
        int g4 = ambilSkor(rbGuru4_1, rbGuru4_2, rbGuru4_3, rbGuru4_4, rbGuru4_5);

        String teksLpk = (l1 > 0 && l2 > 0 && l3 > 0 && l4 > 0)
                ? String.format("%.2f / 5.0", (l1 + l2 + l3 + l4) / 4.0)
                : "- / 5.0";

        String teksGuru = (g1 > 0 && g2 > 0 && g3 > 0 && g4 > 0)
                ? String.format("%.2f / 5.0", (g1 + g2 + g3 + g4) / 4.0)
                : "- / 5.0";

        lblRataRata.setText("Ringkasan Skor: LPK " + teksLpk + "  |  Guru Terpilih " + teksGuru);
    }

    private void muatPenilaianGuruTerpilih() {
        Object terpilih = cmbPilihGuru.getSelectedItem();
        if (terpilih == null) return;
        String namaGuru = terpilih.toString();

        HasilEvaluasiGuru data = riwayatGuru.get(namaGuru);
        if (data != null) {
            pilihSkor(bgGuru1, data.q1, rbGuru1_1, rbGuru1_2, rbGuru1_3, rbGuru1_4, rbGuru1_5);
            pilihSkor(bgGuru2, data.q2, rbGuru2_1, rbGuru2_2, rbGuru2_3, rbGuru2_4, rbGuru2_5);
            pilihSkor(bgGuru3, data.q3, rbGuru3_1, rbGuru3_2, rbGuru3_3, rbGuru3_4, rbGuru3_5);
            pilihSkor(bgGuru4, data.q4, rbGuru4_1, rbGuru4_2, rbGuru4_3, rbGuru4_4, rbGuru4_5);
            lblStatusGuruTerpilih.setText("Sudah Dinilai (" + data.waktuKirim + ")");
        } else {
            bgGuru1.clearSelection();
            bgGuru2.clearSelection();
            bgGuru3.clearSelection();
            bgGuru4.clearSelection();
            lblStatusGuruTerpilih.setText("Belum Dinilai");
        }
        perbaruiStatusDanSkor();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgLpk1 = new javax.swing.ButtonGroup();
        bgLpk2 = new javax.swing.ButtonGroup();
        bgLpk3 = new javax.swing.ButtonGroup();
        bgLpk4 = new javax.swing.ButtonGroup();
        bgGuru1 = new javax.swing.ButtonGroup();
        bgGuru2 = new javax.swing.ButtonGroup();
        bgGuru3 = new javax.swing.ButtonGroup();
        bgGuru4 = new javax.swing.ButtonGroup();
        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        lblStatusIsi = new javax.swing.JLabel();
        scrollKonten = new javax.swing.JScrollPane();
        panelBody = new javax.swing.JPanel();
        panelEvaluasiLpk = new javax.swing.JPanel();
        lblSectionLpk = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        lblLpkQ1 = new javax.swing.JLabel();
        rbLpk1_1 = new javax.swing.JRadioButton();
        rbLpk1_2 = new javax.swing.JRadioButton();
        rbLpk1_3 = new javax.swing.JRadioButton();
        rbLpk1_4 = new javax.swing.JRadioButton();
        rbLpk1_5 = new javax.swing.JRadioButton();
        lblLpkQ2 = new javax.swing.JLabel();
        rbLpk2_1 = new javax.swing.JRadioButton();
        rbLpk2_2 = new javax.swing.JRadioButton();
        rbLpk2_3 = new javax.swing.JRadioButton();
        rbLpk2_4 = new javax.swing.JRadioButton();
        rbLpk2_5 = new javax.swing.JRadioButton();
        lblLpkQ3 = new javax.swing.JLabel();
        rbLpk3_1 = new javax.swing.JRadioButton();
        rbLpk3_2 = new javax.swing.JRadioButton();
        rbLpk3_3 = new javax.swing.JRadioButton();
        rbLpk3_4 = new javax.swing.JRadioButton();
        rbLpk3_5 = new javax.swing.JRadioButton();
        lblLpkQ4 = new javax.swing.JLabel();
        rbLpk4_1 = new javax.swing.JRadioButton();
        rbLpk4_2 = new javax.swing.JRadioButton();
        rbLpk4_3 = new javax.swing.JRadioButton();
        rbLpk4_4 = new javax.swing.JRadioButton();
        rbLpk4_5 = new javax.swing.JRadioButton();
        panelEvaluasiGuru = new javax.swing.JPanel();
        lblSectionGuru = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        lblPilihGuru = new javax.swing.JLabel();
        cmbPilihGuru = new javax.swing.JComboBox<>();
        lblStatusGuruTerpilih = new javax.swing.JLabel();
        lblGuruQ1 = new javax.swing.JLabel();
        rbGuru1_1 = new javax.swing.JRadioButton();
        rbGuru1_2 = new javax.swing.JRadioButton();
        rbGuru1_3 = new javax.swing.JRadioButton();
        rbGuru1_4 = new javax.swing.JRadioButton();
        rbGuru1_5 = new javax.swing.JRadioButton();
        lblGuruQ2 = new javax.swing.JLabel();
        rbGuru2_1 = new javax.swing.JRadioButton();
        rbGuru2_2 = new javax.swing.JRadioButton();
        rbGuru2_3 = new javax.swing.JRadioButton();
        rbGuru2_4 = new javax.swing.JRadioButton();
        rbGuru2_5 = new javax.swing.JRadioButton();
        lblGuruQ3 = new javax.swing.JLabel();
        rbGuru3_1 = new javax.swing.JRadioButton();
        rbGuru3_2 = new javax.swing.JRadioButton();
        rbGuru3_3 = new javax.swing.JRadioButton();
        rbGuru3_4 = new javax.swing.JRadioButton();
        rbGuru3_5 = new javax.swing.JRadioButton();
        lblGuruQ4 = new javax.swing.JLabel();
        rbGuru4_1 = new javax.swing.JRadioButton();
        rbGuru4_2 = new javax.swing.JRadioButton();
        rbGuru4_3 = new javax.swing.JRadioButton();
        rbGuru4_4 = new javax.swing.JRadioButton();
        rbGuru4_5 = new javax.swing.JRadioButton();
        panelSaranAksi = new javax.swing.JPanel();
        lblSaran = new javax.swing.JLabel();
        scrollSaran = new javax.swing.JScrollPane();
        txtSaran = new javax.swing.JTextArea();
        lblRataRata = new javax.swing.JLabel();
        btnReset = new javax.swing.JButton();
        btnKirimKuisioner = new javax.swing.JButton();

        lblJudul.setText("KUISIONER EVALUASI LPK & GURU PENGAJAR");

        lblSubJudul.setText("Berikan penilaian objektif untuk peningkatan mutu pelatihan dan pengajaran (Skala 1 = Sangat Kurang, 5 = Sangat Baik)");

        lblStatusIsi.setText("Status: Belum Dikirim");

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
                .addComponent(lblStatusIsi)
                .addGap(16, 16, 16))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblStatusIsi)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubJudul)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblSectionLpk.setText("A. PENILAIAN FASILITAS & PELAYANAN LPK");

        lblLpkQ1.setText("1. Kenyamanan ruang kelas, asrama, dan fasilitas belajar");

        bgLpk1.add(rbLpk1_1);
        rbLpk1_1.setText("1");

        bgLpk1.add(rbLpk1_2);
        rbLpk1_2.setText("2");

        bgLpk1.add(rbLpk1_3);
        rbLpk1_3.setText("3");

        bgLpk1.add(rbLpk1_4);
        rbLpk1_4.setText("4");

        bgLpk1.add(rbLpk1_5);
        rbLpk1_5.setText("5");

        lblLpkQ2.setText("2. Kelengkapan modul pembelajaran Bahasa Jepang (N5 & N4)");

        bgLpk2.add(rbLpk2_1);
        rbLpk2_1.setText("1");

        bgLpk2.add(rbLpk2_2);
        rbLpk2_2.setText("2");

        bgLpk2.add(rbLpk2_3);
        rbLpk2_3.setText("3");

        bgLpk2.add(rbLpk2_4);
        rbLpk2_4.setText("4");

        bgLpk2.add(rbLpk2_5);
        rbLpk2_5.setText("5");

        lblLpkQ3.setText("3. Kecepatan pelayanan administrasi, dokumen & informasi");

        bgLpk3.add(rbLpk3_1);
        rbLpk3_1.setText("1");

        bgLpk3.add(rbLpk3_2);
        rbLpk3_2.setText("2");

        bgLpk3.add(rbLpk3_3);
        rbLpk3_3.setText("3");

        bgLpk3.add(rbLpk3_4);
        rbLpk3_4.setText("4");

        bgLpk3.add(rbLpk3_5);
        rbLpk3_5.setText("5");

        lblLpkQ4.setText("4. Kesiapan pembekalan fisik, mental & pelatihan industri");

        bgLpk4.add(rbLpk4_1);
        rbLpk4_1.setText("1");

        bgLpk4.add(rbLpk4_2);
        rbLpk4_2.setText("2");

        bgLpk4.add(rbLpk4_3);
        rbLpk4_3.setText("3");

        bgLpk4.add(rbLpk4_4);
        rbLpk4_4.setText("4");

        bgLpk4.add(rbLpk4_5);
        rbLpk4_5.setText("5");

        javax.swing.GroupLayout panelEvaluasiLpkLayout = new javax.swing.GroupLayout(panelEvaluasiLpk);
        panelEvaluasiLpk.setLayout(panelEvaluasiLpkLayout);
        panelEvaluasiLpkLayout.setHorizontalGroup(
            panelEvaluasiLpkLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelEvaluasiLpkLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelEvaluasiLpkLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSectionLpk)
                    .addComponent(jSeparator1)
                    .addGroup(panelEvaluasiLpkLayout.createSequentialGroup()
                        .addGroup(panelEvaluasiLpkLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblLpkQ1)
                            .addComponent(lblLpkQ2)
                            .addComponent(lblLpkQ3)
                            .addComponent(lblLpkQ4))
                        .addGap(24, 24, 24)
                        .addGroup(panelEvaluasiLpkLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelEvaluasiLpkLayout.createSequentialGroup()
                                .addComponent(rbLpk1_1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk1_2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk1_3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk1_4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk1_5))
                            .addGroup(panelEvaluasiLpkLayout.createSequentialGroup()
                                .addComponent(rbLpk2_1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk2_2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk2_3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk2_4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk2_5))
                            .addGroup(panelEvaluasiLpkLayout.createSequentialGroup()
                                .addComponent(rbLpk3_1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk3_2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk3_3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk3_4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk3_5))
                            .addGroup(panelEvaluasiLpkLayout.createSequentialGroup()
                                .addComponent(rbLpk4_1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk4_2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk4_3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk4_4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbLpk4_5)))))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        panelEvaluasiLpkLayout.setVerticalGroup(
            panelEvaluasiLpkLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelEvaluasiLpkLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblSectionLpk)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelEvaluasiLpkLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLpkQ1)
                    .addComponent(rbLpk1_1)
                    .addComponent(rbLpk1_2)
                    .addComponent(rbLpk1_3)
                    .addComponent(rbLpk1_4)
                    .addComponent(rbLpk1_5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelEvaluasiLpkLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLpkQ2)
                    .addComponent(rbLpk2_1)
                    .addComponent(rbLpk2_2)
                    .addComponent(rbLpk2_3)
                    .addComponent(rbLpk2_4)
                    .addComponent(rbLpk2_5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelEvaluasiLpkLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLpkQ3)
                    .addComponent(rbLpk3_1)
                    .addComponent(rbLpk3_2)
                    .addComponent(rbLpk3_3)
                    .addComponent(rbLpk3_4)
                    .addComponent(rbLpk3_5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelEvaluasiLpkLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLpkQ4)
                    .addComponent(rbLpk4_1)
                    .addComponent(rbLpk4_2)
                    .addComponent(rbLpk4_3)
                    .addComponent(rbLpk4_4)
                    .addComponent(rbLpk4_5))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblSectionGuru.setText("B. PENILAIAN KINERJA GURU PENGAJAR");

        lblPilihGuru.setText("Pilih Guru / Pengajar:");

        cmbPilihGuru.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tanaka Sensei - Bahasa Jepang N5", "Sato Sensei - Bahasa Jepang N4 & Kaiwa", "Hendra Saputra - Budaya & Etos Kerja Jepang" }));
        cmbPilihGuru.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbPilihGuruActionPerformed(evt);
            }
        });

        lblStatusGuruTerpilih.setText("Belum Dinilai");

        lblGuruQ1.setText("1. Kejelasan penyampaian materi & tata bahasa (Bunpou)");

        bgGuru1.add(rbGuru1_1);
        rbGuru1_1.setText("1");

        bgGuru1.add(rbGuru1_2);
        rbGuru1_2.setText("2");

        bgGuru1.add(rbGuru1_3);
        rbGuru1_3.setText("3");

        bgGuru1.add(rbGuru1_4);
        rbGuru1_4.setText("4");

        bgGuru1.add(rbGuru1_5);
        rbGuru1_5.setText("5");

        lblGuruQ2.setText("2. Interaktivitas latihan percakapan (Kaiwa) & pendengaran");

        bgGuru2.add(rbGuru2_1);
        rbGuru2_1.setText("1");

        bgGuru2.add(rbGuru2_2);
        rbGuru2_2.setText("2");

        bgGuru2.add(rbGuru2_3);
        rbGuru2_3.setText("3");

        bgGuru2.add(rbGuru2_4);
        rbGuru2_4.setText("4");

        bgGuru2.add(rbGuru2_5);
        rbGuru2_5.setText("5");

        lblGuruQ3.setText("3. Kedisiplinan waktu mengajar & respons terhadap pertanyaan");

        bgGuru3.add(rbGuru3_1);
        rbGuru3_1.setText("1");

        bgGuru3.add(rbGuru3_2);
        rbGuru3_2.setText("2");

        bgGuru3.add(rbGuru3_3);
        rbGuru3_3.setText("3");

        bgGuru3.add(rbGuru3_4);
        rbGuru3_4.setText("4");

        bgGuru3.add(rbGuru3_5);
        rbGuru3_5.setText("5");

        lblGuruQ4.setText("4. Objektivitas evaluasi tugas dan umpan balik kemajuan siswa");

        bgGuru4.add(rbGuru4_1);
        rbGuru4_1.setText("1");

        bgGuru4.add(rbGuru4_2);
        rbGuru4_2.setText("2");

        bgGuru4.add(rbGuru4_3);
        rbGuru4_3.setText("3");

        bgGuru4.add(rbGuru4_4);
        rbGuru4_4.setText("4");

        bgGuru4.add(rbGuru4_5);
        rbGuru4_5.setText("5");

        javax.swing.GroupLayout panelEvaluasiGuruLayout = new javax.swing.GroupLayout(panelEvaluasiGuru);
        panelEvaluasiGuru.setLayout(panelEvaluasiGuruLayout);
        panelEvaluasiGuruLayout.setHorizontalGroup(
            panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelEvaluasiGuruLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSectionGuru)
                    .addComponent(jSeparator2)
                    .addGroup(panelEvaluasiGuruLayout.createSequentialGroup()
                        .addComponent(lblPilihGuru)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbPilihGuru, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblStatusGuruTerpilih))
                    .addGroup(panelEvaluasiGuruLayout.createSequentialGroup()
                        .addGroup(panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblGuruQ1)
                            .addComponent(lblGuruQ2)
                            .addComponent(lblGuruQ3)
                            .addComponent(lblGuruQ4))
                        .addGap(24, 24, 24)
                        .addGroup(panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelEvaluasiGuruLayout.createSequentialGroup()
                                .addComponent(rbGuru1_1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru1_2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru1_3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru1_4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru1_5))
                            .addGroup(panelEvaluasiGuruLayout.createSequentialGroup()
                                .addComponent(rbGuru2_1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru2_2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru2_3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru2_4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru2_5))
                            .addGroup(panelEvaluasiGuruLayout.createSequentialGroup()
                                .addComponent(rbGuru3_1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru3_2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru3_3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru3_4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru3_5))
                            .addGroup(panelEvaluasiGuruLayout.createSequentialGroup()
                                .addComponent(rbGuru4_1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru4_2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru4_3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru4_4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGuru4_5)))))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        panelEvaluasiGuruLayout.setVerticalGroup(
            panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelEvaluasiGuruLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblSectionGuru)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPilihGuru)
                    .addComponent(cmbPilihGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStatusGuruTerpilih))
                .addGap(10, 10, 10)
                .addGroup(panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGuruQ1)
                    .addComponent(rbGuru1_1)
                    .addComponent(rbGuru1_2)
                    .addComponent(rbGuru1_3)
                    .addComponent(rbGuru1_4)
                    .addComponent(rbGuru1_5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGuruQ2)
                    .addComponent(rbGuru2_1)
                    .addComponent(rbGuru2_2)
                    .addComponent(rbGuru2_3)
                    .addComponent(rbGuru2_4)
                    .addComponent(rbGuru2_5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGuruQ3)
                    .addComponent(rbGuru3_1)
                    .addComponent(rbGuru3_2)
                    .addComponent(rbGuru3_3)
                    .addComponent(rbGuru3_4)
                    .addComponent(rbGuru3_5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelEvaluasiGuruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGuruQ4)
                    .addComponent(rbGuru4_1)
                    .addComponent(rbGuru4_2)
                    .addComponent(rbGuru4_3)
                    .addComponent(rbGuru4_4)
                    .addComponent(rbGuru4_5))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblSaran.setText("C. KRITIK & SARAN MEMBANGUN (UNTUK LPK MAUPUN GURU)");

        txtSaran.setColumns(20);
        txtSaran.setLineWrap(true);
        txtSaran.setRows(3);
        txtSaran.setWrapStyleWord(true);
        scrollSaran.setViewportView(txtSaran);

        lblRataRata.setText("Ringkasan Skor: LPK - / 5.0  |  Guru Terpilih - / 5.0");

        btnReset.setText("Reset Pilihan");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        btnKirimKuisioner.setText("Kirim Penilaian");
        btnKirimKuisioner.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKirimKuisionerActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelSaranAksiLayout = new javax.swing.GroupLayout(panelSaranAksi);
        panelSaranAksi.setLayout(panelSaranAksiLayout);
        panelSaranAksiLayout.setHorizontalGroup(
            panelSaranAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSaranAksiLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelSaranAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollSaran)
                    .addGroup(panelSaranAksiLayout.createSequentialGroup()
                        .addComponent(lblSaran)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panelSaranAksiLayout.createSequentialGroup()
                        .addComponent(lblRataRata)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnReset)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnKirimKuisioner)))
                .addGap(12, 12, 12))
        );
        panelSaranAksiLayout.setVerticalGroup(
            panelSaranAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSaranAksiLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblSaran)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollSaran, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(panelSaranAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRataRata)
                    .addComponent(btnReset)
                    .addComponent(btnKirimKuisioner))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelBodyLayout = new javax.swing.GroupLayout(panelBody);
        panelBody.setLayout(panelBodyLayout);
        panelBodyLayout.setHorizontalGroup(
            panelBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBodyLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelEvaluasiLpk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelEvaluasiGuru, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelSaranAksi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        panelBodyLayout.setVerticalGroup(
            panelBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBodyLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(panelEvaluasiLpk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(panelEvaluasiGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(panelSaranAksi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        scrollKonten.setViewportView(panelBody);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(scrollKonten)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollKonten))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cmbPilihGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPilihGuruActionPerformed
        muatPenilaianGuruTerpilih();
    }//GEN-LAST:event_cmbPilihGuruActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        bgLpk1.clearSelection();
        bgLpk2.clearSelection();
        bgLpk3.clearSelection();
        bgLpk4.clearSelection();
        bgGuru1.clearSelection();
        bgGuru2.clearSelection();
        bgGuru3.clearSelection();
        bgGuru4.clearSelection();
        txtSaran.setText("");
        perbaruiStatusDanSkor();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnKirimKuisionerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKirimKuisionerActionPerformed
        int l1 = ambilSkor(rbLpk1_1, rbLpk1_2, rbLpk1_3, rbLpk1_4, rbLpk1_5);
        int l2 = ambilSkor(rbLpk2_1, rbLpk2_2, rbLpk2_3, rbLpk2_4, rbLpk2_5);
        int l3 = ambilSkor(rbLpk3_1, rbLpk3_2, rbLpk3_3, rbLpk3_4, rbLpk3_5);
        int l4 = ambilSkor(rbLpk4_1, rbLpk4_2, rbLpk4_3, rbLpk4_4, rbLpk4_5);

        int g1 = ambilSkor(rbGuru1_1, rbGuru1_2, rbGuru1_3, rbGuru1_4, rbGuru1_5);
        int g2 = ambilSkor(rbGuru2_1, rbGuru2_2, rbGuru2_3, rbGuru2_4, rbGuru2_5);
        int g3 = ambilSkor(rbGuru3_1, rbGuru3_2, rbGuru3_3, rbGuru3_4, rbGuru3_5);
        int g4 = ambilSkor(rbGuru4_1, rbGuru4_2, rbGuru4_3, rbGuru4_4, rbGuru4_5);

        if (l1 == 0 || l2 == 0 || l3 == 0 || l4 == 0) {
            JOptionPane.showMessageDialog(this,
                    "Lengkapi seluruh indikator penilaian fasilitas & pelayanan LPK (skor 1 - 5).",
                    "Penilaian LPK Belum Lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (g1 == 0 || g2 == 0 || g3 == 0 || g4 == 0) {
            JOptionPane.showMessageDialog(this,
                    "Lengkapi seluruh indikator penilaian guru yang dipilih (skor 1 - 5).",
                    "Penilaian Guru Belum Lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String guruTerpilih = (cmbPilihGuru.getSelectedItem() != null)
                ? cmbPilihGuru.getSelectedItem().toString()
                : "Guru Pengajar";
        String waktu = new SimpleDateFormat("dd MMM yyyy HH:mm").format(new Date());
        String saran = txtSaran.getText().trim();

        HasilEvaluasiLpk evaluasiLpk = new HasilEvaluasiLpk();
        evaluasiLpk.q1 = l1;
        evaluasiLpk.q2 = l2;
        evaluasiLpk.q3 = l3;
        evaluasiLpk.q4 = l4;
        evaluasiLpk.saranUmum = saran;
        evaluasiLpk.waktuKirim = waktu;
        this.hasilLpkTersimpan = evaluasiLpk;

        HasilEvaluasiGuru evaluasiGuru = new HasilEvaluasiGuru(guruTerpilih, g1, g2, g3, g4, saran, waktu);
        riwayatGuru.put(guruTerpilih, evaluasiGuru);

        lblStatusIsi.setText("Status: Terkirim (" + riwayatGuru.size() + " guru dinilai)");
        lblStatusGuruTerpilih.setText("Sudah Dinilai (" + waktu + ")");
        perbaruiStatusDanSkor();

        JOptionPane.showMessageDialog(this,
                String.format("Terima kasih! Penilaian berhasil disimpan.\nRata-rata LPK: %.2f / 5.0\nRata-rata %s: %.2f / 5.0",
                        evaluasiLpk.getRataRata(), guruTerpilih, evaluasiGuru.getRataRata()),
                "Kuisioner Tersimpan", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnKirimKuisionerActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgGuru1;
    private javax.swing.ButtonGroup bgGuru2;
    private javax.swing.ButtonGroup bgGuru3;
    private javax.swing.ButtonGroup bgGuru4;
    private javax.swing.ButtonGroup bgLpk1;
    private javax.swing.ButtonGroup bgLpk2;
    private javax.swing.ButtonGroup bgLpk3;
    private javax.swing.ButtonGroup bgLpk4;
    private javax.swing.JButton btnKirimKuisioner;
    private javax.swing.JButton btnReset;
    private javax.swing.JComboBox<String> cmbPilihGuru;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lblGuruQ1;
    private javax.swing.JLabel lblGuruQ2;
    private javax.swing.JLabel lblGuruQ3;
    private javax.swing.JLabel lblGuruQ4;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblLpkQ1;
    private javax.swing.JLabel lblLpkQ2;
    private javax.swing.JLabel lblLpkQ3;
    private javax.swing.JLabel lblLpkQ4;
    private javax.swing.JLabel lblPilihGuru;
    private javax.swing.JLabel lblRataRata;
    private javax.swing.JLabel lblSaran;
    private javax.swing.JLabel lblSectionGuru;
    private javax.swing.JLabel lblSectionLpk;
    private javax.swing.JLabel lblStatusGuruTerpilih;
    private javax.swing.JLabel lblStatusIsi;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JPanel panelBody;
    private javax.swing.JPanel panelEvaluasiGuru;
    private javax.swing.JPanel panelEvaluasiLpk;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelSaranAksi;
    private javax.swing.JRadioButton rbGuru1_1;
    private javax.swing.JRadioButton rbGuru1_2;
    private javax.swing.JRadioButton rbGuru1_3;
    private javax.swing.JRadioButton rbGuru1_4;
    private javax.swing.JRadioButton rbGuru1_5;
    private javax.swing.JRadioButton rbGuru2_1;
    private javax.swing.JRadioButton rbGuru2_2;
    private javax.swing.JRadioButton rbGuru2_3;
    private javax.swing.JRadioButton rbGuru2_4;
    private javax.swing.JRadioButton rbGuru2_5;
    private javax.swing.JRadioButton rbGuru3_1;
    private javax.swing.JRadioButton rbGuru3_2;
    private javax.swing.JRadioButton rbGuru3_3;
    private javax.swing.JRadioButton rbGuru3_4;
    private javax.swing.JRadioButton rbGuru3_5;
    private javax.swing.JRadioButton rbGuru4_1;
    private javax.swing.JRadioButton rbGuru4_2;
    private javax.swing.JRadioButton rbGuru4_3;
    private javax.swing.JRadioButton rbGuru4_4;
    private javax.swing.JRadioButton rbGuru4_5;
    private javax.swing.JRadioButton rbLpk1_1;
    private javax.swing.JRadioButton rbLpk1_2;
    private javax.swing.JRadioButton rbLpk1_3;
    private javax.swing.JRadioButton rbLpk1_4;
    private javax.swing.JRadioButton rbLpk1_5;
    private javax.swing.JRadioButton rbLpk2_1;
    private javax.swing.JRadioButton rbLpk2_2;
    private javax.swing.JRadioButton rbLpk2_3;
    private javax.swing.JRadioButton rbLpk2_4;
    private javax.swing.JRadioButton rbLpk2_5;
    private javax.swing.JRadioButton rbLpk3_1;
    private javax.swing.JRadioButton rbLpk3_2;
    private javax.swing.JRadioButton rbLpk3_3;
    private javax.swing.JRadioButton rbLpk3_4;
    private javax.swing.JRadioButton rbLpk3_5;
    private javax.swing.JRadioButton rbLpk4_1;
    private javax.swing.JRadioButton rbLpk4_2;
    private javax.swing.JRadioButton rbLpk4_3;
    private javax.swing.JRadioButton rbLpk4_4;
    private javax.swing.JRadioButton rbLpk4_5;
    private javax.swing.JScrollPane scrollKonten;
    private javax.swing.JScrollPane scrollSaran;
    private javax.swing.JTextArea txtSaran;
    // End of variables declaration//GEN-END:variables
}