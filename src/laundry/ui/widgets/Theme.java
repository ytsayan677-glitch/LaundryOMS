package laundry.ui.widgets;

import laundry.model.OrderStatus;

import javax.swing.*;
import java.awt.*;

/** Colours, fonts and global look & feel tweaks. */
public final class Theme {
    public static final Color BG = new Color(0xF4F6FB);
    public static final Color SIDEBAR = new Color(0x0F172A);
    public static final Color SIDEBAR_ALT = new Color(0x1E293B);
    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color PRIMARY_DARK = new Color(0x4338CA);
    public static final Color PRIMARY_SOFT = new Color(0xEEF2FF);
    public static final Color ACCENT = new Color(0x06B6D4);
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color SUCCESS = new Color(0x10B981);
    public static final Color WARN = new Color(0xF59E0B);
    public static final Color DANGER = new Color(0xEF4444);
    public static final Color INFO = new Color(0x3B82F6);
    public static final Color VIOLET = new Color(0x8B5CF6);

    private Theme() {
    }

    public static Font font(int style, float size) {
        return new Font("Segoe UI", style, 12).deriveFont(style, size);
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    public static Color statusColor(OrderStatus s) {
        switch (s) {
            case RECEIVED: return INFO;
            case PROCESSING: return WARN;
            case READY: return VIOLET;
            case DELIVERED: return SUCCESS;
            default: return DANGER;
        }
    }

    public static Graphics2D hints(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    public static void install() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        Font f = font(Font.PLAIN, 13.5f);
        for (String k : new String[]{"Label.font", "Button.font", "TextField.font", "ComboBox.font", "Table.font",
                "CheckBox.font", "ToolTip.font", "TextArea.font", "PasswordField.font", "List.font"}) {
            UIManager.put(k, f);
        }
        UIManager.put("ToolTip.background", SIDEBAR);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("CheckBox.foreground", TEXT);
        ToolTipManager.sharedInstance().setInitialDelay(300);
    }
}
