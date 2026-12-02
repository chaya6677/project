package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Centralized Swing visual design tokens matching the Digital Library Management System reference UI.
 */
public final class ThemeConstants {
    public static final Color HEADER_BLUE = new Color(27, 67, 136);
    public static final Color NAV_BLUE = new Color(29, 77, 159);
    public static final Color ACTIVE_ORANGE = new Color(217, 130, 43);
    public static final Color CANVAS_BG = new Color(238, 241, 246);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color SEARCH_BG = new Color(220, 229, 242);
    public static final Color DANGER_RED = new Color(185, 28, 28);
    public static final Color MUTED_SLATE = new Color(100, 116, 139);
    public static final Color HEADER_LOGOUT_BG = new Color(78, 111, 168);
    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(71, 85, 105);
    public static final Color BORDER_SUBTLE = new Color(226, 232, 240);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 24);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD_BODY_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font MONO_FONT = new Font("Monospaced", Font.BOLD, 13);

    private ThemeConstants() {
    }

    public static JButton createActionButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(BOLD_BODY_FONT);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    public static JButton createNavButton(String text, boolean active) {
        return createActionButton(
                text,
                active ? ACTIVE_ORANGE : NAV_BLUE,
                active ? TEXT_DARK : Color.WHITE
        );
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(BODY_FONT);
        table.setForeground(TEXT_DARK);
        table.setGridColor(BORDER_SUBTLE);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_DARK);
        table.getTableHeader().setFont(BOLD_BODY_FONT);
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
    }

    public static JTextField createSearchField(String placeholder) {
        JTextField field = new JTextField();
        field.setBackground(SEARCH_BG);
        field.setForeground(TEXT_DARK);
        field.setFont(BODY_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 207, 230)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        field.setToolTipText(placeholder);
        return field;
    }
}
