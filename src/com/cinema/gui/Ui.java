package com.cinema.gui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Factory methods that create the themed Swing components used across the application. */
public final class Ui {
    private Ui() { }

    // ---------------------------------------------------------------- buttons

    public static void applyButtonTheme(JButton b, Color background, Color foreground) {
        // BasicButtonUI avoids native Look & Feel delegates painting white buttons over the dark theme.
        b.setUI(new BasicButtonUI());
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setForeground(foreground);
        b.setBackground(background);
        b.setFocusPainted(false);
        b.setFont(Theme.BOLD);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JButton navButton(String text, Icon icon) {
        JButton b = new JButton(text, icon);
        applyButtonTheme(b, Theme.SIDEBAR, Theme.TEXT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setIconTextGap(12);
        b.setBorder(new EmptyBorder(12, 24, 12, 8));
        b.setFont(Theme.FONT);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(220, 44));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(Theme.PANEL2); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(Theme.SIDEBAR); }
        });
        return b;
    }

    public static JButton navButton(String text) {
        return navButton(text, null);
    }

    public static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        applyButtonTheme(b, color, Color.WHITE);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        return b;
    }

    public static JButton linkButton(String text) {
        JButton b = new JButton(text);
        applyButtonTheme(b, Theme.PANEL, Theme.PURPLE2);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorderPainted(false);
        return b;
    }

    // ----------------------------------------------------------- text inputs

    public static JTextField field(String placeholder) {
        JTextField f = new JTextField();
        styleInput(f, placeholder);
        return f;
    }

    public static JPasswordField passField(String placeholder) {
        JPasswordField f = new JPasswordField();
        styleInput(f, placeholder);
        return f;
    }

    private static void styleInput(JTextField f, String placeholder) {
        f.setFont(Theme.FONT);
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Color.WHITE);
        f.setBackground(Theme.PANEL2);
        f.setOpaque(true);
        f.setBorder(new CompoundBorder(new LineBorder(Theme.LINE, 1, true), new EmptyBorder(10, 12, 10, 12)));
        f.setPreferredSize(new Dimension(300, 42));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.setToolTipText(placeholder);
    }

    public static void styleArea(JTextArea a) {
        a.setBackground(Theme.PANEL2);
        a.setForeground(Theme.TEXT);
        a.setCaretColor(Color.WHITE);
        a.setFont(Theme.FONT);
        a.setBorder(new EmptyBorder(8, 8, 8, 8));
    }

    /** Runs the action whenever the text of the component changes. */
    public static void onTextChange(JTextComponent c, Runnable action) {
        c.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    // ---------------------------------------------------------------- labels

    public static JLabel label(String text, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.TEXT);
        l.setFont(Theme.font(bold ? Font.BOLD : Font.PLAIN, size));
        return l;
    }

    public static JLabel heading(String text) { return label(text, 23, true); }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.MUTED);
        l.setFont(Theme.FONT);
        return l;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.TEXT);
        l.setFont(Theme.BOLD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // ---------------------------------------------------------------- panels

    public static JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Theme.PANEL);
        p.setBorder(new CompoundBorder(new LineBorder(Theme.LINE, 1, true), new EmptyBorder(20, 20, 20, 20)));
        return p;
    }

    public static JPanel stat(String title, Object value) {
        JPanel p = cardPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(muted(title));
        p.add(Box.createVerticalStrut(12));
        p.add(label(String.valueOf(value), 26, true));
        return p;
    }

    public static JPanel actions(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        for (JButton b : buttons) p.add(b);
        return p;
    }

    public static JPanel formGrid(String[] labels, JComponent[] components) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.PANEL);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 7, 7, 7);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0;
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            p.add(muted(labels[i]), g);
            g.gridx = 1;
            g.weightx = 1;
            p.add(components[i], g);
            g.weightx = 0;
        }
        return p;
    }

    public static void plainScroll(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
    }

    // ---------------------------------------------------------------- tables

    public static DefaultTableModel tableModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(40);
        t.setFont(Theme.FONT);
        t.setForeground(Theme.TEXT);
        t.setBackground(Theme.PANEL);
        t.setGridColor(Theme.LINE);
        t.setSelectionBackground(Theme.SELECTION);
        t.setSelectionForeground(Color.WHITE);
        t.setFillsViewportHeight(true);
        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 42));
        header.setOpaque(true);
        header.setBackground(Theme.PANEL2);
        header.setForeground(Theme.TEXT);
        header.setFont(Theme.BOLD);
        header.setDefaultRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel cell = new JLabel(value == null ? "" : value.toString());
            cell.setOpaque(true);
            cell.setBackground(Theme.PANEL2);
            cell.setForeground(Theme.TEXT);
            cell.setFont(Theme.BOLD);
            cell.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 1, Theme.LINE), new EmptyBorder(0, 12, 0, 12)));
            cell.setHorizontalAlignment(SwingConstants.LEFT);
            return cell;
        });
        return t;
    }

    public static JScrollPane tableScroll(JTable table) {
        JScrollPane s = new JScrollPane(table);
        s.setBorder(new LineBorder(Theme.LINE));
        s.getViewport().setBackground(Theme.PANEL);
        return s;
    }

    // --------------------------------------------------------------- dialogs

    public static void msg(Component parent, String text, int type) {
        JOptionPane.showMessageDialog(parent, text, "My Cinema", type);
    }

    public static boolean confirm(Component parent, String text) {
        return JOptionPane.showConfirmDialog(parent, text, "My Cinema", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
