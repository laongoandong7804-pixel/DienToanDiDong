package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UITheme {
    public static final Color PRIMARY = new Color(79, 70, 229);
    public static final Color PRIMARY_DARK = new Color(67, 56, 202);
    public static final Color PRIMARY_SOFT = new Color(238, 242, 255);
    public static final Color BG_LIGHT = new Color(247, 248, 252);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(241, 243, 248);
    public static final Color BORDER_GRAY = new Color(226, 232, 240);
    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color BUBBLE_ME = new Color(79, 70, 229);
    public static final Color BUBBLE_OTHER = new Color(241, 243, 248);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color WARNING = new Color(245, 158, 11);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    public static void applyNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("Table.selectionBackground", new Color(224, 231, 255));
        UIManager.put("Table.selectionForeground", TEXT_DARK);
        UIManager.put("TabbedPane.selected", SURFACE);
        UIManager.put("TabbedPane.contentAreaColor", BG_LIGHT);
        UIManager.put("TabbedPane.borderHightlightColor", BORDER_GRAY);
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(BORDER_GRAY));
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        btn.setOpaque(true);
        return btn;
    }

    public static JTextField createTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setPreferredSize(new Dimension(180, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(7, 11, 7, 11)
        ));
        if (placeholder != null) tf.setToolTipText(placeholder);
        return tf;
    }

    public static JPasswordField createPasswordField(String placeholder) {
        JPasswordField tf = new JPasswordField();
        tf.setFont(FONT_BODY);
        tf.setPreferredSize(new Dimension(180, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(7, 11, 7, 11)
        ));
        if (placeholder != null) tf.setToolTipText(placeholder);
        return tf;
    }

    public static JPanel createCard(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(16, 16, 16, 16)
        ));
        return card;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_GRAY);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(224, 231, 255));
        table.setSelectionForeground(TEXT_DARK);
        table.getTableHeader().setBackground(SURFACE_ALT);
        table.getTableHeader().setForeground(TEXT_DARK);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setFont(FONT_BOLD);
    }
}