package com.scholarshipsync.core.view.auth;

import com.scholarshipsync.core.controller.AuthController;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.common.validation.common.Validator;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.RoundedButton;
import com.scholarshipsync.core.view.common.Screen;
import com.scholarshipsync.core.view.common.Theme;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;

/**
 * Login screen (Use case: Authenticate Students / staff login).
 * Left half shows the ScholarshipSync brand on dark sage, right half holds
 * the sign-in form on cream.
 */
public class LoginPanel extends JPanel implements Screen {

    private static final int FORM_WIDTH = 340;

    private final Navigator nav;
    private final AuthController facade;

    private final JComboBox<Role> roleBox = Theme.comboBox(Role.values());
    private final JLabel idLabel = Theme.label("Registration Number");
    private final JTextField idField = Theme.textField();
    private final JPasswordField passwordField = Theme.passwordField();
    private final JCheckBox showPassword = new JCheckBox("Show password");
    private final JLabel messageLabel = new JLabel(" ");

    public LoginPanel(Navigator nav, AuthController facade) {
        this.nav = nav;
        this.facade = facade;
        setLayout(new GridLayout(1, 2));
        add(buildBrandPanel());
        add(buildFormPanel());
    }

    // =====================================================================
    // Left side: brand
    // =====================================================================

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(Theme.SAGE);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        JComponent logo = new LogoMark();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel name = new JLabel("ScholarshipSync");
        name.setFont(new Font("Segoe UI", Font.BOLD, 36));
        name.setForeground(Theme.CREAM);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Your Future, In Sync.");
        tagline.setFont(new Font("Segoe UI", Font.ITALIC, 18));
        tagline.setForeground(Theme.CREAM_DARK);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel line = new JPanel();
        line.setBackground(Theme.CREAM_DARK);
        line.setMaximumSize(new Dimension(60, 2));
        line.setPreferredSize(new Dimension(60, 2));
        line.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel system = new JLabel("University Scholarship Management System");
        system.setFont(Theme.SMALL_FONT);
        system.setForeground(Theme.CREAM_DARK);
        system.setAlignmentX(Component.CENTER_ALIGNMENT);

        column.add(logo);
        column.add(Box.createVerticalStrut(22));
        column.add(name);
        column.add(Box.createVerticalStrut(8));
        column.add(tagline);
        column.add(Box.createVerticalStrut(26));
        column.add(line);
        column.add(Box.createVerticalStrut(26));
        column.add(system);

        brand.add(column);
        return brand;
    }

    /** A cream circle with a sage "S", drawn in code so no image file is needed. */
    private static class LogoMark extends JComponent {
        LogoMark() {
            setPreferredSize(new Dimension(88, 88));
            setMaximumSize(new Dimension(88, 88));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.CREAM);
            g2.fillOval(0, 0, 87, 87);
            g2.setColor(Theme.OUTLINE);
            g2.drawOval(4, 4, 79, 79);
            g2.setColor(Theme.SAGE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 46));
            int textWidth = g2.getFontMetrics().stringWidth("S");
            g2.drawString("S", (88 - textWidth) / 2, 61);
            g2.dispose();
        }
    }

    // =====================================================================
    // Right side: form
    // =====================================================================

    private JPanel buildFormPanel() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.CREAM);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(FORM_WIDTH, 440));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcome.setForeground(Theme.BROWN);

        JLabel subtitle = Theme.muted("Sign in to continue to ScholarshipSync.");

        JLabel roleLabel = Theme.label("Sign in as");
        passwordField.setToolTipText("Your account password");
        JLabel passwordLabel = Theme.label("Password");

        showPassword.setOpaque(false);
        showPassword.setFont(Theme.SMALL_FONT);
        showPassword.setForeground(Theme.BROWN);
        showPassword.setFocusPainted(false);
        showPassword.addActionListener(e ->
                passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : '\u2022'));

        messageLabel.setFont(Theme.SMALL_FONT);
        messageLabel.setForeground(Theme.ERROR);

        RoundedButton signIn = Theme.primaryButton("Sign In");
        signIn.setPreferredSize(new Dimension(FORM_WIDTH, 42));

        roleBox.addActionListener(e -> updateIdLabel());
        idField.addActionListener(e -> signIn());
        passwordField.addActionListener(e -> signIn());
        signIn.addActionListener(e -> signIn());

        form.add(left(welcome, 0));
        form.add(Box.createVerticalStrut(6));
        form.add(left(subtitle, 0));
        form.add(Box.createVerticalStrut(28));
        form.add(left(roleLabel, 0));
        form.add(Box.createVerticalStrut(6));
        form.add(left(roleBox, Theme.FIELD_HEIGHT));
        form.add(Box.createVerticalStrut(14));
        form.add(left(idLabel, 0));
        form.add(Box.createVerticalStrut(6));
        form.add(left(idField, Theme.FIELD_HEIGHT));
        form.add(Box.createVerticalStrut(14));
        form.add(left(passwordLabel, 0));
        form.add(Box.createVerticalStrut(6));
        form.add(left(passwordField, Theme.FIELD_HEIGHT));
        form.add(Box.createVerticalStrut(8));
        form.add(left(showPassword, 0));
        form.add(Box.createVerticalStrut(10));
        form.add(left(messageLabel, 0));
        form.add(Box.createVerticalStrut(10));
        form.add(left(signIn, 42));

        right.add(form);
        return right;
    }

    /** Left-aligns a component and gives it the full form width (height 0 = natural height). */
    private JComponent left(JComponent component, int height) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (height > 0) {
            component.setPreferredSize(new Dimension(FORM_WIDTH, height));
            component.setMaximumSize(new Dimension(FORM_WIDTH, height));
        }
        return component;
    }

    private void updateIdLabel() {
        Role role = (Role) roleBox.getSelectedItem();
        idLabel.setText(role == Role.STUDENT ? "Registration Number" : "Username");
    }

    // =====================================================================
    // Behaviour
    // =====================================================================

    private void signIn() {
        Role role = (Role) roleBox.getSelectedItem();
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (Validator.isBlank(id) || Validator.isBlank(password)) {
            showError("Please enter your " + idLabel.getText().toLowerCase() + " and password.");
            return;
        }
        if (role == Role.STUDENT && !Validator.isValidStudentId(id)) {
            showError("Registration number must be 11 digits, e.g. 04072413020.");
            return;
        }
        User user = facade.login(role, id, password);
        if (user == null) {
            showError("Invalid login details for the selected role.");
            return;
        }
        nav.showHome();
    }

    private void showError(String text) {
        Theme.message(messageLabel, text, true);
    }

    @Override
    public void onShow() {
        roleBox.setSelectedIndex(0);
        idField.setText("");
        passwordField.setText("");
        showPassword.setSelected(false);
        passwordField.setEchoChar('\u2022');
        messageLabel.setText(" ");
        updateIdLabel();
    }
}
