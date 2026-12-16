package com.scholarshipsync.core.view.common;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A flat, rounded button in the ScholarshipSync colours.
 * PRIMARY = dark sage, SECONDARY = cream with brown outline,
 * GHOST = transparent with cream outline (used on the dark header).
 */
public class RoundedButton extends JButton {

    public enum Style { PRIMARY, SECONDARY, GHOST }

    private final Style style;

    public RoundedButton(String text, Style style) {
        super(text);
        this.style = style;
        setFont(Theme.BUTTON_FONT);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setForeground(style == Style.SECONDARY ? Theme.BROWN : Theme.CREAM);
        int width = Math.max(120, getPreferredSize().width + 16);
        setPreferredSize(new Dimension(width, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        boolean pressed = getModel().isPressed();
        boolean hover = getModel().isRollover();
        Color fill;
        Color outline = null;

        if (!isEnabled()) {
            fill = Theme.CREAM_DARK;
            outline = Theme.CREAM_DARK;
        } else if (style == Style.PRIMARY) {
            fill = pressed ? Theme.SAGE_DARK.darker() : hover ? Theme.SAGE_DARK : Theme.SAGE;
        } else if (style == Style.SECONDARY) {
            fill = pressed ? Theme.CREAM_DARK.darker() : hover ? Theme.CREAM_DARK : Theme.OFFWHITE;
            outline = Theme.OUTLINE;
        } else {
            fill = hover || pressed ? Theme.SAGE_DARK : Theme.SAGE;
            outline = Theme.CREAM;
        }

        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        if (outline != null) {
            g2.setColor(outline);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
