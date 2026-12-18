package UI.theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;


public final class Theme {

    // ---- palette ----
    public static final Color NAVY = new Color(0x0F2A43);
    public static final Color NAVY_HOVER = new Color(0x1A3D5C);
    public static final Color NAVY_SELECTED = new Color(0x245B84);
    public static final Color TEAL = new Color(0x14A8A0);
    public static final Color BLUE = new Color(0x2779C9);
    public static final Color ORANGE = new Color(0xF5A142);
    public static final Color PURPLE = new Color(0x7C69C5);
    public static final Color GREEN = new Color(0x2E9E6B);
    public static final Color RED = new Color(0xD9534F);

    public static final Color BACKGROUND = new Color(0xF3F6FA);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(0xDCE3EC);
    public static final Color ROW_ALT = new Color(0xF7F9FC);
    public static final Color ROW_SELECTED = new Color(0xDCEBFA);

    public static final Color TEXT = new Color(0x16324F);
    public static final Color TEXT_MUTED = new Color(0x6B7C93);
    public static final Color TEXT_ON_DARK = Color.WHITE;
    public static final Color TEXT_ON_DARK_MUTED = new Color(0xA9BBD0);

    // ---- spacing (pixels) ----
    public static final int SPACE_XS = 4;
    public static final int SPACE_SM = 8;
    public static final int SPACE_MD = 16;
    public static final int SPACE_LG = 24;
    public static final int CARD_ARC = 14;
    public static final int SIDEBAR_WIDTH = 230;

    // ---- fonts ----
    private static final String FAMILY = "SansSerif";

    public static final Font FONT_BODY = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FAMILY, Font.PLAIN, 11);
    public static final Font FONT_TITLE = new Font(FAMILY, Font.BOLD, 20);
    public static final Font FONT_SECTION = new Font(FAMILY, Font.BOLD, 15);
    public static final Font FONT_STAT = new Font(FAMILY, Font.BOLD, 26);

    private static boolean installed;

    private Theme() {
    }

    
    public static synchronized void install() {
        if (installed) {
            return;
        }
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            
        }
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("ToolTip.font", FONT_SMALL);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BOLD);
        installed = true;
    }

    // ---- helpers ----

    
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(SPACE_MD, SPACE_MD, SPACE_MD, SPACE_MD));
    }

    public static Border padding(int all) {
        return BorderFactory.createEmptyBorder(all, all, all, all);
    }

    public static Border padding(int vertical, int horizontal) {
        return BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal);
    }

    public static JLabel titleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SECTION);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    
    public static JButton primaryButton(String text) {
        return styledButton(text, BLUE, Color.WHITE);
    }

    
    public static JButton successButton(String text) {
        return styledButton(text, TEAL, Color.WHITE);
    }

    
    public static JButton dangerButton(String text) {
        return styledButton(text, RED, Color.WHITE);
    }

    
    public static JButton secondaryButton(String text) {
        JButton button = styledButton(text, SURFACE, TEXT);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        return button;
    }

    private static JButton styledButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        
        button.setUI(new BasicButtonUI());
        button.setFont(FONT_BOLD);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.getAccessibleContext().setAccessibleName(text);
        return button;
    }
}
