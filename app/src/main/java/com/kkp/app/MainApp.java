package com.kkp.app;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Insets;
import java.awt.Dimension;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import Admin.Main;

public class MainApp {
    public static void main(String[] args) {
        UIManager.put("TabbedPane.background", Color.WHITE);
        UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
        UIManager.put("TabbedPane.underlineColor", new Color(37, 99, 235));
        UIManager.put("TabbedPane.tabHeight", 38);
        UIManager.put("TabbedPane.tabInsets", new Insets(8, 18, 8, 18));
        UIManager.put("TabbedPane.showTabSeparators", false);
        UIManager.put("TabbedPane.contentSeparatorHeight", 0);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Button.arc", 15); 
        UIManager.put("Button.margin", new Insets(6, 14, 6, 14));
        UIManager.put("ComboBox.arc", 12); 
        UIManager.put("ComboBox.padding", new Insets(4, 10, 4, 10)); 
        UIManager.put("ComboBox.buttonArrowHoverColor", new Color(37, 99, 235)); 
        UIManager.put("TextArea.margin", new Insets(8, 10, 8, 10));
        
        
        FlatLightLaf.setup();
        // Tampilan utama JTable
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", new Color(30, 41, 59));
        UIManager.put("Table.selectionBackground", new Color(219, 234, 254));
        UIManager.put("Table.selectionForeground", new Color(30, 64, 175));
        UIManager.put("Table.alternateRowColor", new Color(248, 250, 252)); // belang halus antar baris
        UIManager.put("Table.gridColor", new Color(226, 232, 240));
        UIManager.put("Table.rowHeight", 36);
        UIManager.put("Table.cellMargins", new Insets(6, 12, 6, 12));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false); // lebih bersih tanpa garis vertikal tebal
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));

        // Tampilan Header Tabel (JTableHeader)
        UIManager.put("TableHeader.background", new Color(241, 245, 249));
        UIManager.put("TableHeader.foreground", new Color(15, 23, 42));
        UIManager.put("TableHeader.height", 40);
        UIManager.put("TableHeader.separatorColor", new Color(226, 232, 240));
        UIManager.put("TableHeader.bottomSeparatorColor", new Color(203, 213, 225));
        
        //cek koneksi ke db
        java.sql.Connection c = Database.Koneksi.getConnection();
System.out.println("Status DB: " + (c != null ? "TERHUBUNG -> " + new java.io.File("astha_academy.db").getAbsolutePath() : "GAGAL"));

        //default set window full screen
        SwingUtilities.invokeLater(() -> {
            Main mainFrame = new Main();
            mainFrame.setResizable(true);
            mainFrame.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
            mainFrame.setVisible(true);
        });   }
}