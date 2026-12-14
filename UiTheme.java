package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/** Màu sắc, phông chữ dùng chung cho tất cả form. */
public class UiTheme {

    public static final Color MAU_CHINH = new Color(30, 111, 190);
    public static final Color MAU_NEN = new Color(240, 244, 249);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_DAM = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_TIEU_DE = new Font("Segoe UI", Font.BOLD, 24);

    /** Gọi 1 lần trước khi mở form đầu tiên. */
    public static void apply() {
        String[] keys = {
            "Label.font", "TextField.font", "PasswordField.font", "Button.font",
            "ComboBox.font", "Table.font", "TableHeader.font", "TitledBorder.font",
            "OptionPane.messageFont", "OptionPane.buttonFont"
        };
        for (String k : keys) {
            UIManager.put(k, FONT);
        }
        UIManager.put("Table.rowHeight", 26);
    }

    public static JButton nut(String text) {
        JButton b = new JButton(text);
        b.setBackground(MAU_CHINH);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_DAM);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JLabel tieuDe(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(FONT_TIEU_DE);
        l.setForeground(MAU_CHINH);
        return l;
    }
}
