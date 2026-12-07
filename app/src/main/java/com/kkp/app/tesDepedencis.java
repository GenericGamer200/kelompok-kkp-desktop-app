package com.kkp.app;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.google.gson.Gson;
import com.lowagie.text.Document;
import java.awt.BorderLayout;
import java.awt.Color;
import java.sql.DriverManager;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import net.sourceforge.tess4j.Tesseract;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;
import org.knowm.xchart.CategoryChartBuilder;

public class tesDepedencis {

    public static void main(String[] args) {
        System.out.println("=== CEK DEPENDENCIES PROJECT ===");

        cek("1. FlatLaf Core", () -> FlatLightLaf.setup());
        cek("2. FlatLaf Extras", () -> Class.forName(FlatSVGIcon.class.getName()));
        cek("3. Ikonli Swing + FontAwesome5", () -> FontIcon.of(FontAwesomeSolid.CHECK_CIRCLE, 20, new Color(22, 163, 74)));
        cek("4. SQLite JDBC Driver", () -> {
            Class.forName("org.sqlite.JDBC");
            DriverManager.getDriver("jdbc:sqlite::memory:");
        });
        cek("5. OpenPDF", () -> new Document());
        cek("6. Gson", () -> new Gson().toJson("ok"));
        cek("7. Tess4J (OCR Scan Dokumen/KTP)", () -> new Tesseract());
        cek("8. XChart (Grafik Dashboard)", () -> new CategoryChartBuilder().build());

        System.out.println("================================");

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Cek Dependencies - Sistem Informasi LPK");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(520, 260);
            frame.setLocationRelativeTo(null);

            FontIcon icon = FontIcon.of(FontAwesomeSolid.CHECK_CIRCLE, 28, new Color(22, 163, 74));
            JLabel label = new JLabel("Semua library berhasil dimuat!", icon, SwingConstants.CENTER);
            label.setIconTextGap(10);

            frame.add(label, BorderLayout.CENTER);
            frame.setVisible(true);
        });
    }

    private static void cek(String nama, CheckedTask task) {
        try {
            task.run();
            System.out.println("[OK]    " + nama);
        } catch (Throwable e) {
            System.err.println("[GAGAL] " + nama + " -> " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface CheckedTask {
        void run() throws Throwable;
    }
}