package com.scholarshipsync.core.view.admin;

import com.scholarshipsync.core.controller.ScholarshipController;
import com.scholarshipsync.core.model.constants.Programs;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.common.util.Format;
import com.scholarshipsync.common.validation.common.Validator;
import com.scholarshipsync.core.view.common.FormPanel;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.RoundedButton;
import com.scholarshipsync.core.view.common.ScreenPanel;
import com.scholarshipsync.core.view.common.Theme;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin screen: "Manage Scholarships" use case.
 * It includes "Set Scholarship Program" and "Set Scholarship Category":
 * the Program and Category drop-downs below.
 * Select a row to update it, or press New to add another scholarship.
 */
public class ManageScholarshipsPanel extends ScreenPanel {
    private final ScholarshipController facade;

    private final DefaultTableModel model = Theme.model("ID", "Title", "Category", "Deadline");
    private final JTable table = Theme.table(model);

    private final JLabel modeLabel = Theme.muted("Adding a new scholarship");
    private final JTextField titleField = Theme.textField();
    private final JComboBox<String> categoryBox = Theme.comboBox(Scholarship.CATEGORIES);
    private final JComboBox<String> programBox = Theme.comboBox(Programs.ALL);
    private final JTextField amountField = Theme.textField();
    private final JTextField seatsField = Theme.textField();
    private final JTextField deadlineField = Theme.textField();
    private final JTextArea descriptionArea = Theme.textArea();
    private final JLabel statusLabel = statusLabel();

    private final List<Scholarship> shown = new ArrayList<Scholarship>();
    private Scholarship editing = null;

    public ManageScholarshipsPanel(Navigator nav, ScholarshipController facade) {
        super(nav, "Manage Scholarships", "Add, update or delete scholarships", true);
        this.facade = facade;

        Theme.widths(table, 80, 230, 100, 100);

        // ---- left: list ----
        RoundedButton newButton = Theme.secondaryButton("New Scholarship");
        RoundedButton deleteButton = Theme.secondaryButton("Delete");
        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(Theme.tableScroll(table), BorderLayout.CENTER);
        left.add(buttonRow(deleteButton, newButton), BorderLayout.SOUTH);

        // ---- right: form ----
        deadlineField.setToolTipText("Format: dd-MM-yyyy");
        FormPanel form = new FormPanel(120);
        form.addRow("Title", titleField);
        form.addRow("Category", categoryBox);
        form.addRow("Program", programBox);
        form.addRow("Amount (PKR)", amountField);
        form.addRow("Seats", seatsField);
        form.addRow("Deadline", deadlineField);
        form.addRow("Description", Theme.areaScroll(descriptionArea, 70), true);

        RoundedButton clear = Theme.secondaryButton("Clear");
        RoundedButton save = Theme.primaryButton("Save Scholarship");
        save.setPreferredSize(new Dimension(170, 38));

        JPanel right = Theme.card();
        right.setLayout(new BorderLayout(0, 8));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.heading("Scholarship Details"), BorderLayout.NORTH);
        head.add(modeLabel, BorderLayout.CENTER);
        right.add(head, BorderLayout.NORTH);
        right.add(form, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(buttonRow(clear, save), BorderLayout.EAST);
        right.add(bottom, BorderLayout.SOUTH);

        body.add(twoColumns(left, right), BorderLayout.CENTER);

        // ---- behaviour ----
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < shown.size()) {
                    loadIntoForm(shown.get(row));
                }
            }
        });
        newButton.addActionListener(e -> startNew());
        clear.addActionListener(e -> startNew());
        save.addActionListener(e -> save());
        deleteButton.addActionListener(e -> delete());
    }

    @Override
    public void onShow() {
        loadTable();
        startNew();
    }

    private void loadTable() {
        shown.clear();
        shown.addAll(facade.getScholarships());
        model.setRowCount(0);
        for (Scholarship s : shown) {
            model.addRow(new Object[]{s.getId(), s.getTitle(), s.getCategory(), Format.date(s.getDeadline())});
        }
    }

    private void startNew() {
        editing = null;
        table.clearSelection();
        titleField.setText("");
        categoryBox.setSelectedIndex(0);
        programBox.setSelectedIndex(0);
        amountField.setText("");
        seatsField.setText("");
        deadlineField.setText("");
        descriptionArea.setText("");
        modeLabel.setText("Adding a new scholarship");
        Theme.message(statusLabel, " ", false);
    }

    private void loadIntoForm(Scholarship s) {
        editing = s;
        titleField.setText(s.getTitle());
        categoryBox.setSelectedItem(s.getCategory());
        programBox.setSelectedItem(s.getProgram());
        amountField.setText(s.getAmount() > 0 ? String.valueOf((long) s.getAmount()) : "");
        seatsField.setText(s.getSeats() > 0 ? String.valueOf(s.getSeats()) : "");
        deadlineField.setText(s.getDeadline() == null ? "" : Format.date(s.getDeadline()));
        descriptionArea.setText(s.getDescription());
        descriptionArea.setCaretPosition(0);
        modeLabel.setText("Editing " + s.getId());
        Theme.message(statusLabel, " ", false);
    }

    private void save() {
        if (Validator.isBlank(titleField.getText()) || Validator.isBlank(descriptionArea.getText())
                || Validator.isBlank(amountField.getText()) || Validator.isBlank(seatsField.getText())
                || Validator.isBlank(deadlineField.getText())) {
            error("Please fill in all fields.");
            return;
        }
        Double amount = Validator.parseNumber(amountField.getText());
        if (amount == null || amount <= 0) {
            error("Amount must be a positive number.");
            return;
        }
        Integer seats = Validator.parseWholeNumber(seatsField.getText());
        if (seats == null || seats < 1) {
            error("Seats must be a whole number of 1 or more.");
            return;
        }
        LocalDate deadline = Validator.parseDate(deadlineField.getText());
        if (deadline == null) {
            error("Deadline must be a valid date in dd-MM-yyyy format.");
            return;
        }
        if (deadline.isBefore(LocalDate.now())) {
            error("Deadline cannot be in the past.");
            return;
        }

        Scholarship s = editing != null ? editing : new Scholarship();
        s.setTitle(titleField.getText().trim());
        s.setCategory((String) categoryBox.getSelectedItem());
        s.setProgram((String) programBox.getSelectedItem());
        s.setAmount(amount);
        s.setSeats(seats);
        s.setDeadline(deadline);
        s.setDescription(descriptionArea.getText().trim());

        Result result = facade.saveScholarship(s);
        if (result.isOk()) {
            info(result.getMessage());
            loadTable();
            startNew();
        } else {
            error(result.getMessage());
        }
    }

    private void delete() {
        if (editing == null) {
            error("Select a scholarship from the list first.");
            return;
        }
        if (!confirm("Delete \"" + editing.getTitle() + "\"?")) {
            return;
        }
        Result result = facade.deleteScholarship(editing.getId());
        if (result.isOk()) {
            loadTable();
            startNew();
            Theme.message(statusLabel, result.getMessage(), false);
        } else {
            error(result.getMessage());
        }
    }

    private void error(String text) {
        Theme.message(statusLabel, text, true);
    }
}
