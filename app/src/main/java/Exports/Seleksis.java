package Exports;

import Database.Koneksi;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class Seleksis {

    // =========================================================================
    // 1. KONFIGURASI KOP SURAT & TTD (Sesuaikan dengan data resmi LPK)
    // =========================================================================
    private static final String NAMA_INSTANSI     = "LPK ASTHA ACADEMY JAPAN SCHOOL";
    private static final String ALAMAT_INSTANSI   = "Alamat LPK Astha Academy Japan School (sesuaikan di konstanta)";
    private static final String KONTAK_INSTANSI   = "Telp. (021) XXXXXXX  |  Email: info@asthaacademy.id";
    private static final String KOTA_LAPORAN      = "Bekasi";
    private static final String JABATAN_KIRI      = "Tim Penguji / Seleksi";
    private static final String JABATAN_KANAN     = "Pimpinan LPK Astha Academy";
    private static final String LOGO_RESOURCE     = "/Assets/Logo.jpg";
    private static final String LOGO_FILE_PATH    = "app/src/main/resources/Assets/Logo.jpg";
    private static final String LOGO_FILE_ALT     = "src/main/resources/Assets/Logo.jpg";

    private static final Color PDF_PRIMARY = new Color(11, 111, 164);
    private static final Color PDF_ZEBRA   = new Color(245, 249, 252);
    private static final Color PDF_BORDER  = new Color(203, 213, 225);

    private static final String[] HARI_INDO = {
        "", "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"
    };
    private static final String[] BULAN_INDO = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    private static final String[] BULAN_ROMAWI = {
        "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"
    };

    // =========================================================================
    // 2. METHOD PUBLIK (Panggil dari ActionListener tombol Cetak / Ekspor)
    // =========================================================================
    public static void exportPDF(Component parent, String hasilSeleksi, boolean pakaiRentang, Date tglDari, Date tglSampai) {
        if (!validasiRentang(parent, pakaiRentang, tglDari, tglSampai)) return;

        String hasilFix  = (hasilSeleksi == null || hasilSeleksi.trim().isEmpty())
                ? "Semua Hasil Seleksi" : hasilSeleksi.trim();
        String dariStr   = pakaiRentang ? formatSqlDate(tglDari) : null;
        String sampaiStr = pakaiRentang ? formatSqlDate(tglSampai) : null;

        List<String[]> data = ambilData(hasilFix, pakaiRentang, dariStr, sampaiStr);
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                    "Tidak ada data seleksi yang sesuai dengan filter yang dipilih.",
                    "Data Kosong", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        File fileTujuan = pilihFileSimpan(parent, "Laporan_Seleksi_" + timestampFile() + ".pdf",
                "Dokumen PDF (*.pdf)", "pdf");
        if (fileTujuan == null) return;

        String nomorSurat = generateNomorSurat("SEL");
        String tglCetak   = formatTanggalLengkap(new Date());
        String perihal    = "Laporan Hasil Seleksi Peserta";
        String filterTxt  = "Hasil Seleksi: " + hasilFix;
        String periodeTxt = pakaiRentang
                ? formatTanggalPendek(tglDari) + " s/d " + formatTanggalPendek(tglSampai)
                : "Semua Tanggal";

        Document doc = new Document(PageSize.A4.rotate(), 32, 32, 26, 26);
        try (FileOutputStream fos = new FileOutputStream(fileTujuan)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            tulisKopPdf(doc);
            tulisMetadataPdf(doc, nomorSurat, tglCetak, perihal, filterTxt, periodeTxt, data.size() + " baris");
            tulisJudulPdf(doc, "LAPORAN HASIL SELEKSI PESERTA");

            String[] header = {
                "No", "No. Pendaftaran", "Nama Peserta", "Program",
                "Tgl. Seleksi", "Bhs. Jepang", "Wawancara", "Kesehatan", "Hasil Akhir", "Status"
            };
            float[] widths = {4f, 10.5f, 15.5f, 11f, 9f, 7f, 7f, 11f, 9.5f, 15.5f};

            PdfPTable tabel = new PdfPTable(header.length);
            tabel.setWidthPercentage(100);
            tabel.setWidths(widths);
            tabel.setHeaderRows(1);
            tabel.setSpacingAfter(12f);

            Font fontTh = new Font(Font.HELVETICA, 8.5f, Font.BOLD, Color.WHITE);
            Font fontTd = new Font(Font.HELVETICA, 8.2f, Font.NORMAL, new Color(30, 41, 59));

            for (String h : header) {
                PdfPCell c = new PdfPCell(new Phrase(h, fontTh));
                c.setBackgroundColor(PDF_PRIMARY);
                c.setHorizontalAlignment(Element.ALIGN_CENTER);
                c.setVerticalAlignment(Element.ALIGN_MIDDLE);
                c.setPadding(5.5f);
                c.setBorderColor(PDF_PRIMARY);
                c.setUseAscender(true);
                c.setUseDescender(true);
                tabel.addCell(c);
            }

            for (int i = 0; i < data.size(); i++) {
                String[] row = data.get(i);
                Color bg = (i % 2 == 1) ? PDF_ZEBRA : Color.WHITE;
                for (int col = 0; col < row.length; col++) {
                    PdfPCell c = new PdfPCell(new Phrase(safe(row[col]), fontTd));
                    c.setBackgroundColor(bg);
                    c.setHorizontalAlignment(Element.ALIGN_LEFT);
                    c.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    c.setPadding(5f);
                    c.setBorderColor(PDF_BORDER);
                    tabel.addCell(c);
                }
            }
            doc.add(tabel);

            tulisPenutupDanTtdPdf(doc, tglCetak);
            doc.close();
            tawarkanBukaFile(parent, fileTujuan);
        } catch (Exception e) {
            if (doc.isOpen()) doc.close();
            JOptionPane.showMessageDialog(parent,
                    "Gagal membuat PDF Seleksi:\n" + e.getMessage(),
                    "Error Export PDF", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void exportExcel(Component parent, String hasilSeleksi, boolean pakaiRentang, Date tglDari, Date tglSampai) {
        if (!validasiRentang(parent, pakaiRentang, tglDari, tglSampai)) return;

        String hasilFix  = (hasilSeleksi == null || hasilSeleksi.trim().isEmpty())
                ? "Semua Hasil Seleksi" : hasilSeleksi.trim();
        String dariStr   = pakaiRentang ? formatSqlDate(tglDari) : null;
        String sampaiStr = pakaiRentang ? formatSqlDate(tglSampai) : null;

        List<String[]> data = ambilData(hasilFix, pakaiRentang, dariStr, sampaiStr);
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                    "Tidak ada data seleksi yang sesuai dengan filter yang dipilih.",
                    "Data Kosong", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        File fileTujuan = pilihFileSimpan(parent, "Laporan_Seleksi_" + timestampFile() + ".xlsx",
                "Excel Workbook (*.xlsx)", "xlsx");
        if (fileTujuan == null) return;

        String nomorSurat = generateNomorSurat("SEL");
        String tglCetak   = formatTanggalLengkap(new Date());
        String perihal    = "Laporan Hasil Seleksi Peserta";
        String filterTxt  = "Hasil Seleksi: " + hasilFix;
        String periodeTxt = pakaiRentang
                ? formatTanggalPendek(tglDari) + " s/d " + formatTanggalPendek(tglSampai)
                : "Semua Tanggal";

        String[] header = {
            "No", "No. Pendaftaran", "Nama Peserta", "Program",
            "Tgl. Seleksi", "Bhs. Jepang", "Wawancara", "Kesehatan", "Hasil Akhir", "Status"
        };
        int lastCol = header.length - 1;

        try (Workbook wb = new XSSFWorkbook(); FileOutputStream fos = new FileOutputStream(fileTujuan)) {
            Sheet sheet = wb.createSheet("Laporan Seleksi");
            sheet.setDisplayGridlines(false);
            PrintSetup ps = sheet.getPrintSetup();
            ps.setPaperSize(PrintSetup.A4_PAPERSIZE);
            ps.setLandscape(true);
            sheet.setFitToPage(true);
            ps.setFitWidth((short) 1);
            ps.setFitHeight((short) 0);

            int rowIdx = tulisKopExcel(wb, sheet, lastCol);
            rowIdx = tulisMetadataExcel(wb, sheet, rowIdx, lastCol, nomorSurat, tglCetak, perihal, filterTxt, periodeTxt, data.size() + " baris");
            rowIdx = tulisJudulExcel(wb, sheet, rowIdx, lastCol, "LAPORAN HASIL SELEKSI PESERTA");

            XSSFCellStyle stTh = buatStyleHeaderTabel(wb);
            Row rHead = sheet.createRow(rowIdx++);
            rHead.setHeightInPoints(26);
            for (int c = 0; c < header.length; c++) {
                Cell cell = rHead.createCell(c);
                cell.setCellValue(header[c]);
                cell.setCellStyle(stTh);
            }

            XSSFCellStyle[] stData = {
                buatStyleData(wb, HorizontalAlignment.LEFT, false),
                buatStyleData(wb, HorizontalAlignment.LEFT, true)
            };

            for (int i = 0; i < data.size(); i++) {
                Row r = sheet.createRow(rowIdx++);
                r.setHeightInPoints(19);
                String[] vals = data.get(i);
                for (int c = 0; c < vals.length; c++) {
                    Cell cell = r.createCell(c);
                    if (c == 0) {
                        cell.setCellValue(i + 1);
                    } else if (c == 5 || c == 6) {
                        try {
                            cell.setCellValue(Integer.parseInt(vals[c]));
                        } catch (NumberFormatException ex) {
                            cell.setCellValue(vals[c]);
                        }
                    } else {
                        cell.setCellValue(safe(vals[c]));
                    }
                    cell.setCellStyle(stData[i % 2]);
                }
            }

            tulisPenutupDanTtdExcel(wb, sheet, rowIdx + 1, lastCol, 0, 4, 5, lastCol, tglCetak);

            // Kolom 0 minimal 11 karakter agar ruang logo pada kop surat tetap proporsional
            int[] minChars = {11, 17, 23, 18, 13, 12, 12, 18, 14, 24};
            for (int c = 0; c < header.length; c++) {
                sheet.autoSizeColumn(c);
                int lebarMin = minChars[c] * 256;
                int lebarNow = sheet.getColumnWidth(c) + 512;
                sheet.setColumnWidth(c, Math.max(lebarMin, Math.min(lebarNow, 38 * 256)));
            }

            wb.write(fos);
            tawarkanBukaFile(parent, fileTujuan);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent,
                    "Gagal membuat Excel Seleksi:\n" + e.getMessage(),
                    "Error Export Excel", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // 3. QUERY DATABASE
    // =========================================================================
    private static void ensureTabelSeleksi(Connection conn) throws SQLException {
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

    private static List<String[]> ambilData(String hasilFilter, boolean pakaiRentang, String tglDari, String tglSampai) {
        List<String[]> list = new ArrayList<>();
        Connection conn = Koneksi.getConnection();
        if (conn == null) return list;

        StringBuilder sql = new StringBuilder("""
            SELECT s.id_pendaftaran, s.nama_lengkap, s.program,
                   sel.tanggal_seleksi, sel.nilai_bahasa, sel.nilai_wawancara,
                   sel.kesimpulan_kesehatan, sel.keputusan_akhir, sel.status_lanjutan
            FROM seleksi sel
            JOIN siswa s ON s.id_pendaftaran = sel.id_pendaftaran
            WHERE 1=1
            """);

        boolean filterHasil = !"Semua Hasil Seleksi".equalsIgnoreCase(hasilFilter);
        if (filterHasil) {
            sql.append(" AND sel.keputusan_akhir = ?");
        }
        if (pakaiRentang) {
            sql.append(" AND DATE(sel.tanggal_seleksi) BETWEEN ? AND ?");
        }
        sql.append(" ORDER BY sel.tanggal_seleksi DESC, s.id_pendaftaran DESC");

        try {
            ensureTabelSeleksi(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                int idx = 1;
                if (filterHasil) ps.setString(idx++, hasilFilter);
                if (pakaiRentang) {
                    ps.setString(idx++, tglDari);
                    ps.setString(idx, tglSampai);
                }

                try (ResultSet rs = ps.executeQuery()) {
                    int no = 1;
                    while (rs.next()) {
                        list.add(new String[]{
                            String.valueOf(no++),
                            safe(rs.getString("id_pendaftaran")),
                            safe(rs.getString("nama_lengkap")),
                            safe(rs.getString("program")),
                            safe(rs.getString("tanggal_seleksi")),
                            String.valueOf(rs.getInt("nilai_bahasa")),
                            String.valueOf(rs.getInt("nilai_wawancara")),
                            safe(rs.getString("kesimpulan_kesehatan")),
                            safe(rs.getString("keputusan_akhir")),
                            safe(rs.getString("status_lanjutan"))
                        });
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error Export Seleksis ambilData: " + e.getMessage());
        }
        return list;
    }

    // =========================================================================
    // 4. TEMPLATE PDF & EXCEL
    // =========================================================================
    private static void tulisKopPdf(Document doc) throws Exception {
        PdfPTable kop = new PdfPTable(2);
        kop.setWidthPercentage(100);
        kop.setWidths(new float[]{9f, 91f});

        PdfPCell cLogo = new PdfPCell();
        cLogo.setBorder(Rectangle.NO_BORDER);
        cLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cLogo.setHorizontalAlignment(Element.ALIGN_CENTER);
        cLogo.setPadding(2f);
        byte[] logoBytes = bacaBytesLogo();
        if (logoBytes != null) {
            try {
                Image img = Image.getInstance(logoBytes);
                img.scaleToFit(56f, 56f);
                img.setAlignment(Element.ALIGN_CENTER);
                cLogo.addElement(img);
            } catch (Exception ignored) {}
        }
        kop.addCell(cLogo);

        Font fNama = new Font(Font.HELVETICA, 15.5f, Font.BOLD, PDF_PRIMARY);
        Font fSub  = new Font(Font.HELVETICA, 9.5f, Font.NORMAL, new Color(51, 65, 85));
        PdfPCell cTeks = new PdfPCell();
        cTeks.setBorder(Rectangle.NO_BORDER);
        cTeks.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cTeks.setHorizontalAlignment(Element.ALIGN_LEFT);
        cTeks.setPaddingLeft(8f);

        Paragraph pNama = new Paragraph(NAMA_INSTANSI, fNama);
        pNama.setAlignment(Element.ALIGN_LEFT);
        Paragraph pAlamat = new Paragraph(ALAMAT_INSTANSI, fSub);
        pAlamat.setAlignment(Element.ALIGN_LEFT);
        Paragraph pKontak = new Paragraph(KONTAK_INSTANSI, fSub);
        pKontak.setAlignment(Element.ALIGN_LEFT);

        cTeks.addElement(pNama);
        cTeks.addElement(pAlamat);
        cTeks.addElement(pKontak);
        kop.addCell(cTeks);
        doc.add(kop);

        PdfPTable garis = new PdfPTable(1);
        garis.setWidthPercentage(100);
        garis.setSpacingBefore(6f);
        garis.setSpacingAfter(10f);
        garis.addCell(garisSolid(2.4f, PDF_PRIMARY));
        garis.addCell(garisSolid(1.5f, Color.WHITE));
        garis.addCell(garisSolid(0.9f, PDF_PRIMARY));
        doc.add(garis);
    }

    private static PdfPCell garisSolid(float height, Color warna) {
        PdfPCell c = new PdfPCell(new Phrase(""));
        c.setFixedHeight(height);
        c.setBorder(Rectangle.NO_BORDER);
        c.setBackgroundColor(warna);
        return c;
    }

    private static void tulisMetadataPdf(Document doc, String nomor, String tglCetak,
            String perihal, String filter, String periode, String total) throws Exception {
        PdfPTable meta = new PdfPTable(3);
        meta.setWidthPercentage(100);
        meta.setWidths(new float[]{14f, 2f, 84f});
        meta.setSpacingAfter(10f);

        Font fKey = new Font(Font.HELVETICA, 9f, Font.NORMAL, new Color(51, 65, 85));
        Font fVal = new Font(Font.HELVETICA, 9f, Font.BOLD, new Color(15, 23, 42));

        tambahBarisMeta(meta, "Nomor", nomor, fKey, fVal);
        tambahBarisMeta(meta, "Tanggal Cetak", tglCetak, fKey, fVal);
        tambahBarisMeta(meta, "Perihal", perihal, fKey, fVal);
        tambahBarisMeta(meta, "Filter", filter, fKey, fVal);
        tambahBarisMeta(meta, "Periode", periode, fKey, fVal);
        tambahBarisMeta(meta, "Total Data", total, fKey, fVal);
        doc.add(meta);
    }

    private static void tambahBarisMeta(PdfPTable t, String key, String val, Font fKey, Font fVal) {
        String[] cols = {key, ":", val};
        Font[] fonts  = {fKey, fKey, fVal};
        for (int i = 0; i < 3; i++) {
            PdfPCell c = new PdfPCell(new Phrase(cols[i], fonts[i]));
            c.setBorder(Rectangle.NO_BORDER);
            c.setPadding(2f);
            t.addCell(c);
        }
    }

    private static void tulisJudulPdf(Document doc, String judul) throws Exception {
        Font fJudul = new Font(Font.HELVETICA, 12.5f, Font.BOLD, new Color(15, 23, 42));
        Chunk ch = new Chunk(judul, fJudul);
        ch.setUnderline(1.1f, -2f);
        Paragraph p = new Paragraph(ch);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(4f);
        p.setSpacingAfter(10f);
        doc.add(p);
    }

    private static void tulisPenutupDanTtdPdf(Document doc, String tglCetak) throws Exception {
        Font fNorm = new Font(Font.HELVETICA, 9.5f, Font.NORMAL, new Color(30, 41, 59));
        Paragraph penutup = new Paragraph(
                "Demikian laporan ini dibuat dengan sebenarnya untuk dipergunakan sebagaimana mestinya.", fNorm);
        penutup.setSpacingAfter(24f);
        doc.add(penutup);

        PdfPTable ttd = new PdfPTable(2);
        ttd.setWidthPercentage(100);
        ttd.setWidths(new float[]{50f, 50f});
        ttd.setKeepTogether(true);

        ttd.addCell(buatSelTtd(KOTA_LAPORAN + ", " + tglCetak + "\n" + JABATAN_KIRI + "\n\n\n\n\n........................................", fNorm));
        ttd.addCell(buatSelTtd(KOTA_LAPORAN + ", " + tglCetak + "\n" + JABATAN_KANAN + "\n\n\n\n\n........................................", fNorm));
        doc.add(ttd);
    }

    private static PdfPCell buatSelTtd(String teks, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(teks, font));
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPadding(6f);
        return c;
    }

    private static int tulisKopExcel(Workbook wb, Sheet sheet, int lastCol) {
        XSSFCellStyle stNama = (XSSFCellStyle) wb.createCellStyle();
        XSSFFont fNama = (XSSFFont) wb.createFont();
        fNama.setBold(true);
        fNama.setFontHeightInPoints((short) 15);
        fNama.setColor(warna(11, 111, 164));
        stNama.setFont(fNama);
        stNama.setAlignment(HorizontalAlignment.LEFT);
        stNama.setVerticalAlignment(VerticalAlignment.CENTER);
        stNama.setIndention((short) 1);

        XSSFCellStyle stSub = (XSSFCellStyle) wb.createCellStyle();
        XSSFFont fSub = (XSSFFont) wb.createFont();
        fSub.setFontHeightInPoints((short) 10);
        fSub.setColor(warna(51, 65, 85));
        stSub.setFont(fSub);
        stSub.setAlignment(HorizontalAlignment.LEFT);
        stSub.setVerticalAlignment(VerticalAlignment.CENTER);
        stSub.setIndention((short) 1);

        XSSFCellStyle stSubGaris = (XSSFCellStyle) wb.createCellStyle();
        stSubGaris.cloneStyleFrom(stSub);
        stSubGaris.setBorderBottom(BorderStyle.DOUBLE);
        stSubGaris.setBottomBorderColor(warna(11, 111, 164));

        XSSFCellStyle stGarisKosong = (XSSFCellStyle) wb.createCellStyle();
        stGarisKosong.setBorderBottom(BorderStyle.DOUBLE);
        stGarisKosong.setBottomBorderColor(warna(11, 111, 164));

        // Teks kop dimulai di kolom 1 agar tidak bertumpuk dengan logo di kolom 0
        mergeDanIsi(sheet, 0, 1, lastCol, NAMA_INSTANSI, stNama, 26f);
        mergeDanIsi(sheet, 1, 1, lastCol, ALAMAT_INSTANSI, stSub, 17f);
        mergeDanIsi(sheet, 2, 1, lastCol, KONTAK_INSTANSI, stSubGaris, 19f);

        // Sambung garis ganda kop pada kolom 0
        Row rGaris = sheet.getRow(2);
        Cell cGaris0 = rGaris.getCell(0);
        if (cGaris0 == null) cGaris0 = rGaris.createCell(0);
        cGaris0.setCellStyle(stGarisKosong);

        byte[] logoBytes = bacaBytesLogo();
        if (logoBytes != null) {
            try {
                byte[] excelLogo = siapkanLogoExcel(logoBytes);
                int picIdx = wb.addPicture(excelLogo, deteksiPicType(excelLogo));
                Drawing<?> drawing = sheet.createDrawingPatriarch();
                ClientAnchor anchor = wb.getCreationHelper().createClientAnchor();
                anchor.setCol1(0);
                anchor.setRow1(0);
                anchor.setCol2(1);
                anchor.setRow2(3);
                anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
                drawing.createPicture(anchor, picIdx);
            } catch (Exception ignored) {}
        }

        sheet.createRow(3).setHeightInPoints(8);
        return 4;
    }

    private static int tulisMetadataExcel(Workbook wb, Sheet sheet, int startRow, int lastCol,
            String nomor, String tglCetak, String perihal, String filter, String periode, String total) {
        XSSFCellStyle stKey = (XSSFCellStyle) wb.createCellStyle();
        XSSFFont fKey = (XSSFFont) wb.createFont();
        fKey.setFontHeightInPoints((short) 10);
        fKey.setColor(warna(51, 65, 85));
        stKey.setFont(fKey);

        XSSFCellStyle stVal = (XSSFCellStyle) wb.createCellStyle();
        XSSFFont fVal = (XSSFFont) wb.createFont();
        fVal.setBold(true);
        fVal.setFontHeightInPoints((short) 10);
        fVal.setColor(warna(15, 23, 42));
        stVal.setFont(fVal);

        String[][] rows = {
            {"Nomor", nomor},
            {"Tanggal Cetak", tglCetak},
            {"Perihal", perihal},
            {"Filter", filter},
            {"Periode", periode},
            {"Total Data", total}
        };

        int r = startRow;
        for (String[] pair : rows) {
            mergeDanIsi(sheet, r, 0, 1, pair[0], stKey, 16f);
            mergeDanIsi(sheet, r, 2, lastCol, ": " + pair[1], stVal, 16f);
            r++;
        }
        sheet.createRow(r++).setHeightInPoints(8);
        return r;
    }

    private static int tulisJudulExcel(Workbook wb, Sheet sheet, int rowIdx, int lastCol, String judul) {
        XSSFCellStyle stJudul = (XSSFCellStyle) wb.createCellStyle();
        XSSFFont fJudul = (XSSFFont) wb.createFont();
        fJudul.setBold(true);
        fJudul.setFontHeightInPoints((short) 13);
        fJudul.setUnderline(org.apache.poi.ss.usermodel.Font.U_SINGLE);
        fJudul.setColor(warna(15, 23, 42));
        stJudul.setFont(fJudul);
        stJudul.setAlignment(HorizontalAlignment.CENTER);
        stJudul.setVerticalAlignment(VerticalAlignment.CENTER);

        mergeDanIsi(sheet, rowIdx, 0, lastCol, judul, stJudul, 24f);
        sheet.createRow(rowIdx + 1).setHeightInPoints(6);
        return rowIdx + 2;
    }

    private static void tulisPenutupDanTtdExcel(Workbook wb, Sheet sheet, int rowIdx, int lastCol,
            int kiriStart, int kiriEnd, int kananStart, int kananEnd, String tglCetak) {
        XSSFCellStyle stNorm = (XSSFCellStyle) wb.createCellStyle();
        XSSFFont fNorm = (XSSFFont) wb.createFont();
        fNorm.setFontHeightInPoints((short) 10);
        fNorm.setColor(warna(30, 41, 59));
        stNorm.setFont(fNorm);

        XSSFCellStyle stCenter = (XSSFCellStyle) wb.createCellStyle();
        stCenter.cloneStyleFrom(stNorm);
        stCenter.setAlignment(HorizontalAlignment.CENTER);

        mergeDanIsi(sheet, rowIdx, 0, lastCol,
                "Demikian laporan ini dibuat dengan sebenarnya untuk dipergunakan sebagaimana mestinya.", stNorm, 18f);

        int rTtd = rowIdx + 2;
        mergeDanIsi(sheet, rTtd, kiriStart, kiriEnd, KOTA_LAPORAN + ", " + tglCetak, stCenter, 16f);
        mergeDanIsi(sheet, rTtd, kananStart, kananEnd, KOTA_LAPORAN + ", " + tglCetak, stCenter, 16f);
        mergeDanIsi(sheet, rTtd + 1, kiriStart, kiriEnd, JABATAN_KIRI, stCenter, 16f);
        mergeDanIsi(sheet, rTtd + 1, kananStart, kananEnd, JABATAN_KANAN, stCenter, 16f);

        for (int i = 2; i <= 4; i++) {
            sheet.createRow(rTtd + i).setHeightInPoints(18);
        }

        mergeDanIsi(sheet, rTtd + 5, kiriStart, kiriEnd, "........................................", stCenter, 16f);
        mergeDanIsi(sheet, rTtd + 5, kananStart, kananEnd, "........................................", stCenter, 16f);
    }

    private static void mergeDanIsi(Sheet sheet, int rowIdx, int c1, int c2, String teks, XSSFCellStyle style, float height) {
        Row row = sheet.getRow(rowIdx);
        if (row == null) row = sheet.createRow(rowIdx);
        row.setHeightInPoints(height);
        for (int c = c1; c <= c2; c++) {
            Cell cell = row.getCell(c);
            if (cell == null) cell = row.createCell(c);
            cell.setCellStyle(style);
            if (c == c1) cell.setCellValue(teks);
        }
        if (c2 > c1) {
            sheet.addMergedRegion(new CellRangeAddress(rowIdx, rowIdx, c1, c2));
        }
    }

    private static XSSFCellStyle buatStyleHeaderTabel(Workbook wb) {
        XSSFCellStyle st = (XSSFCellStyle) wb.createCellStyle();
        XSSFFont f = (XSSFFont) wb.createFont();
        f.setBold(true);
        f.setFontHeightInPoints((short) 10);
        f.setColor(warna(255, 255, 255));
        st.setFont(f);
        st.setFillForegroundColor(warna(11, 111, 164));
        st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        st.setAlignment(HorizontalAlignment.CENTER);
        st.setVerticalAlignment(VerticalAlignment.CENTER);
        st.setWrapText(true);
        pasangBorderTipis(st, warna(11, 111, 164));
        return st;
    }

    private static XSSFCellStyle buatStyleData(Workbook wb, HorizontalAlignment align, boolean zebra) {
        XSSFCellStyle st = (XSSFCellStyle) wb.createCellStyle();
        XSSFFont f = (XSSFFont) wb.createFont();
        f.setFontHeightInPoints((short) 9);
        f.setColor(warna(30, 41, 59));
        st.setFont(f);
        if (zebra) {
            st.setFillForegroundColor(warna(245, 249, 252));
            st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        st.setAlignment(align);
        st.setVerticalAlignment(VerticalAlignment.CENTER);
        st.setWrapText(true);
        pasangBorderTipis(st, warna(203, 213, 225));
        return st;
    }

    private static void pasangBorderTipis(XSSFCellStyle st, XSSFColor c) {
        st.setBorderTop(BorderStyle.THIN);
        st.setBorderBottom(BorderStyle.THIN);
        st.setBorderLeft(BorderStyle.THIN);
        st.setBorderRight(BorderStyle.THIN);
        st.setTopBorderColor(c);
        st.setBottomBorderColor(c);
        st.setLeftBorderColor(c);
        st.setRightBorderColor(c);
    }

    private static XSSFColor warna(int r, int g, int b) {
        return new XSSFColor(new byte[]{(byte) r, (byte) g, (byte) b}, null);
    }

    // =========================================================================
    // 5. HELPER UMUM
    // =========================================================================
    private static boolean validasiRentang(Component parent, boolean pakaiRentang, Date dari, Date sampai) {
        if (!pakaiRentang) return true;
        if (dari == null || sampai == null) {
            JOptionPane.showMessageDialog(parent,
                    "Isi tanggal awal dan tanggal akhir terlebih dahulu!",
                    "Validasi Rentang Tanggal", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (formatSqlDate(dari).compareTo(formatSqlDate(sampai)) > 0) {
            JOptionPane.showMessageDialog(parent,
                    "Tanggal awal tidak boleh lebih besar dari tanggal akhir!",
                    "Validasi Rentang Tanggal", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private static File pilihFileSimpan(Component parent, String defaultName, String desc, String ext) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan Laporan");
        fc.setFileFilter(new FileNameExtensionFilter(desc, ext));
        fc.setSelectedFile(new File(defaultName));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null;

        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith("." + ext)) {
            f = new File(f.getParentFile(), f.getName() + "." + ext);
        }
        if (f.exists()) {
            int timpa = JOptionPane.showConfirmDialog(parent,
                    "File sudah ada:\n" + f.getName() + "\nTimpa file lama?",
                    "Konfirmasi Timpa File", JOptionPane.YES_NO_OPTION);
            if (timpa != JOptionPane.YES_OPTION) return null;
        }
        return f;
    }

    private static void tawarkanBukaFile(Component parent, File file) {
        int buka = JOptionPane.showConfirmDialog(parent,
                "Laporan berhasil diekspor ke:\n" + file.getAbsolutePath() + "\n\nBuka file sekarang?",
                "Export Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (buka == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().open(file);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent, "File tersimpan, tetapi gagal dibuka otomatis: " + e.getMessage());
            }
        }
    }

    private static byte[] bacaBytesLogo() {
        try (InputStream is = Seleksis.class.getResourceAsStream(LOGO_RESOURCE)) {
            if (is != null) return is.readAllBytes();
        } catch (Exception ignored) {}
        for (String path : new String[]{LOGO_FILE_PATH, LOGO_FILE_ALT}) {
            try {
                File f = new File(path);
                if (f.exists()) return Files.readAllBytes(f.toPath());
            } catch (Exception ignored) {}
        }
        return null;
    }

    private static byte[] siapkanLogoExcel(byte[] rawBytes) {
        try {
            BufferedImage src = ImageIO.read(new ByteArrayInputStream(rawBytes));
            if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return rawBytes;

            int canvas = 256;
            int pad = 14;
            int maxDim = canvas - (pad * 2);
            double scale = Math.min((double) maxDim / src.getWidth(), (double) maxDim / src.getHeight());
            int w = Math.max(1, (int) Math.round(src.getWidth() * scale));
            int h = Math.max(1, (int) Math.round(src.getHeight() * scale));
            int x = (canvas - w) / 2;
            int y = (canvas - h) / 2;

            BufferedImage out = new BufferedImage(canvas, canvas, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(src, x, y, w, h, null);
            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(out, "png", baos);
            return baos.toByteArray();
        } catch (Exception ignored) {
            return rawBytes;
        }
    }

    private static int deteksiPicType(byte[] data) {
        if (data != null && data.length >= 4
                && (data[0] & 0xFF) == 0x89
                && data[1] == 0x50
                && data[2] == 0x4E
                && data[3] == 0x47) {
            return Workbook.PICTURE_TYPE_PNG;
        }
        return Workbook.PICTURE_TYPE_JPEG;
    }

    private static String generateNomorSurat(String kode) {
        Calendar cal = Calendar.getInstance();
        int noUrut = cal.get(Calendar.DAY_OF_YEAR);
        return String.format("%03d/AAJS-%s/%s/%d", noUrut, kode, BULAN_ROMAWI[cal.get(Calendar.MONTH)], cal.get(Calendar.YEAR));
    }

    private static String formatTanggalLengkap(Date d) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(d);
        return HARI_INDO[cal.get(Calendar.DAY_OF_WEEK)] + ", "
                + cal.get(Calendar.DAY_OF_MONTH) + " "
                + BULAN_INDO[cal.get(Calendar.MONTH)] + " "
                + cal.get(Calendar.YEAR);
    }

    private static String formatTanggalPendek(Date d) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(d);
        return cal.get(Calendar.DAY_OF_MONTH) + " "
                + BULAN_INDO[cal.get(Calendar.MONTH)] + " "
                + cal.get(Calendar.YEAR);
    }

    private static String formatSqlDate(Date d) {
        return new SimpleDateFormat("yyyy-MM-dd").format(d);
    }

    private static String timestampFile() {
        return new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
    }

    private static String safe(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s.trim();
    }
}
