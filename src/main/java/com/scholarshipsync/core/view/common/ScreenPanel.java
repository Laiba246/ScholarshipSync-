package com.scholarshipsync.core.view.common;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Base class of every screen after login. It draws the dark-sage header
 * (title, subtitle, Dashboard and Logout buttons) and gives subclasses an
 * empty cream 'body' to fill. This keeps all screens identical in layout.
 */
public abstract class ScreenPanel extends JPanel implements Screen {

    protected final Navigator nav;
    protected final JPanel body = new JPanel(new BorderLayout());

    private final JLabel subtitleLabel;

    protected ScreenPanel(Navigator nav, String title, String subtitle,
                          boolean showDashboardButton) {
        super(new BorderLayout());
        this.nav = nav;
        setBackground(Theme.CREAM);

        // ---- header ----
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SAGE);
        header.setBorder(new EmptyBorder(0, 32, 0, 32));
        header.setPreferredSize(new Dimension(100, 84));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.CREAM);

        subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.SMALL_FONT);
        subtitleLabel.setForeground(Theme.CREAM_DARK);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(javax.swing.Box.createVerticalGlue());
        texts.add(titleLabel);
        texts.add(javax.swing.Box.createVerticalStrut(4));
        texts.add(subtitleLabel);
        texts.add(javax.swing.Box.createVerticalGlue());
        header.add(texts, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 23));
        buttons.setOpaque(false);
        if (showDashboardButton) {
            RoundedButton dashboard = Theme.ghostButton("Dashboard");
            dashboard.addActionListener(e -> nav.showHome());
            buttons.add(dashboard);
        }
        RoundedButton logout = Theme.ghostButton("Logout");
        logout.addActionListener(e -> nav.logout());
        buttons.add(logout);
        header.add(buttons, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ---- body ----
        body.setBackground(Theme.CREAM);
        body.setBorder(new EmptyBorder(22, 32, 22, 32));
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void onShow() {
        // Screens that need to reload data override this method.
    }

    protected void setSubtitle(String text) {
        subtitleLabel.setText(text);
    }

    /** Two equal columns with a gap in the middle: keeps every screen symmetrical. */
    protected JPanel twoColumns(JComponent left, JComponent right) {
        JPanel panel = new JPanel(new GridLayout(1, 2, 24, 0));
        panel.setOpaque(false);
        panel.add(left);
        panel.add(right);
        return panel;
    }

    /** A card that holds a heading above some content. */
    protected JPanel titledCard(String heading, JComponent content) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(Theme.heading(heading), BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /** A right-aligned row of buttons. */
    protected JPanel buttonRow(JComponent... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        row.setOpaque(false);
        for (JComponent button : buttons) {
            row.add(button);
        }
        return row;
    }

    /** Status label (left) with a button row (right), placed under a card or table. */
    protected JPanel footer(JLabel status, JComponent buttons) {
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        footer.add(status, BorderLayout.CENTER);
        footer.add(buttons, BorderLayout.EAST);
        return footer;
    }

    /** An empty status label that keeps its height so layouts do not jump. */
    protected JLabel statusLabel() {
        JLabel label = Theme.label(" ");
        label.setFont(Theme.SMALL_FONT);
        return label;
    }

    // ---- pop-up messages ----

    protected void info(String message) {
        JOptionPane.showMessageDialog(this, message, "ScholarshipSync", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "ScholarshipSync", JOptionPane.WARNING_MESSAGE);
    }

    protected boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "ScholarshipSync",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
