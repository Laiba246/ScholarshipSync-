package com.scholarshipsync.core.view.common;

import com.scholarshipsync.core.controller.AuthController;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.enums.Role;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * The home screen of a role: one tile for each thing that role can do.
 * The same class is used for the Student, Admin, Committee and Marketing
 * dashboards; only the list of tiles is different.
 */
public class DashboardPanel extends ScreenPanel {
    private final AuthController facade;

    /** One tile: where it leads, its title and a short description. */
    public static class Tile {
        private final String screen;
        private final String title;
        private final String description;

        public Tile(String screen, String title, String description) {
            this.screen = screen;
            this.title = title;
            this.description = description;
        }
    }

    private final Role role;

    public DashboardPanel(Navigator nav, AuthController facade, Role role, List<Tile> tiles) {
        super(nav, role.getLabel() + " Dashboard", "Welcome", false);
        this.facade = facade;
        this.role = role;

        int columns = tiles.size() == 4 ? 2 : tiles.size();
        JPanel grid = new JPanel(new GridLayout(0, columns, 24, 24));
        grid.setOpaque(false);
        for (Tile tile : tiles) {
            grid.add(buildTile(tile));
        }

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(grid);
        body.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.add(Theme.muted("ScholarshipSync  \u2022  Your Future, In Sync."));
        body.add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildTile(Tile tile) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Theme.OFFWHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.OUTLINE, 1),
                BorderFactory.createCompoundBorder(new MatteBorder(5, 0, 0, 0, Theme.SAGE),
                        new EmptyBorder(16, 20, 18, 20))));
        card.setPreferredSize(new Dimension(300, 175));

        JLabel title = Theme.heading(tile.title);
        JTextArea description = Theme.infoText();
        description.setText(tile.description);
        description.setFont(Theme.SMALL_FONT);
        description.setForeground(Theme.BROWN_MUTED);

        RoundedButton open = Theme.primaryButton("Open");
        open.addActionListener(e -> nav.show(tile.screen));
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(open);

        card.add(title, BorderLayout.NORTH);
        card.add(description, BorderLayout.CENTER);
        card.add(buttonRow, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void onShow() {
        User user = facade.getCurrentUser();
        if (user != null) {
            setSubtitle("Welcome, " + user.getName());
        }
    }

    public Role getRole() {
        return role;
    }
}
