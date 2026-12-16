package Controller;

import Database.Koneksi;
import Model.Siswa;
import com.toedter.calendar.JDateChooser;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

public class SiswaController {

    public String formatTanggal(JDateChooser dc) {
        if (dc.getDate() == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd").format(dc.getDate());
    }

    public String simpanFile(File fileAsal, String idReg, String jenisDokumen) {
        if (fileAsal == null || !fileAsal.exists()) return "";
        try {
            File folder = new File("uploads/dokumen/" + idReg);
            if (!folder.exists()) folder.mkdirs();

            String namaAsli = fileAsal.getName();
            String ext = namaAsli.substring(namaAsli.lastIndexOf("."));
            File tujuan = new File(folder, jenisDokumen + ext);

            Files.copy(fileAsal.toPath(), tujuan.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return tujuan.getPath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public String generateIdPendaftaran() {
        String sql = "SELECT COUNT(*) FROM siswa";
        Connection conn = Koneksi.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return String.format("REG-%03d", rs.getInt(1) + 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "REG-001";
    }

    public boolean simpanPendaftaran(Siswa s) {
        String sql = "INSERT INTO siswa ("
                + "id_pendaftaran, nama_lengkap, no_telp, nik, alamat, tempat_lahir, tanggal_lahir, no_kk, jenis_kelamin, agama, "
                + "nama_sekolah, jenjang_pendidikan, jurusan, no_ijazah, nisn, tanggal_ijazah, tahun_lulus, alamat_sekolah, "
                + "nama_ibu, telp_ibu, email_ibu, alamat_ibu, status_ibu, tgl_lahir_ibu, kk_ibu, pekerjaan_ibu, penghasilan_ibu, "
                + "nama_ayah, telp_ayah, email_ayah, alamat_ayah, status_ayah, tgl_lahir_ayah, kk_ayah, pekerjaan_ayah, penghasilan_ayah, "
                + "jenis_pendaftaran, nama_lpk_sebelumnya, pendidikan_sebelumnya, paket_pembelajaran, program, ukuran_baju, fasilitas, "
                + "path_skbn, path_sks, path_ktp, path_ijazah, path_kk, path_akta"
                + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getIdPendaftaran());
            ps.setString(2, s.getNamaLengkap());
            ps.setString(3, s.getNoTelp());
            ps.setString(4, s.getNik());
            ps.setString(5, s.getAlamat());
            ps.setString(6, s.getTempatLahir());
            ps.setString(7, s.getTanggalLahir());
            ps.setString(8, s.getNoKk());
            ps.setString(9, s.getJenisKelamin());
            ps.setString(10, s.getAgama());

            ps.setString(11, s.getNamaSekolah());
            ps.setString(12, s.getJenjangPendidikan());
            ps.setString(13, s.getJurusan());
            ps.setString(14, s.getNoIjazah());
            ps.setString(15, s.getNisn());
            ps.setString(16, s.getTanggalIjazah());
            ps.setString(17, s.getTahunLulus());
            ps.setString(18, s.getAlamatSekolah());

            ps.setString(19, s.getNamaIbu());
            ps.setString(20, s.getTelpIbu());
            ps.setString(21, s.getEmailIbu());
            ps.setString(22, s.getAlamatIbu());
            ps.setString(23, s.getStatusIbu());
            ps.setString(24, s.getTglLahirIbu());
            ps.setString(25, s.getKkIbu());
            ps.setString(26, s.getPekerjaanIbu());
            ps.setString(27, s.getPenghasilanIbu());

            ps.setString(28, s.getNamaAyah());
            ps.setString(29, s.getTelpAyah());
            ps.setString(30, s.getEmailAyah());
            ps.setString(31, s.getAlamatAyah());
            ps.setString(32, s.getStatusAyah());
            ps.setString(33, s.getTglLahirAyah());
            ps.setString(34, s.getKkAyah());
            ps.setString(35, s.getPekerjaanAyah());
            ps.setString(36, s.getPenghasilanAyah());

            ps.setString(37, s.getJenisPendaftaran());
            ps.setString(38, s.getNamaLpkSebelumnya());
            ps.setString(39, s.getPendidikanSebelumnya());
            ps.setString(40, s.getPaketPembelajaran());
            ps.setString(41, s.getProgram());
            ps.setString(42, s.getUkuranBaju());
            ps.setString(43, s.getFasilitas());

            ps.setString(44, s.getPathSkbn());
            ps.setString(45, s.getPathSks());
            ps.setString(46, s.getPathKtp());
            ps.setString(47, s.getPathIjazah());
            ps.setString(48, s.getPathKk());
            ps.setString(49, s.getPathAkta());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Map<String, String> getStatistikSiswa() {
        Map<String, String> stats = new HashMap<>();
        stats.put("total_pendaftar", "0");
        stats.put("total_lulus", "0");
        stats.put("total_pemasukan", "Rp 0");

        Connection conn = Koneksi.getConnection();
        try (Statement st = conn.createStatement()) {
            try (ResultSet rs1 = st.executeQuery("SELECT COUNT(*) FROM siswa")) {
                if (rs1.next()) stats.put("total_pendaftar", String.valueOf(rs1.getInt(1)));
            }
            try (ResultSet rs2 = st.executeQuery("SELECT COUNT(*) FROM siswa WHERE status_pembayaran = 'Lunas'")) {
                if (rs2.next()) stats.put("total_lulus", String.valueOf(rs2.getInt(1)));
            }
            try (ResultSet rs3 = st.executeQuery("SELECT COALESCE(SUM(nominal), 0) FROM pembayaran")) {
                if (rs3.next()) {
                    NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                    rupiah.setMaximumFractionDigits(0);
                    stats.put("total_pemasukan", rupiah.format(rs3.getDouble(1)));
                }
            } catch (SQLException ignored) {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stats;
    }

    public DefaultTableModel getTabelPendaftaranTerbaru() {
        String[] kolom = {"ID Daftar", "Nama Lengkap", "Program", "Paket", "Status Bayar"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        String sql = "SELECT id_pendaftaran, nama_lengkap, program, paket_pembelajaran, status_pembayaran "
                   + "FROM siswa ORDER BY created_at DESC LIMIT 10";
        Connection conn = Koneksi.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_pendaftaran"),
                    rs.getString("nama_lengkap"),
                    rs.getString("program"),
                    rs.getString("paket_pembelajaran"),
                    rs.getString("status_pembayaran")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }

    public DefaultTableModel getTabelPendaftaran(String keyword, String programFilter) {
        String[] kolom = {"No. Pendaftaran", "Nama Peserta", "NIK", "Program", "Status Berkas", "Tgl. Daftar"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        StringBuilder sql = new StringBuilder(
            "SELECT id_pendaftaran, nama_lengkap, nik, program, DATE(created_at) AS tgl_daftar, "
          + "path_skbn, path_sks, path_ktp, path_ijazah, path_kk, path_akta "
          + "FROM siswa WHERE 1=1 "
        );

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (nama_lengkap LIKE ? OR id_pendaftaran LIKE ? OR nik LIKE ?) ");
        }
        if (programFilter != null && !programFilter.equalsIgnoreCase("Semua Program")) {
            sql.append("AND program = ? ");
        }
        sql.append("ORDER BY created_at DESC");

        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = "%" + keyword.trim() + "%";
                ps.setString(idx++, kw);
                ps.setString(idx++, kw);
                ps.setString(idx++, kw);
            }
            if (programFilter != null && !programFilter.equalsIgnoreCase("Semua Program")) {
                ps.setString(idx++, programFilter);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    boolean lengkap = !rs.getString("path_skbn").isEmpty()
                            && !rs.getString("path_sks").isEmpty()
                            && !rs.getString("path_ktp").isEmpty()
                            && !rs.getString("path_ijazah").isEmpty()
                            && !rs.getString("path_kk").isEmpty()
                            && !rs.getString("path_akta").isEmpty();

                    model.addRow(new Object[]{
                        rs.getString("id_pendaftaran"),
                        rs.getString("nama_lengkap"),
                        rs.getString("nik"),
                        rs.getString("program"),
                        lengkap ? "Lengkap" : "Belum Lengkap",
                        rs.getString("tgl_daftar")
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }

    public boolean hapusSiswa(String idPendaftaran) {
        String sql = "DELETE FROM siswa WHERE id_pendaftaran = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPendaftaran);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    // 8. Generate ID Transaksi Otomatis (TRX-001, TRX-002, ...)
    public String generateIdTransaksi() {
        String sql = "SELECT COUNT(*) FROM pembayaran";
        Connection conn = Koneksi.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return String.format("TRX-%03d", rs.getInt(1) + 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "TRX-001";
    }

    // 9. Ambil Daftar Siswa yang Belum Lunas (untuk ComboBox di Form Pembayaran)
    public java.util.List<String> getDaftarSiswaBelumLunas() {
        java.util.List<String> list = new java.util.ArrayList<>();
        String sql = "SELECT id_pendaftaran, nama_lengkap, program FROM siswa WHERE status_pembayaran != 'Lunas' ORDER BY id_pendaftaran ASC";
        Connection conn = Koneksi.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString("id_pendaftaran") + " - " + rs.getString("nama_lengkap") + " (" + rs.getString("program") + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 10. Simpan Transaksi Pembayaran & Update Status Siswa
    public boolean simpanPembayaran(String idTransaksi, String idPendaftaran, double nominal, String metode, String keterangan, boolean lunas) {
        String sqlBayar = "INSERT INTO pembayaran (id_transaksi, id_pendaftaran, nominal, metode_pembayaran, keterangan) VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateSiswa = "UPDATE siswa SET status_pembayaran = ? WHERE id_pendaftaran = ?";

        Connection conn = Koneksi.getConnection();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(sqlBayar)) {
                ps1.setString(1, idTransaksi);
                ps1.setString(2, idPendaftaran);
                ps1.setDouble(3, nominal);
                ps1.setString(4, metode);
                ps1.setString(5, keterangan);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdateSiswa)) {
                ps2.setString(1, lunas ? "Lunas" : "Belum Lunas");
                ps2.setString(2, idPendaftaran);
                ps2.executeUpdate();
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (Exception e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ignored) {}
            e.printStackTrace();
            return false;
        }
    }

    // 11. Ambil Data Riwayat Pembayaran untuk JTable Pembayaran
    public DefaultTableModel getTabelPembayaran() {
        String[] kolom = {"ID Transaksi", "ID Daftar", "Nama Siswa", "Program", "Nominal", "Metode", "Tanggal"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        String sql = "SELECT p.id_transaksi, p.id_pendaftaran, s.nama_lengkap, s.program, "
                   + "p.nominal, p.metode_pembayaran, DATE(p.tanggal_bayar) AS tgl "
                   + "FROM pembayaran p "
                   + "JOIN siswa s ON p.id_pendaftaran = s.id_pendaftaran "
                   + "ORDER BY p.tanggal_bayar DESC";

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        rupiah.setMaximumFractionDigits(0);

        Connection conn = Koneksi.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_transaksi"),
                    rs.getString("id_pendaftaran"),
                    rs.getString("nama_lengkap"),
                    rs.getString("program"),
                    rupiah.format(rs.getDouble("nominal")),
                    rs.getString("metode_pembayaran"),
                    rs.getString("tgl")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }
}
