package com.kkp.app.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.prefs.Preferences;
import javax.swing.JComponent;

public class ThemeManager {

    private static final String PREF_KEY_TEMA = "app_theme_mode";
    public static final String TEMA_SISTEM = "sistem";
    public static final String TEMA_TERANG = "terang";
    public static final String TEMA_GELAP = "gelap";

    private static boolean initialized = false;

    public static void init() {
        if (!initialized) {
            // Daftarkan folder resources/com/kkp/app/theme/ sebagai sumber styling global
            FlatLaf.registerCustomDefaultsSource("com.kkp.app.theme");
            initialized = true;
        }
        terapkanTemaTersimpan();
    }

    public static void terapkanTemaTersimpan() {
        Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
        String mode = prefs.get(PREF_KEY_TEMA, TEMA_SISTEM);
        terapkanTema(mode);
    }

    public static String getModeTersimpan() {
        Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
        return prefs.get(PREF_KEY_TEMA, TEMA_SISTEM);
    }

    public static void terapkanTema(String mode) {
        if (!initialized) {
            FlatLaf.registerCustomDefaultsSource("com.kkp.app.theme");
            initialized = true;
        }
        Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
        prefs.put(PREF_KEY_TEMA, mode);

        boolean pakaiGelap;
        if (TEMA_GELAP.equals(mode)) {
            pakaiGelap = true;
        } else if (TEMA_TERANG.equals(mode)) {
            pakaiGelap = false;
        } else {
            pakaiGelap = apakahSistemModeGelap();
        }

        try {
            if (pakaiGelap) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            FlatLaf.updateUI();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static boolean isDarkMode() {
        return FlatLaf.isLafDark();
    }

    // Helper untuk menerapkan Style Class global pada komponen tertentu tanpa hardcode warna
    public static void applyStyleClass(JComponent comp, String styleClass) {
        comp.putClientProperty("FlatLaf.styleClass", styleClass);
    }

    // Getter warna semantik sesuai mode aktif (untuk chart / renderer tabel / badge status)
    public static Color getBgColor() {
        return isDarkMode() ? Color.decode("#111317") : Color.decode("#FAF9F6");
    }

    public static Color getCardColor() {
        return isDarkMode() ? Color.decode("#1A1D24") : Color.decode("#FFFFFF");
    }

    public static Color getSidebarColor() {
        return isDarkMode() ? Color.decode("#15181E") : Color.decode("#F2F0EB");
    }

    public static Color getPrimaryColor() {
        return isDarkMode() ? Color.decode("#60A5FA") : Color.decode("#1E40AF");
    }

    public static Color getAccentColor() {
        return isDarkMode() ? Color.decode("#F87171") : Color.decode("#E04F3E");
    }

    public static Color getBorderColor() {
        return isDarkMode() ? Color.decode("#2A2F3A") : Color.decode("#E5E2DC");
    }

    public static Color getSuccessColor() {
        return isDarkMode() ? Color.decode("#4ADE80") : Color.decode("#16A34A");
    }

    public static Color getWarningColor() {
        return isDarkMode() ? Color.decode("#FBBF24") : Color.decode("#D97706");
    }

    public static Color getErrorColor() {
        return isDarkMode() ? Color.decode("#F87171") : Color.decode("#DC2626");
    }

    private static boolean apakahSistemModeGelap() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            try {
                Process process = new ProcessBuilder(
                        "reg", "query",
                        "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize",
                        "/v", "AppsUseLightTheme"
                ).start();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.contains("AppsUseLightTheme")) {
                            return line.trim().endsWith("0x0");
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }
}
