package Controller;

import Database.Koneksi;
import Model.Siswa;
import com.toedter.calendar.JDateChooser;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

public class SiswaController {

    private static final String FOLDER_DOKUMEN = "uploads/dokumen";

    // =========================================================================
    // 1. HELPER UMUM (ID OTOMATIS, TANGGAL, FILE, TARIF & STATUS BAYAR)
    // =========================================================================

    private String generateNextId(String tabel, String kolom, String prefix) {
        String sql = "SELECT " + kolom + " FROM " + tabel + " ORDER BY " + kolom + " DESC LIMIT 1";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return prefix + "001";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                String lastId = rs.getString(kolom);
                if (lastId != null && lastId.startsWith(prefix)) {
                    int angka = Integer.parseInt(lastId.substring(prefix.length())) + 1;
                    return String.format("%s%03d", prefix, angka);
                }
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error generateNextId (" + tabel + "): " + e.getMessage());
        }
        return prefix + "001";
    }

    public String generateIdPendaftaran() {
        return generateNextId("siswa", "id_pendaftaran", "REG-");
    }

    public String generateIdTransaksi() {
        return generateNextId("pembayaran", "id_transaksi", "TRX-");
    }

    public String formatTanggal(JDateChooser chooser) {
        if (chooser == null || chooser.getDate() == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(chooser.getDate());
    }

    public String simpanFile(File fileSumber, String idReg, String jenisDokumen) {
        if (fileSumber == null || !fileSumber.exists()) {
            return "";
        }
        try {
            Path dirTujuan = Paths.get(FOLDER_DOKUMEN);
            if (!Files.exists(dirTujuan)) {
                Files.createDirectories(dirTujuan);
            }

            String namaAsli = fileSumber.getName();
            String ekstensi = "";
            int dotIndex = namaAsli.lastIndexOf('.');
            if (dotIndex > 0) {
                ekstensi = namaAsli.substring(dotIndex).toLowerCase();
            }

            String namaBaru = idReg + "_" + jenisDokumen + ekstensi;
            Path targetPath = dirTujuan.resolve(namaBaru);

            // Hanya copy jika file berasal dari luar folder uploads/dokumen
            if (!fileSumber.toPath().toAbsolutePath().normalize()
                    .equals(targetPath.toAbsolutePath().normalize())) {
                Files.copy(fileSumber.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            return FOLDER_DOKUMEN + "/" + namaBaru;
        } catch (IOException e) {
            System.err.println("Gagal menyalin file " + jenisDokumen + ": " + e.getMessage());
            return "";
        }
    }
    
    public long getBiayaProgram(String program) {
        if (program == null || program.trim().isEmpty()) return 0;
        return 45_500_000L;
    }

    public String tentukanStatusBayar(long tagihan, long terbayar) {
        if (terbayar <= 0) return "Belum Bayar";
        if (tagihan > 0 && terbayar >= tagihan) return "Lunas";
        return "Cicilan";
    }

    public String formatRupiah(long nominal) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        return "Rp." + df.format(nominal);
    }

    // =========================================================================
    // 2. CRUD DATA PENDAFTARAN (Formulir.java & Pendaftaran.java)
    // =========================================================================

    public boolean simpanPendaftaran(Siswa s) {
        String sql = """
            INSERT INTO siswa (
                id_pendaftaran, nama_lengkap, no_telp, nik, alamat, tempat_lahir, tanggal_lahir, no_kk, jenis_kelamin, agama,
                nama_sekolah, jenjang_pendidikan, jurusan, no_ijazah, nisn, tanggal_ijazah, tahun_lulus, alamat_sekolah,
                nama_ibu, telp_ibu, email_ibu, alamat_ibu, status_ibu, tgl_lahir_ibu, kk_ibu, pekerjaan_ibu, penghasilan_ibu,
                nama_ayah, telp_ayah, email_ayah, alamat_ayah, status_ayah, tgl_lahir_ayah, kk_ayah, pekerjaan_ayah, penghasilan_ayah,
                jenis_pendaftaran, nama_lpk_sebelumnya, pendidikan_sebelumnya, paket_pembelajaran, program, ukuran_baju, fasilitas,
                path_skbn, path_sks, path_ktp, path_ijazah, path_kk, path_akta, status_seleksi, status_pembayaran
            ) VALUES (
                ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                ?, ?, ?, ?, ?, ?, ?, ?,
                ?, ?, ?, ?, ?, ?, ?, ?, ?,
                ?, ?, ?, ?, ?, ?, ?, ?, ?,
                ?, ?, ?, ?, ?, ?, ?,
                ?, ?, ?, ?, ?, ?, ?, ?
            )
            """;

        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameterSiswa(ps, s);
            ps.setString(50, s.getStatusSeleksi() != null ? s.getStatusSeleksi() : "Menunggu");
            ps.setString(51, s.getStatusPembayaran() != null ? s.getStatusPembayaran() : "Belum Lunas");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error simpanPendaftaran: " + e.getMessage());
            return false;
        }
    }

    public boolean updatePendaftaran(Siswa s) {
        String sql = """
            UPDATE siswa SET
                id_pendaftaran=?, nama_lengkap=?, no_telp=?, nik=?, alamat=?, tempat_lahir=?, tanggal_lahir=?, no_kk=?, jenis_kelamin=?, agama=?,
                nama_sekolah=?, jenjang_pendidikan=?, jurusan=?, no_ijazah=?, nisn=?, tanggal_ijazah=?, tahun_lulus=?, alamat_sekolah=?,
                nama_ibu=?, telp_ibu=?, email_ibu=?, alamat_ibu=?, status_ibu=?, tgl_lahir_ibu=?, kk_ibu=?, pekerjaan_ibu=?, penghasilan_ibu=?,
                nama_ayah=?, telp_ayah=?, email_ayah=?, alamat_ayah=?, status_ayah=?, tgl_lahir_ayah=?, kk_ayah=?, pekerjaan_ayah=?, penghasilan_ayah=?,
                jenis_pendaftaran=?, nama_lpk_sebelumnya=?, pendidikan_sebelumnya=?, paket_pembelajaran=?, program=?, ukuran_baju=?, fasilitas=?,
                path_skbn=?, path_sks=?, path_ktp=?, path_ijazah=?, path_kk=?, path_akta=?
            WHERE id_pendaftaran=?
            """;

        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameterSiswa(ps, s);
            ps.setString(50, s.getIdPendaftaran());
            if (ps.executeUpdate() > 0) {
                sinkronStatusPembayaranSiswa(conn, s.getIdPendaftaran());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error updatePendaftaran: " + e.getMessage());
        }
        return false;
    }

    private void isiParameterSiswa(PreparedStatement ps, Siswa s) throws SQLException {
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
    }

    public Siswa getSiswaById(String idPendaftaran) {
        String sql = "SELECT * FROM siswa WHERE id_pendaftaran = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return null;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPendaftaran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Siswa s = new Siswa();
                    s.setIdPendaftaran(rs.getString("id_pendaftaran"));
                    s.setNamaLengkap(rs.getString("nama_lengkap"));
                    s.setNoTelp(rs.getString("no_telp"));
                    s.setNik(rs.getString("nik"));
                    s.setAlamat(rs.getString("alamat"));
                    s.setTempatLahir(rs.getString("tempat_lahir"));
                    s.setTanggalLahir(rs.getString("tanggal_lahir"));
                    s.setNoKk(rs.getString("no_kk"));
                    s.setJenisKelamin(rs.getString("jenis_kelamin"));
                    s.setAgama(rs.getString("agama"));

                    s.setNamaSekolah(rs.getString("nama_sekolah"));
                    s.setJenjangPendidikan(rs.getString("jenjang_pendidikan"));
                    s.setJurusan(rs.getString("jurusan"));
                    s.setNoIjazah(rs.getString("no_ijazah"));
                    s.setNisn(rs.getString("nisn"));
                    s.setTanggalIjazah(rs.getString("tanggal_ijazah"));
                    s.setTahunLulus(rs.getString("tahun_lulus"));
                    s.setAlamatSekolah(rs.getString("alamat_sekolah"));

                    s.setNamaIbu(rs.getString("nama_ibu"));
                    s.setTelpIbu(rs.getString("telp_ibu"));
                    s.setEmailIbu(rs.getString("email_ibu"));
                    s.setAlamatIbu(rs.getString("alamat_ibu"));
                    s.setStatusIbu(rs.getString("status_ibu"));
                    s.setTglLahirIbu(rs.getString("tgl_lahir_ibu"));
                    s.setKkIbu(rs.getString("kk_ibu"));
                    s.setPekerjaanIbu(rs.getString("pekerjaan_ibu"));
                    s.setPenghasilanIbu(rs.getString("penghasilan_ibu"));

                    s.setNamaAyah(rs.getString("nama_ayah"));
                    s.setTelpAyah(rs.getString("telp_ayah"));
                    s.setEmailAyah(rs.getString("email_ayah"));
                    s.setAlamatAyah(rs.getString("alamat_ayah"));
                    s.setStatusAyah(rs.getString("status_ayah"));
                    s.setTglLahirAyah(rs.getString("tgl_lahir_ayah"));
                    s.setKkAyah(rs.getString("kk_ayah"));
                    s.setPekerjaanAyah(rs.getString("pekerjaan_ayah"));
                    s.setPenghasilanAyah(rs.getString("penghasilan_ayah"));

                    s.setJenisPendaftaran(rs.getString("jenis_pendaftaran"));
                    s.setNamaLpkSebelumnya(rs.getString("nama_lpk_sebelumnya"));
                    s.setPendidikanSebelumnya(rs.getString("pendidikan_sebelumnya"));
                    s.setPaketPembelajaran(rs.getString("paket_pembelajaran"));
                    s.setProgram(rs.getString("program"));
                    s.setUkuranBaju(rs.getString("ukuran_baju"));
                    s.setFasilitas(rs.getString("fasilitas"));

                    s.setPathSkbn(rs.getString("path_skbn"));
                    s.setPathSks(rs.getString("path_sks"));
                    s.setPathKtp(rs.getString("path_ktp"));
                    s.setPathIjazah(rs.getString("path_ijazah"));
                    s.setPathKk(rs.getString("path_kk"));
                    s.setPathAkta(rs.getString("path_akta"));

                    s.setStatusSeleksi(rs.getString("status_seleksi"));
                    s.setStatusPembayaran(rs.getString("status_pembayaran"));
                    return s;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getSiswaById: " + e.getMessage());
        }
        return null;
    }

    public boolean hapusPendaftaran(String idPendaftaran) {
        Siswa siswaLama = getSiswaById(idPendaftaran);
        String sql = "DELETE FROM siswa WHERE id_pendaftaran = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        try (Statement st = conn.createStatement();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            st.execute("PRAGMA foreign_keys = ON;");
            ps.setString(1, idPendaftaran);
            if (ps.executeUpdate() > 0) {
                if (siswaLama != null) {
                    hapusFileFisik(
                        siswaLama.getPathSkbn(), siswaLama.getPathSks(),
                        siswaLama.getPathKtp(), siswaLama.getPathIjazah(),
                        siswaLama.getPathKk(), siswaLama.getPathAkta()
                    );
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error hapusPendaftaran: " + e.getMessage());
        }
        return false;
    }

    private void hapusFileFisik(String... paths) {
        for (String p : paths) {
            if (p != null && !p.trim().isEmpty()) {
                try {
                    Files.deleteIfExists(Paths.get(p));
                } catch (IOException e) {
                    System.err.println("Gagal hapus file " + p + ": " + e.getMessage());
                }
            }
        }
    }

    public DefaultTableModel getTabelPendaftaran(String keyword, String program) {
        String[] kolom = {"No. Pendaftaran", "Nama Peserta", "NIK", "Program", "Status Berkas", "Tgl. Daftar"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        StringBuilder sql = new StringBuilder(
                "SELECT id_pendaftaran, nama_lengkap, nik, program, DATE(created_at) AS tgl_daftar, "
                + "path_skbn, path_sks, path_ktp, path_ijazah, path_kk, path_akta "
                + "FROM siswa WHERE (nama_lengkap LIKE ? OR id_pendaftaran LIKE ? OR nik LIKE ?)"
        );

        boolean filterProgram = program != null && !"Semua Program".equalsIgnoreCase(program);
        if (filterProgram) {
            sql.append(" AND program = ?");
        }
        sql.append(" ORDER BY id_pendaftaran DESC");

        String cari = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return model;

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, cari);
            ps.setString(2, cari);
            ps.setString(3, cari);
            if (filterProgram) {
                ps.setString(4, program);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    boolean lengkap = isBerkasLengkap(
                            rs.getString("path_skbn"), rs.getString("path_sks"),
                            rs.getString("path_ktp"), rs.getString("path_ijazah"),
                            rs.getString("path_kk"), rs.getString("path_akta")
                    );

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
        } catch (SQLException e) {
            System.err.println("Error getTabelPendaftaran: " + e.getMessage());
        }
        return model;
    }

    public boolean updateStatusSeleksi(String idPendaftaran, String statusSeleksi) {
        String sql = "UPDATE siswa SET status_seleksi = ? WHERE id_pendaftaran = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusSeleksi);
            ps.setString(2, idPendaftaran);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updateStatusSeleksi: " + e.getMessage());
            return false;
        }
    }

    private boolean isBerkasLengkap(String... paths) {
        for (String p : paths) {
            if (p == null || p.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // =========================================================================
    // 3. STATISTIK & TABEL DASHBOARD (Dashboard.java)
    // =========================================================================

    public Map<String, String> getStatistikSiswa() {
        Map<String, String> stats = new HashMap<>();
        int totalPendaftar = 0;
        int totalLulus = 0;
        long totalPemasukan = 0;
        int pesertaBayar = 0;

        Connection conn = Koneksi.getConnection();
        if (conn != null) {
            try (Statement st = conn.createStatement()) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM siswa")) {
                    if (rs.next()) totalPendaftar = rs.getInt(1);
                }
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM siswa WHERE status_seleksi = 'Lolos'")) {
                    if (rs.next()) totalLulus = rs.getInt(1);
                }
                try (ResultSet rs = st.executeQuery(
                        "SELECT COALESCE(SUM(nominal), 0), COUNT(DISTINCT id_pendaftaran) FROM pembayaran WHERE nominal > 0")) {
                    if (rs.next()) {
                        totalPemasukan = Math.round(rs.getDouble(1));
                        pesertaBayar = rs.getInt(2);
                    }
                }
            } catch (SQLException e) {
                System.err.println("Error getStatistikSiswa: " + e.getMessage());
            }
        }

        stats.put("total_pendaftar", String.valueOf(totalPendaftar));
        stats.put("total_lulus", String.valueOf(totalLulus));
        stats.put("total_pemasukan", formatRupiah(totalPemasukan));
        stats.put("peserta_bayar", pesertaBayar + " Peserta");
        return stats;
    }

    public DefaultTableModel getTabelDashboard() {
        String[] kolom = {"No. Pendaftaran", "Nama Peserta", "Program", "Tgl. Daftar", "Status"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT id_pendaftaran, nama_lengkap, program, DATE(created_at) AS tgl_daftar, status_seleksi "
                + "FROM siswa ORDER BY id_pendaftaran DESC";

        Connection conn = Koneksi.getConnection();
        if (conn == null) return model;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_pendaftaran"),
                    rs.getString("nama_lengkap"),
                    rs.getString("program"),
                    rs.getString("tgl_daftar"),
                    rs.getString("status_seleksi")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error getTabelDashboard: " + e.getMessage());
        }
        return model;
    }

    // =========================================================================
    // 4. CRUD & STATISTIK PEMBAYARAN (Pembayaran.java & Form_Pembayaran.java)
    // =========================================================================

    public List<String> getDaftarPesertaDropdown() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT id_pendaftaran, nama_lengkap, program FROM siswa ORDER BY id_pendaftaran DESC";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return list;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString("id_pendaftaran") + " - " + rs.getString("nama_lengkap")
                        + " (" + rs.getString("program") + ")");
            }
        } catch (SQLException e) {
            System.err.println("Error getDaftarPesertaDropdown: " + e.getMessage());
        }
        return list;
    }

    public boolean simpanPembayaran(String idPendaftaran, double nominal, String metodePembayaran, String keterangan) {
        String hariIni = java.time.LocalDate.now().toString();
        return simpanPembayaran(idPendaftaran, hariIni, nominal, metodePembayaran, keterangan);
    }

    public boolean simpanPembayaran(String idPendaftaran, String tanggalBayar, double nominal, String metodePembayaran, String keterangan) {
        String sqlInsert = "INSERT INTO pembayaran (id_transaksi, id_pendaftaran, tanggal_bayar, nominal, metode_pembayaran, keterangan) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        String tglFix = (tanggalBayar == null || tanggalBayar.trim().isEmpty())
                ? java.time.LocalDate.now().toString()
                : tanggalBayar.trim();

        try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
            ps.setString(1, generateIdTransaksi());
            ps.setString(2, idPendaftaran);
            ps.setString(3, tglFix);
            ps.setDouble(4, nominal);
            ps.setString(5, metodePembayaran);
            ps.setString(6, keterangan);

            if (ps.executeUpdate() > 0) {
                sinkronStatusPembayaranSiswa(conn, idPendaftaran);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error simpanPembayaran: " + e.getMessage());
        }
        return false;
    }
    
    public String getKomponenTerbayarSiswa(String idPendaftaran) {
        StringBuilder hasil = new StringBuilder();
        String sql = "SELECT keterangan FROM pembayaran WHERE id_pendaftaran = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return "";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPendaftaran);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ket = rs.getString("keterangan");
                    if (ket != null && !ket.isEmpty()) {
                        String bagianKomponen = ket.split("\\| Catatan:")[0];
                        hasil.append(bagianKomponen).append(", ");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getKomponenTerbayarSiswa: " + e.getMessage());
        }
        return hasil.toString();
    }

    public Map<String, String> getPembayaranTerakhirSiswa(String idPendaftaran) {
        Map<String, String> data = new HashMap<>();
        String sql = "SELECT tanggal_bayar, metode_pembayaran, keterangan FROM pembayaran "
                + "WHERE id_pendaftaran = ? ORDER BY tanggal_bayar DESC, id_transaksi DESC LIMIT 1";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return data;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPendaftaran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    data.put("tanggal_bayar", rs.getString("tanggal_bayar"));
                    data.put("metode_pembayaran", rs.getString("metode_pembayaran"));
                    String ket = rs.getString("keterangan");
                    String catatan = "";
                    if (ket != null && ket.contains("| Catatan:")) {
                        String[] split = ket.split("\\| Catatan:", 2);
                        if (split.length > 1) catatan = split[1].trim();
                    }
                    data.put("catatan", catatan);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getPembayaranTerakhirSiswa: " + e.getMessage());
        }
        return data;
    }

    public boolean updatePembayaranSiswa(String idPendaftaran, String tanggalBayar, double totalNominal, String metodePembayaran, String keterangan) {
        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        String tglFix = (tanggalBayar == null || tanggalBayar.trim().isEmpty())
                ? java.time.LocalDate.now().toString()
                : tanggalBayar.trim();

        try {
            conn.setAutoCommit(false);
            try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM pembayaran WHERE id_pendaftaran = ?")) {
                psDel.setString(1, idPendaftaran);
                psDel.executeUpdate();
            }

            if (totalNominal > 0) {
                String sqlIns = "INSERT INTO pembayaran (id_transaksi, id_pendaftaran, tanggal_bayar, nominal, metode_pembayaran, keterangan) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement psIns = conn.prepareStatement(sqlIns)) {
                    psIns.setString(1, generateIdTransaksi());
                    psIns.setString(2, idPendaftaran);
                    psIns.setString(3, tglFix);
                    psIns.setDouble(4, totalNominal);
                    psIns.setString(5, metodePembayaran);
                    psIns.setString(6, keterangan);
                    psIns.executeUpdate();
                }
            }

            sinkronStatusPembayaranSiswa(conn, idPendaftaran);
            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("Error updatePembayaranSiswa: " + e.getMessage());
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }
    
    public boolean hapusTransaksiPembayaran(String idTransaksi, String idPendaftaran) {
        String sql = "DELETE FROM pembayaran WHERE id_transaksi = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTransaksi);
            if (ps.executeUpdate() > 0) {
                sinkronStatusPembayaranSiswa(conn, idPendaftaran);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error hapusTransaksiPembayaran: " + e.getMessage());
        }
        return false;
    }

    public boolean hapusSemuaPembayaranSiswa(String idPendaftaran) {
        String sql = "DELETE FROM pembayaran WHERE id_pendaftaran = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPendaftaran);
            int terhapus = ps.executeUpdate();
            sinkronStatusPembayaranSiswa(conn, idPendaftaran);
            return terhapus > 0;
        } catch (SQLException e) {
            System.err.println("Error hapusSemuaPembayaranSiswa: " + e.getMessage());
            return false;
        }
    }

    private void sinkronStatusPembayaranSiswa(Connection conn, String idPendaftaran) throws SQLException {
        String sqlCek = "SELECT s.program, COALESCE(SUM(p.nominal), 0) AS total_bayar "
                + "FROM siswa s LEFT JOIN pembayaran p ON s.id_pendaftaran = p.id_pendaftaran "
                + "WHERE s.id_pendaftaran = ? GROUP BY s.id_pendaftaran, s.program";

        try (PreparedStatement ps = conn.prepareStatement(sqlCek)) {
            ps.setString(1, idPendaftaran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long tagihan = getBiayaProgram(rs.getString("program"));
                    long terbayar = Math.round(rs.getDouble("total_bayar"));
                    String statusSiswa = "Lunas".equals(tentukanStatusBayar(tagihan, terbayar)) ? "Lunas" : "Belum Lunas";

                    try (PreparedStatement psUpd = conn.prepareStatement(
                            "UPDATE siswa SET status_pembayaran = ? WHERE id_pendaftaran = ?")) {
                        psUpd.setString(1, statusSiswa);
                        psUpd.setString(2, idPendaftaran);
                        psUpd.executeUpdate();
                    }
                }
            }
        }
    }

    public DefaultTableModel getTransaksiByPendaftaran(String idPendaftaran) {
        String[] kolom = {"ID Transaksi", "Tanggal Bayar", "Nominal", "Metode", "Keterangan"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT id_transaksi, tanggal_bayar, nominal, metode_pembayaran, keterangan "
                + "FROM pembayaran WHERE id_pendaftaran = ? ORDER BY tanggal_bayar DESC, id_transaksi DESC";

        Connection conn = Koneksi.getConnection();
        if (conn == null) return model;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPendaftaran);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("id_transaksi"),
                        rs.getString("tanggal_bayar"),
                        formatRupiah(Math.round(rs.getDouble("nominal"))),
                        rs.getString("metode_pembayaran"),
                        rs.getString("keterangan")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getTransaksiByPendaftaran: " + e.getMessage());
        }
        return model;
    }

    public DefaultTableModel getTabelPembayaran(String keyword, String program, String statusBayar) {
        String[] kolom = {"No. Pendaftaran", "Nama Peserta", "Program", "Total Tagihan", "Terbayar", "Sisa Tagihan", "Status"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        StringBuilder sql = new StringBuilder(
                "SELECT s.id_pendaftaran, s.nama_lengkap, s.program, "
                + "COALESCE(SUM(p.nominal), 0) AS terbayar "
                + "FROM siswa s "
                + "LEFT JOIN pembayaran p ON s.id_pendaftaran = p.id_pendaftaran "
                + "WHERE (s.nama_lengkap LIKE ? OR s.id_pendaftaran LIKE ?) "
        );

        boolean filterProgram = program != null && !"Semua Program".equalsIgnoreCase(program);
        if (filterProgram) {
            sql.append("AND s.program = ? ");
        }
        sql.append("GROUP BY s.id_pendaftaran, s.nama_lengkap, s.program ORDER BY s.id_pendaftaran DESC");

        String cari = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        Connection conn = Koneksi.getConnection();
        if (conn == null) return model;

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, cari);
            ps.setString(2, cari);
            if (filterProgram) {
                ps.setString(3, program);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String prog = rs.getString("program");
                    long tagihan = getBiayaProgram(prog);
                    long terbayar = Math.round(rs.getDouble("terbayar"));
                    long sisa = Math.max(0, tagihan - terbayar);
                    String status = tentukanStatusBayar(tagihan, terbayar);

                    boolean cocokStatus = statusBayar == null
                            || "Semua Status Pembayaran".equalsIgnoreCase(statusBayar)
                            || status.equalsIgnoreCase(statusBayar);

                    if (cocokStatus) {
                        model.addRow(new Object[]{
                            rs.getString("id_pendaftaran"),
                            rs.getString("nama_lengkap"),
                            prog,
                            formatRupiah(tagihan),
                            formatRupiah(terbayar),
                            formatRupiah(sisa),
                            status
                        });
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getTabelPembayaran: " + e.getMessage());
        }
        return model;
    }

    public Map<String, String> getStatistikPembayaran() {
        Map<String, String> stats = new HashMap<>();
        long totalTagihan = 0;
        long totalLunas = 0;
        long totalBelumLunas = 0;
        int jmlPesertaTagihan = 0;
        int jmlPesertaLunas = 0;
        int jmlPesertaBelumLunas = 0;

        String sql = "SELECT s.id_pendaftaran, s.program, COALESCE(SUM(p.nominal), 0) AS terbayar "
                + "FROM siswa s LEFT JOIN pembayaran p ON s.id_pendaftaran = p.id_pendaftaran "
                + "GROUP BY s.id_pendaftaran, s.program";

        Connection conn = Koneksi.getConnection();
        if (conn != null) {
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    long tagihan = getBiayaProgram(rs.getString("program"));
                    long terbayar = Math.round(rs.getDouble("terbayar"));
                    long sisa = Math.max(0, tagihan - terbayar);
                    String status = tentukanStatusBayar(tagihan, terbayar);

                    if (tagihan > 0) {
                        totalTagihan += tagihan;
                        jmlPesertaTagihan++;
                    }

                    if ("Lunas".equals(status)) {
                        totalLunas += Math.min(tagihan, terbayar);
                        jmlPesertaLunas++;
                    } else if (tagihan > 0) {
                        totalBelumLunas += sisa;
                        jmlPesertaBelumLunas++;
                    }
                }
            } catch (SQLException e) {
                System.err.println("Error getStatistikPembayaran: " + e.getMessage());
            }
        }

        stats.put("total_tagihan", formatRupiah(totalTagihan));
        stats.put("peserta_tagihan", jmlPesertaTagihan + " Peserta");
        stats.put("total_lunas", formatRupiah(totalLunas));
        stats.put("peserta_lunas", jmlPesertaLunas + " Peserta");
        stats.put("total_belum_lunas", formatRupiah(totalBelumLunas));
        stats.put("peserta_belum_lunas", jmlPesertaBelumLunas + " Peserta");
        return stats;
    }
    
    // =========================================================================
    // 5. CRUD & STATISTIK SELEKSI (Seleksi.java & Form_Seleksi.java)
    // =========================================================================

    private void ensureTabelSeleksi(Connection conn) throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS seleksi (
                id_seleksi INTEGER PRIMARY KEY AUTOINCREMENT,
                id_pendaftaran TEXT NOT NULL UNIQUE,
                tanggal_seleksi TEXT,
                nilai_bahasa INTEGER DEFAULT 0,
                catatan_bahasa TEXT,
                nilai_wawancara INTEGER DEFAULT 0,
                catatan_wawancara TEXT,
                kesimpulan_kesehatan TEXT,
                keputusan_akhir TEXT,
                status_lanjutan TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (id_pendaftaran) REFERENCES siswa(id_pendaftaran) ON DELETE CASCADE
            )
            """;
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
            st.execute(sql);
        }
    }

    public List<String> getDaftarPesertaBelumSeleksi() {
        List<String> list = new ArrayList<>();
        Connection conn = Koneksi.getConnection();
        if (conn == null) return list;

        String sql = """
            SELECT s.id_pendaftaran, s.nama_lengkap, s.program
            FROM siswa s
            LEFT JOIN seleksi sel ON s.id_pendaftaran = sel.id_pendaftaran
            WHERE sel.id_pendaftaran IS NULL
            ORDER BY s.id_pendaftaran DESC
            """;

        try {
            ensureTabelSeleksi(conn);
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(rs.getString("id_pendaftaran") + " - " + rs.getString("nama_lengkap")
                            + " (" + rs.getString("program") + ")");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getDaftarPesertaBelumSeleksi: " + e.getMessage());
        }
        return list;
    }

    public boolean simpanSeleksi(String idPendaftaran, String tanggalSeleksi,
            int nilaiBahasa, String catatanBahasa, int nilaiWawancara, String catatanWawancara,
            String kesimpulanKesehatan, String keputusanAkhir, String statusLanjutan) {
        String sql = """
            INSERT INTO seleksi (
                id_pendaftaran, tanggal_seleksi, nilai_bahasa, catatan_bahasa,
                nilai_wawancara, catatan_wawancara, kesimpulan_kesehatan,
                keputusan_akhir, status_lanjutan
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        return eksekusiSimpanAtauUpdateSeleksi(sql, false, idPendaftaran, tanggalSeleksi,
                nilaiBahasa, catatanBahasa, nilaiWawancara, catatanWawancara,
                kesimpulanKesehatan, keputusanAkhir, statusLanjutan);
    }

    public boolean updateSeleksi(String idPendaftaran, String tanggalSeleksi,
            int nilaiBahasa, String catatanBahasa, int nilaiWawancara, String catatanWawancara,
            String kesimpulanKesehatan, String keputusanAkhir, String statusLanjutan) {
        String sql = """
            UPDATE seleksi SET
                tanggal_seleksi = ?, nilai_bahasa = ?, catatan_bahasa = ?,
                nilai_wawancara = ?, catatan_wawancara = ?, kesimpulan_kesehatan = ?,
                keputusan_akhir = ?, status_lanjutan = ?
            WHERE id_pendaftaran = ?
            """;
        return eksekusiSimpanAtauUpdateSeleksi(sql, true, idPendaftaran, tanggalSeleksi,
                nilaiBahasa, catatanBahasa, nilaiWawancara, catatanWawancara,
                kesimpulanKesehatan, keputusanAkhir, statusLanjutan);
    }

    private boolean eksekusiSimpanAtauUpdateSeleksi(String sql, boolean isUpdate,
            String idPendaftaran, String tanggalSeleksi, int nilaiBahasa, String catatanBahasa,
            int nilaiWawancara, String catatanWawancara, String kesimpulanKesehatan,
            String keputusanAkhir, String statusLanjutan) {
        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        String keputusanFix = (keputusanAkhir == null) ? "Tidak Lolos" : keputusanAkhir.trim();
        String statusFix = "Lolos".equalsIgnoreCase(keputusanFix)
                ? (statusLanjutan == null || statusLanjutan.trim().isEmpty() ? "Penjurusan & Pemantapan" : statusLanjutan.trim())
                : "-";

        try {
            ensureTabelSeleksi(conn);
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (isUpdate) {
                    ps.setString(1, tanggalSeleksi);
                    ps.setInt(2, nilaiBahasa);
                    ps.setString(3, catatanBahasa);
                    ps.setInt(4, nilaiWawancara);
                    ps.setString(5, catatanWawancara);
                    ps.setString(6, kesimpulanKesehatan);
                    ps.setString(7, keputusanFix);
                    ps.setString(8, statusFix);
                    ps.setString(9, idPendaftaran);
                } else {
                    ps.setString(1, idPendaftaran);
                    ps.setString(2, tanggalSeleksi);
                    ps.setInt(3, nilaiBahasa);
                    ps.setString(4, catatanBahasa);
                    ps.setInt(5, nilaiWawancara);
                    ps.setString(6, catatanWawancara);
                    ps.setString(7, kesimpulanKesehatan);
                    ps.setString(8, keputusanFix);
                    ps.setString(9, statusFix);
                }
                if (ps.executeUpdate() <= 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Sinkronkan status_seleksi ke tabel siswa agar Dashboard.java ikut terupdate
            try (PreparedStatement psSiswa = conn.prepareStatement(
                    "UPDATE siswa SET status_seleksi = ? WHERE id_pendaftaran = ?")) {
                psSiswa.setString(1, keputusanFix);
                psSiswa.setString(2, idPendaftaran);
                psSiswa.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("Error simpan/update seleksi: " + e.getMessage());
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public Map<String, String> getSeleksiById(String idPendaftaran) {
        Map<String, String> data = new HashMap<>();
        Connection conn = Koneksi.getConnection();
        if (conn == null) return data;

        String sql = "SELECT * FROM seleksi WHERE id_pendaftaran = ?";
        try {
            ensureTabelSeleksi(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idPendaftaran);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        data.put("id_pendaftaran", rs.getString("id_pendaftaran"));
                        data.put("tanggal_seleksi", rs.getString("tanggal_seleksi"));
                        data.put("nilai_bahasa", String.valueOf(rs.getInt("nilai_bahasa")));
                        data.put("catatan_bahasa", rs.getString("catatan_bahasa"));
                        data.put("nilai_wawancara", String.valueOf(rs.getInt("nilai_wawancara")));
                        data.put("catatan_wawancara", rs.getString("catatan_wawancara"));
                        data.put("kesimpulan_kesehatan", rs.getString("kesimpulan_kesehatan"));
                        data.put("keputusan_akhir", rs.getString("keputusan_akhir"));
                        data.put("status_lanjutan", rs.getString("status_lanjutan"));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getSeleksiById: " + e.getMessage());
        }
        return data;
    }

    public boolean hapusSeleksi(String idPendaftaran) {
        Connection conn = Koneksi.getConnection();
        if (conn == null) return false;

        try {
            ensureTabelSeleksi(conn);
            conn.setAutoCommit(false);

            int terhapus;
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM seleksi WHERE id_pendaftaran = ?")) {
                ps.setString(1, idPendaftaran);
                terhapus = ps.executeUpdate();
            }

            try (PreparedStatement psSiswa = conn.prepareStatement(
                    "UPDATE siswa SET status_seleksi = 'Menunggu' WHERE id_pendaftaran = ?")) {
                psSiswa.setString(1, idPendaftaran);
                psSiswa.executeUpdate();
            }

            conn.commit();
            return terhapus > 0;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("Error hapusSeleksi: " + e.getMessage());
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public DefaultTableModel getTabelSeleksi(String keyword, String program, String hasilSeleksi) {
        String[] kolom = {"No. Pendaftaran", "Nama Peserta", "Program", "Hasil Akhir", "Status"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        Connection conn = Koneksi.getConnection();
        if (conn == null) return model;

        StringBuilder sql = new StringBuilder(
                "SELECT s.id_pendaftaran, s.nama_lengkap, s.program, sel.keputusan_akhir, sel.status_lanjutan "
                + "FROM seleksi sel "
                + "JOIN siswa s ON s.id_pendaftaran = sel.id_pendaftaran "
                + "WHERE (s.nama_lengkap LIKE ? OR s.id_pendaftaran LIKE ?) "
        );

        boolean filterProgram = program != null && !"Semua Program".equalsIgnoreCase(program.trim());
        boolean filterHasil = hasilSeleksi != null && !"Semua Hasil Seleksi".equalsIgnoreCase(hasilSeleksi.trim());

        if (filterProgram) {
            sql.append("AND s.program = ? ");
        }
        if (filterHasil) {
            sql.append("AND sel.keputusan_akhir = ? ");
        }
        sql.append("ORDER BY s.id_pendaftaran DESC");

        String cari = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try {
            ensureTabelSeleksi(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                int idx = 1;
                ps.setString(idx++, cari);
                ps.setString(idx++, cari);
                if (filterProgram) ps.setString(idx++, program.trim());
                if (filterHasil) ps.setString(idx, hasilSeleksi.trim());

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getString("id_pendaftaran"),
                            rs.getString("nama_lengkap"),
                            rs.getString("program"),
                            rs.getString("keputusan_akhir"),
                            rs.getString("status_lanjutan")
                        });
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getTabelSeleksi: " + e.getMessage());
        }
        return model;
    }

    public Map<String, String> getStatistikSeleksi() {
        Map<String, String> stats = new HashMap<>();
        int siapSeleksi = 0;
        int lolos = 0;
        int tidakLolos = 0;

        Connection conn = Koneksi.getConnection();
        if (conn != null) {
            try {
                ensureTabelSeleksi(conn);
                try (Statement st = conn.createStatement()) {
                    try (ResultSet rs = st.executeQuery(
                            "SELECT COUNT(*) FROM siswa s LEFT JOIN seleksi sel ON s.id_pendaftaran = sel.id_pendaftaran "
                            + "WHERE sel.id_pendaftaran IS NULL")) {
                        if (rs.next()) siapSeleksi = rs.getInt(1);
                    }
                    try (ResultSet rs = st.executeQuery(
                            "SELECT COUNT(*) FROM seleksi WHERE keputusan_akhir = 'Lolos'")) {
                        if (rs.next()) lolos = rs.getInt(1);
                    }
                    try (ResultSet rs = st.executeQuery(
                            "SELECT COUNT(*) FROM seleksi WHERE keputusan_akhir = 'Tidak Lolos'")) {
                        if (rs.next()) tidakLolos = rs.getInt(1);
                    }
                }
            } catch (SQLException e) {
                System.err.println("Error getStatistikSeleksi: " + e.getMessage());
            }
        }

        stats.put("siap_seleksi", String.valueOf(siapSeleksi));
        stats.put("lolos", String.valueOf(lolos));
        stats.put("tidak_lolos", String.valueOf(tidakLolos));
        return stats;
    }
}