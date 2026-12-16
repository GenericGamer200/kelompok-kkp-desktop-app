package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Koneksi {
    private static final String URL = "jdbc:sqlite:astha_academy.db";
    private static Connection conn = null;

    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(URL);
                initTables(conn);
            }
        } catch (SQLException e) {
            System.err.println("Koneksi SQLite Gagal: " + e.getMessage());
        }
        return conn;
    }

    private static void initTables(Connection connection) {
        String sqlSiswa = """
            CREATE TABLE IF NOT EXISTS siswa (
                id_pendaftaran TEXT PRIMARY KEY,
                -- Tab 1: Data Pribadi
                nama_lengkap TEXT NOT NULL,
                no_telp TEXT,
                nik TEXT UNIQUE,
                alamat TEXT,
                tempat_lahir TEXT,
                tanggal_lahir TEXT,
                no_kk TEXT,
                jenis_kelamin TEXT,
                agama TEXT,
                -- Tab 2: Riwayat Pendidikan
                nama_sekolah TEXT,
                jenjang_pendidikan TEXT,
                jurusan TEXT,
                no_ijazah TEXT,
                nisn TEXT,
                tanggal_ijazah TEXT,
                tahun_lulus TEXT,
                alamat_sekolah TEXT,
                -- Tab 3: Data Orang Tua/Wali
                nama_ibu TEXT,
                telp_ibu TEXT,
                email_ibu TEXT,
                alamat_ibu TEXT,
                status_ibu TEXT,
                tgl_lahir_ibu TEXT,
                kk_ibu TEXT,
                pekerjaan_ibu TEXT,
                penghasilan_ibu TEXT,
                nama_ayah TEXT,
                telp_ayah TEXT,
                email_ayah TEXT,
                alamat_ayah TEXT,
                status_ayah TEXT,
                tgl_lahir_ayah TEXT,
                kk_ayah TEXT,
                pekerjaan_ayah TEXT,
                penghasilan_ayah TEXT,
                -- Tab 4: Data Pendidikan (Program LPK)
                jenis_pendaftaran TEXT,
                nama_lpk_sebelumnya TEXT,
                pendidikan_sebelumnya TEXT,
                paket_pembelajaran TEXT,
                program TEXT,
                ukuran_baju TEXT,
                fasilitas TEXT,
                -- Tab 5: Dokumen (Path File)
                path_skbn TEXT,
                path_sks TEXT,
                path_ktp TEXT,
                path_ijazah TEXT,
                path_kk TEXT,
                path_akta TEXT,
                -- Status Sistem
                status_seleksi TEXT DEFAULT 'Menunggu',
                status_pembayaran TEXT DEFAULT 'Belum Lunas',
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            );
        """;

        String sqlPembayaran = """
            CREATE TABLE IF NOT EXISTS pembayaran (
                id_transaksi TEXT PRIMARY KEY,
                id_pendaftaran TEXT NOT NULL,
                nominal REAL NOT NULL,
                metode_pembayaran TEXT,
                tanggal_bayar DATETIME DEFAULT CURRENT_TIMESTAMP,
                keterangan TEXT,
                FOREIGN KEY (id_pendaftaran) REFERENCES siswa(id_pendaftaran) ON DELETE CASCADE
            );
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(sqlSiswa);
            stmt.execute(sqlPembayaran);
        } catch (SQLException e) {
            System.err.println("Gagal inisialisasi tabel: " + e.getMessage());
        }
    }
}