package com.kkp.app;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Insets;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import Pendaftaran.form;

public class pendaftatan {
    public static void main(String[] args) {
        UIManager.put("TabbedPane.background", Color.WHITE);
        UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
        UIManager.put("TabbedPane.underlineColor", new Color(37, 99, 235));
        UIManager.put("TabbedPane.tabHeight", 38);
        UIManager.put("TabbedPane.tabInsets", new Insets(8, 18, 8, 18));
        UIManager.put("TabbedPane.showTabSeparators", false);
        UIManager.put("TabbedPane.contentSeparatorHeight", 0);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Button.arc", 12); 
        UIManager.put("Button.margin", new Insets(6, 14, 6, 14));
        UIManager.put("ComboBox.arc", 12); 
        UIManager.put("ComboBox.padding", new Insets(4, 10, 4, 10)); 
        UIManager.put("ComboBox.buttonArrowHoverColor", new Color(37, 99, 235)); 
        UIManager.put("TextArea.margin", new Insets(8, 10, 8, 10));
        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {
            new form().setVisible(true);
        });
    }
}