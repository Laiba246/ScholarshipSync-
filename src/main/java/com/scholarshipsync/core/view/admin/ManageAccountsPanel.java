package com.scholarshipsync.core.view.admin;

import com.scholarshipsync.common.validation.common.Validator;
import com.scholarshipsync.core.controller.AuthController;
import com.scholarshipsync.core.model.domain.Staff;
import com.scholarshipsync.core.model.domain.Student;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.model.constants.Programs;
import com.scholarshipsync.core.view.common.FormPanel;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.RoundedButton;
import com.scholarshipsync.core.view.common.ScreenPanel;
import com.scholarshipsync.core.view.common.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.util.regex.Pattern;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Allows administrators to create student and staff login accounts. */
public final class ManageAccountsPanel extends ScreenPanel {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final AuthController auth;
    private final JTextField nameField = Theme.textField();
    private final JTextField emailField = Theme.textField();
    private final JTextField idField = Theme.textField();
    private final JComboBox<Role> roleBox = Theme.comboBox(new Role[]{
            Role.STUDENT, Role.COMMITTEE, Role.MARKETING
    });
    private final JComboBox<String> programBox = Theme.comboBox(Programs.ALL);
    private final JTextField designationField = Theme.textField();
    private final JPanel detailFields = new JPanel(new CardLayout());
    private final JPasswordField passwordField = Theme.passwordField();
    private final JPasswordField confirmPasswordField = Theme.passwordField();
    private final JLabel status = statusLabel();
    private final JPanel formCard = Theme.card();

    public ManageAccountsPanel(Navigator nav, AuthController auth) {
        super(nav, "Manage Accounts", "Create student and staff accounts", true);
        this.auth = auth;

        FormPanel form = new FormPanel(170);
        form.addRow("Full name", nameField);
        form.addRow("Email address", emailField);
        form.addRow("Account type", roleBox);
        form.addRow("Registration number / username", idField);
        detailFields.setOpaque(false);
        detailFields.add(programBox, "student");
        detailFields.add(designationField, "staff");
        form.addRow("Program / designation", detailFields);
        form.addRow("Password (min. 8 characters)", passwordField);
        form.addRow("Confirm password", confirmPasswordField);
        form.finish();

        formCard.setLayout(new BorderLayout(0, 14));
        formCard.add(Theme.heading("New account"), BorderLayout.NORTH);
        formCard.add(form, BorderLayout.CENTER);

        RoundedButton createButton = Theme.primaryButton("Create Account");
        createButton.addActionListener(e -> createAccount());
        RoundedButton clearButton = Theme.secondaryButton("Clear");
        clearButton.addActionListener(e -> clearForm());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(clearButton);
        actions.add(createButton);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.add(formCard, BorderLayout.CENTER);
        content.add(footer(status, actions), BorderLayout.SOUTH);
        body.add(content, BorderLayout.CENTER);

        roleBox.addActionListener(e -> updateRoleFields());
        idField.addActionListener(e -> createAccount());
        confirmPasswordField.addActionListener(e -> createAccount());
        updateRoleFields();
    }

    private void updateRoleFields() {
        Role role = (Role) roleBox.getSelectedItem();
        CardLayout layout = (CardLayout) detailFields.getLayout();
        layout.show(detailFields, role == Role.STUDENT ? "student" : "staff");
    }

    private void createAccount() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmation = new String(confirmPasswordField.getPassword());
        Role role = (Role) roleBox.getSelectedItem();

        if (Validator.isBlank(name) || Validator.isBlank(email) || Validator.isBlank(id)) {
            showMessage("Name, email, and account ID are required.", true);
            return;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showMessage("Enter a valid email address.", true);
            return;
        }
        if (role == Role.STUDENT && !Validator.isValidStudentId(id)) {
            showMessage("Student registration number must be 11 digits.", true);
            return;
        }
        if (role != Role.STUDENT && Validator.isBlank(designationField.getText())) {
            showMessage("Staff designation is required.", true);
            return;
        }
        if (password.length() < 8) {
            showMessage("Password must be at least 8 characters.", true);
            return;
        }
        if (!password.equals(confirmation)) {
            showMessage("Passwords do not match.", true);
            return;
        }

        User user;
        if (role == Role.STUDENT) {
            user = new Student(id, name, email, (String) programBox.getSelectedItem(), 0, 0, "NONE");
        } else {
            user = new Staff(id, name, email, role, designationField.getText().trim());
        }
        Result result = auth.createAccount(user, password);
        showMessage(result.getMessage(), !result.isOk());
        if (result.isOk()) {
            clearForm();
            showMessage(result.getMessage(), false);
        }
    }

    private void showMessage(String message, boolean error) {
        Theme.message(status, message, error);
    }

    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        idField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        designationField.setText("");
        status.setText(" ");
        nameField.requestFocusInWindow();
    }

    @Override
    public void onShow() {
        clearForm();
        roleBox.setSelectedItem(Role.STUDENT);
    }
}
