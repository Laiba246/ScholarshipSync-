package com.scholarshipsync.core.view.common;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/**
 * The look of ScholarshipSync in one place: dark sage, cream and brown.
 * Every screen builds its controls through these helpers, so text boxes,
 * buttons and tables always have the same size, outline and colour.
 */
public final class Theme {

    // ---- colours ----
    public static final Color SAGE = new Color(0x4B, 0x5F, 0x4E);
    public static final Color SAGE_DARK = new Color(0x3A, 0x4B, 0x3D);
    public static final Color CREAM = new Color(0xF5, 0xEE, 0xDC);
    public static final Color CREAM_DARK = new Color(0xE8, 0xDE, 0xC4);
    public static final Color OFFWHITE = new Color(0xFF, 0xFC, 0xF5);
    public static final Color BROWN = new Color(0x5C, 0x40, 0x2B);
    public static final Color BROWN_MUTED = new Color(0x8D, 0x75, 0x60);
    public static final Color OUTLINE = new Color(0x9C, 0x7B, 0x5C);
    public static final Color ERROR = new Color(0xA8, 0x3F, 0x35);
    public static final Color SUCCESS = new Color(0x3F, 0x6B, 0x45);

    // ---- fonts ----
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    // ---- sizes shared by all screens ----
    public static final int FIELD_HEIGHT = 38;

    private Theme() {
    }

    /** Makes pop-up dialogs match the theme. Call once at start-up. */
    public static void install() {
        UIManager.put("OptionPane.background", CREAM);
        UIManager.put("Panel.background", CREAM);
        UIManager.put("OptionPane.messageForeground", BROWN);
        UIManager.put("OptionPane.messageFont", BODY_FONT);
        UIManager.put("OptionPane.buttonFont", BODY_FONT);
        UIManager.put("Button.background", OFFWHITE);
        UIManager.put("Button.foreground", BROWN);
    }

