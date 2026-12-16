package com.scholarshipsync.core.view.common;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * A neat two-column form: labels on the left (all the same width) and
 * input controls on the right (all stretched to the same right edge).
 * Using it everywhere keeps all screens symmetrical.
 */
public class FormPanel extends JPanel {
    private final int labelWidth;
    private int row = 0;

    public FormPanel(int labelWidth) {
        super(new GridBagLayout());
        this.labelWidth = labelWidth;
        setOpaque(false);
    }

    /** Adds a label and a one-line control (text box, combo box...). */
    public void addRow(String labelText, JComponent field) {
        addRow(labelText, field, false);
    }

    /** If 'grow' is true the control also takes the extra height (for text areas). */
    public void addRow(String labelText, JComponent field, boolean grow) {
        JLabel label = Theme.label(labelText);
        label.setVerticalAlignment(SwingConstants.TOP);
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        label.setPreferredSize(new Dimension(labelWidth, Theme.FIELD_HEIGHT));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 10, 0);

        c.gridx = 0;
        c.weightx = 0;
        add(label, c);

        c.gridx = 1;
        c.weightx = 1;
        c.weighty = grow ? 1 : 0;
        c.fill = grow ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
        add(field, c);
        row++;
    }

    /** Pushes all rows to the top. Call after the last row if no row grows. */
    public void finish() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.gridx = 0;
        c.gridwidth = 2;
        c.weighty = 1;
        add(new JPanel() {
            {
                setOpaque(false);
            }
        }, c);
    }
}
