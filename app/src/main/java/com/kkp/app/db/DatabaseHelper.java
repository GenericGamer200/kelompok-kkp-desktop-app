package com.kkp.app.db;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class DatabaseHelper {

    private static final String DB_URL = "jdbc:sqlite:lpk_kkp.db";
    private static final String FOLDER_DOKUMEN = "uploads_dokumen";

    static {
        inisialisasiDatabase();
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void inisialisasiDatabase() {
        new File(FOLDER_DOKUMEN).mkdirs();

        String sqlAkun = """
            CREATE TABLE IF NOT EXISTS akun (
                id_akun INTEGER PRIMARY KEY AUTOINCREMENT,
                email TEXT UNIQUE,
                password TEXT,
                role TEXT,
                status TEXT DEFAULT 'Pending'
            );
        """;

        String sqlSiswa = """
            CREATE TABLE IF NOT EXISTS siswa (
                id_siswa INTEGER PRIMARY KEY AUTOINCREMENT,
                id_akun INTEGER,
                nama_lengkap TEXT NOT NULL,
                nik TEXT NOT NULL,
                no_telp TEXT,
                alamat TEXT,
                jenis_kelamin TEXT,
                program_belajar TEXT DEFAULT 'Bahasa Jepang N5 & N4',
                status_siswa TEXT DEFAULT 'Pending',
                tanggal_daftar TEXT,
                FOREIGN KEY (id_akun) REFERENCES akun(id_akun)
            );
        """;

        String sqlDokumen = """
            CREATE TABLE IF NOT EXISTS dokumen_siswa (
                id_dokumen INTEGER PRIMARY KEY AUTOINCREMENT,
                id_siswa INTEGER NOT NULL,
                kode_dokumen TEXT NOT NULL,
                judul_dokumen TEXT NOT NULL,
                nama_file TEXT,
                path_file TEXT,
                status_verifikasi TEXT DEFAULT 'Belum Diunggah',
                tanggal_upload TEXT,
                UNIQUE(id_siswa, kode_dokumen),
                FOREIGN KEY (id_siswa) REFERENCES siswa(id_siswa) ON DELETE CASCADE
            );
        """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlAkun);
            stmt.execute(sqlSiswa);
            stmt.execute(sqlDokumen);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Dipanggil saat siswa klik konfirmasi/submit di Form Pendaftaran
    public static int simpanPendaftaranSiswa(
            Integer idAkun, String nama, String nik, String telp,
            String alamat, String gender, Map<String, File> fileMap) throws Exception {

        String tglSekarang = new SimpleDateFormat("dd MMM yyyy HH:mm").format(new java.util.Date());
        int idSiswaBaru = -1;

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                String insertSiswa = """
                    INSERT INTO siswa (id_akun, nama_lengkap, nik, no_telp, alamat, jenis_kelamin, status_siswa, tanggal_daftar)
                    VALUES (?, ?, ?, ?, ?, ?, 'Pending', ?)
                """;
                try (PreparedStatement ps = conn.prepareStatement(insertSiswa, Statement.RETURN_GENERATED_KEYS)) {
                    if (idAkun != null) ps.setInt(1, idAkun); else ps.setNull(1, Types.INTEGER);
                    ps.setString(2, nama);
                    ps.setString(3, nik);
                    ps.setString(4, telp);
                    ps.setString(5, alamat);
                    ps.setString(6, gender);
                    ps.setString(7, tglSekarang);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) idSiswaBaru = rs.getInt(1);
                    }
                }

                if (idAkun != null) {
                    try (PreparedStatement psAkun = conn.prepareStatement(
                            "UPDATE akun SET status = 'Pending' WHERE id_akun = ?")) {
                        psAkun.setInt(1, idAkun);
                        psAkun.executeUpdate();
                    }
                }

                String[][] masterDok = {
                    {"SKBN", "Surat Keterangan Bebas Narkoba (SKBN)"},
                    {"SKS", "Surat Keterangan Sehat (SKS)"},
                    {"KTP", "Kartu Tanda Penduduk (KTP)"},
                    {"IJAZAH", "Ijazah Pendidikan Terakhir"},
                    {"KK", "Kartu Keluarga (KK)"},
                    {"AKTA", "Akta Kelahiran"},
                    {"SERTIFIKAT", "Sertifikat Kelulusan LPK"}
                };

                String insertDok = """
                    INSERT INTO dokumen_siswa (id_siswa, kode_dokumen, judul_dokumen, nama_file, path_file, status_verifikasi, tanggal_upload)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
                try (PreparedStatement psDok = conn.prepareStatement(insertDok)) {
                    for (String[] d : masterDok) {
                        String kode = d[0];
                        File src = (fileMap != null) ? fileMap.get(kode) : null;
                        String namaFile = null;
                        String pathTujuan = null;
                        String statusDok = "Belum Diunggah";
                        String tglUpload = "-";

                        if (src != null && src.exists()) {
                            File folderSiswa = new File(FOLDER_DOKUMEN, "siswa_" + idSiswaBaru);
                            folderSiswa.mkdirs();
                            File dest = new File(folderSiswa, kode + "_" + src.getName());
                            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

                            namaFile = dest.getName();
                            pathTujuan = dest.getPath();
                            statusDok = "Menunggu Verifikasi";
                            tglUpload = tglSekarang;
                        }

                        psDok.setInt(1, idSiswaBaru);
                        psDok.setString(2, kode);
                        psDok.setString(3, d[1]);
                        psDok.setString(4, namaFile);
                        psDok.setString(5, pathTujuan);
                        psDok.setString(6, statusDok);
                        psDok.setString(7, tglUpload);
                        psDok.addBatch();
                    }
                    psDok.executeBatch();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        }
        return idSiswaBaru;
    }

    public static List<Map<String, Object>> getDaftarSiswa(String filterStatus, String keyword) {
    List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM siswa WHERE 1=1 ");
        if (filterStatus != null && !filterStatus.equalsIgnoreCase("Semua")) {
            sql.append("AND status_siswa = ? ");
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (nama_lengkap LIKE ? OR nik LIKE ?) ");
        }
        sql.append("ORDER BY id_siswa DESC");

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (filterStatus != null && !filterStatus.equalsIgnoreCase("Semua")) {
                ps.setString(idx++, filterStatus);
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = "%" + keyword.trim() + "%";
                ps.setString(idx++, kw);
                ps.setString(idx++, kw);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("id_siswa", rs.getInt("id_siswa"));
                    row.put("id_akun", rs.getObject("id_akun"));
                    row.put("nama_lengkap", rs.getString("nama_lengkap"));
                    row.put("nik", rs.getString("nik"));
                    row.put("no_telp", rs.getString("no_telp"));
                    row.put("alamat", rs.getString("alamat"));
                    row.put("jenis_kelamin", rs.getString("jenis_kelamin"));
                    row.put("program_belajar", rs.getString("program_belajar"));
                    row.put("status_siswa", rs.getString("status_siswa"));
                    row.put("tanggal_daftar", rs.getString("tanggal_daftar"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Map<String, Map<String, String>> getDokumenSiswa(int idSiswa) {
        Map<String, Map<String, String>> hasil = new LinkedHashMap<>();
        String sql = "SELECT * FROM dokumen_siswa WHERE id_siswa = ? ORDER BY id_dokumen ASC";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSiswa);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> d = new HashMap<>();
                    d.put("kode_dokumen", rs.getString("kode_dokumen"));
                    d.put("judul_dokumen", rs.getString("judul_dokumen"));
                    d.put("nama_file", rs.getString("nama_file"));
                    d.put("path_file", rs.getString("path_file"));
                    d.put("status_verifikasi", rs.getString("status_verifikasi"));
                    d.put("tanggal_upload", rs.getString("tanggal_upload"));
                    hasil.put(rs.getString("kode_dokumen"), d);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    public static void updateStatusDokumen(int idSiswa, String kodeDokumen, String statusBaru) throws SQLException {
        String sql = "UPDATE dokumen_siswa SET status_verifikasi = ? WHERE id_siswa = ? AND kode_dokumen = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idSiswa);
            ps.setString(3, kodeDokumen);
            ps.executeUpdate();
        }
    }

    public static void uploadSertifikatAdmin(int idSiswa, File fileSertifikat) throws Exception {
        File folderSiswa = new File(FOLDER_DOKUMEN, "siswa_" + idSiswa);
        folderSiswa.mkdirs();
        File dest = new File(folderSiswa, "SERTIFIKAT_" + fileSertifikat.getName());
        Files.copy(fileSertifikat.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

        String tgl = new SimpleDateFormat("dd MMM yyyy HH:mm").format(new java.util.Date());
        String sql = """
            UPDATE dokumen_siswa
            SET nama_file = ?, path_file = ?, status_verifikasi = 'Terverifikasi', tanggal_upload = ?
            WHERE id_siswa = ? AND kode_dokumen = 'SERTIFIKAT'
        """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dest.getName());
            ps.setString(2, dest.getPath());
            ps.setString(3, tgl);
            ps.setInt(4, idSiswa);
            ps.executeUpdate();
        }
    }

    // ACC siswa -> mengubah status siswa & akun menjadi 'Siswa Aktif' serta role 'siswa'
    public static void updateStatusSiswa(int idSiswa, String statusBaru, boolean accSemuaDokumenTerunggah) throws SQLException {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE siswa SET status_siswa = ? WHERE id_siswa = ?")) {
                    ps.setString(1, statusBaru);
                    ps.setInt(2, idSiswa);
                    ps.executeUpdate();
                }

                // Sinkron ke tabel akun (role = siswa, status = Siswa Aktif / Pending)
                String role = "Siswa Aktif".equalsIgnoreCase(statusBaru) ? "siswa" : null;
                try (PreparedStatement psAkun = conn.prepareStatement(
                        "UPDATE akun SET status = ?, role = COALESCE(?, role) WHERE id_akun = (SELECT id_akun FROM siswa WHERE id_siswa = ?)")) {
                    psAkun.setString(1, statusBaru);
                    psAkun.setString(2, role);
                    psAkun.setInt(3, idSiswa);
                    psAkun.executeUpdate();
                }

                if (accSemuaDokumenTerunggah && "Siswa Aktif".equalsIgnoreCase(statusBaru)) {
                    try (PreparedStatement psDok = conn.prepareStatement(
                            "UPDATE dokumen_siswa SET status_verifikasi = 'Terverifikasi' WHERE id_siswa = ? AND path_file IS NOT NULL")) {
                        psDok.setInt(1, idSiswa);
                        psDok.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
}