    // =====================================================================
    // Labels
    // =====================================================================

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT);
        label.setForeground(BROWN);
        return label;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING_FONT);
        label.setForeground(BROWN);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL_FONT);
        label.setForeground(BROWN_MUTED);
        return label;
    }

    /** Shows a red (error) or green (success) message in a status label. */
    public static void message(JLabel label, String text, boolean error) {
        label.setForeground(error ? ERROR : SUCCESS);
        label.setText(text == null || text.isEmpty() ? " " : text);
    }

    // =====================================================================
    // Input controls
    // =====================================================================

    public static Border fieldBorder() {
        return BorderFactory.createCompoundBorder(new LineBorder(OUTLINE, 1), new EmptyBorder(4, 10, 4, 10));
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        styleTextComponent(field);
        field.setBorder(fieldBorder());
        field.setPreferredSize(new Dimension(220, FIELD_HEIGHT));
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        styleTextComponent(field);
        field.setBorder(fieldBorder());
        field.setEchoChar('\u2022');
        field.setPreferredSize(new Dimension(220, FIELD_HEIGHT));
        return field;
    }

    /** Makes a text field look "locked": cream background, not editable. */
    public static void lock(JTextField field) {
        field.setEditable(false);
        field.setBackground(CREAM_DARK);
    }

    public static JTextArea textArea() {
        JTextArea area = new JTextArea();
        styleTextComponent(area);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(6, 10, 6, 10));
        return area;
    }

    /** Puts a text area in an outlined scroll pane with the given height. */
    public static JScrollPane areaScroll(JTextArea area, int height) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(new LineBorder(OUTLINE, 1));
        scroll.getViewport().setBackground(area.getBackground());
        scroll.setPreferredSize(new Dimension(220, height));
        styleScrollBars(scroll);
        return scroll;
    }

    /** A read-only text block (no border, no background) for details panels. */
    public static JTextArea infoText() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(BODY_FONT);
        area.setForeground(BROWN);
        area.setBorder(null);
        return area;
    }

    /** A transparent scroll pane without border, for info text inside cards. */
    public static JScrollPane plainScroll(JComponent view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        styleScrollBars(scroll);
        return scroll;
    }

    private static void styleTextComponent(javax.swing.text.JTextComponent component) {
        component.setFont(BODY_FONT);
        component.setForeground(BROWN);
        component.setBackground(OFFWHITE);
        component.setCaretColor(BROWN);
        component.setSelectionColor(SAGE);
        component.setSelectedTextColor(CREAM);
    }

    public static <T> JComboBox<T> comboBox(T[] items) {
        final JComboBox<T> box = new JComboBox<T>(new DefaultComboBoxModel<T>(items));
        box.setUI(new BasicComboBoxUI() {
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(OFFWHITE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected JButton createArrowButton() {
                BasicArrowButton arrow = new BasicArrowButton(BasicArrowButton.SOUTH,
                        CREAM_DARK, OUTLINE, BROWN, OFFWHITE);
                arrow.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, OUTLINE));
                return arrow;
            }
        });
        box.setFont(BODY_FONT);
        box.setForeground(BROWN);
        box.setBackground(OFFWHITE);
        box.setBorder(new LineBorder(OUTLINE, 1));
        box.setPreferredSize(new Dimension(220, FIELD_HEIGHT));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setBorder(new EmptyBorder(4, 10, 4, 10));
                setFont(BODY_FONT);
                if (index >= 0 && selected) {
                    setBackground(SAGE);
                    setForeground(CREAM);
                } else {
                    setBackground(OFFWHITE);
                    setForeground(BROWN);
                }
                return this;
            }
        });
        return box;
    }

    // =====================================================================
    // Buttons and cards
    // =====================================================================

    public static RoundedButton primaryButton(String text) {
        return new RoundedButton(text, RoundedButton.Style.PRIMARY);
    }

    public static RoundedButton secondaryButton(String text) {
        return new RoundedButton(text, RoundedButton.Style.SECONDARY);
    }

    public static RoundedButton ghostButton(String text) {
        return new RoundedButton(text, RoundedButton.Style.GHOST);
    }

    /** An off-white box with a brown outline, used to group content. */
    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(OFFWHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(OUTLINE, 1), new EmptyBorder(16, 18, 16, 18)));
        return panel;
    }

    // =====================================================================
    // Tables
    // =====================================================================

    /** A table model whose cells cannot be edited. */
    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(BODY_FONT);
        table.setForeground(BROWN);
        table.setBackground(OFFWHITE);
        table.setRowHeight(32);
        table.setGridColor(CREAM_DARK);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setSelectionBackground(SAGE);
        table.setSelectionForeground(CREAM);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(100, 36));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setBackground(SAGE);
                setForeground(CREAM);
                setFont(BUTTON_FONT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, false, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
        return table;
    }

    /** Sets the relative width of each column, e.g. widths(table, 100, 200, 100). */
    public static void widths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static JScrollPane tableScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(OUTLINE, 1));
        scroll.getViewport().setBackground(OFFWHITE);
        styleScrollBars(scroll);
        return scroll;
    }

    // =====================================================================
    // Scroll bars
    // =====================================================================

    private static void styleScrollBars(JScrollPane scroll) {
        scroll.getVerticalScrollBar().setUI(new SageScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        scroll.getHorizontalScrollBar().setUI(new SageScrollBarUI());
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 12));
    }

    /** A slim scroll bar with a brown thumb and a cream track. */
    private static class SageScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            super.configureScrollBarColors();
            thumbColor = OUTLINE;
            trackColor = CREAM_DARK;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return emptyButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return emptyButton();
        }

        private JButton emptyButton() {
            JButton button = new JButton();
            Dimension zero = new Dimension(0, 0);
            button.setPreferredSize(zero);
            button.setMinimumSize(zero);
            button.setMaximumSize(zero);
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
            g.setColor(trackColor);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle bounds) {
            if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(bounds.x + 2, bounds.y + 2, bounds.width - 4, bounds.height - 4, 8, 8);
            g2.dispose();
        }
    }
}
