package Controller;

import com.toedter.calendar.JDateChooser;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public class FormHelper {

    // 1. Ambil string tanggal dari JDateChooser
    public static String getTanggal(JDateChooser chooser) {
        if (chooser.getDate() == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd").format(chooser.getDate());
    }

    // 2. Pilih file dari komputer (PDF/JPG/PNG) & tampilkan nama file di tombol
    public static File pilihDokumen(JButton tombol) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Dokumen (PDF, JPG, PNG)", "pdf", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            tombol.setText(file.getName()); // Ubah teks tombol jadi nama file terpilih
            return file;
        }
        return null;
    }

    // 3. Copy file ke folder proyek "uploads/REG-XXX/" saat tombol Simpan ditekan
    public static String simpanFileLokal(File sourceFile, String idPendaftaran, String jenisDokumen) {
        if (sourceFile == null || !sourceFile.exists()) return "";
        try {
            Path folderTujuan = Paths.get("uploads", idPendaftaran);
            Files.createDirectories(folderTujuan);

            String ext = sourceFile.getName().substring(sourceFile.getName().lastIndexOf("."));
            String namaBaru = jenisDokumen + "_" + idPendaftaran + ext;
            Path pathTujuan = folderTujuan.resolve(namaBaru);

            Files.copy(sourceFile.toPath(), pathTujuan, StandardCopyOption.REPLACE_EXISTING);
            return pathTujuan.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }
}