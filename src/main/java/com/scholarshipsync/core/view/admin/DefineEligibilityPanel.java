package com.scholarshipsync.core.view.admin;

import com.scholarshipsync.core.controller.ScholarshipController;
import com.scholarshipsync.core.model.constants.Programs;
import com.scholarshipsync.core.model.domain.EligibilityCriteria;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.common.util.Format;
import com.scholarshipsync.common.validation.common.Validator;
import com.scholarshipsync.core.view.common.FormPanel;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.RoundedButton;
import com.scholarshipsync.core.view.common.ScreenPanel;
import com.scholarshipsync.core.view.common.Theme;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin screen: "Define Eligibility Criteria" use case.
 * Left: choose a scholarship and see its current criteria.
 * Right: enter the new criteria, then confirm or cancel.
 */
public class DefineEligibilityPanel extends ScreenPanel {
    private final ScholarshipController facade;

    private final JComboBox<String> scholarshipBox = Theme.comboBox(new String[0]);
    private final JTextArea currentText = Theme.infoText();

    private final JComboBox<String> programBox = Theme.comboBox(Programs.ALL);
    private final JTextField cgpaField = Theme.textField();
    private final JTextField incomeField = Theme.textField();
    private final List<JCheckBox> documentBoxes = new ArrayList<JCheckBox>();
    private final JLabel statusLabel = statusLabel();

    private List<Scholarship> options = new ArrayList<Scholarship>();

    public DefineEligibilityPanel(Navigator nav, ScholarshipController facade) {
        super(nav, "Define Eligibility Criteria", "Set the rules students must meet to qualify", true);
        this.facade = facade;

        // ---- left card: choose scholarship ----
        JPanel leftContent = new JPanel(new BorderLayout(0, 14));
        leftContent.setOpaque(false);
        JPanel chooser = new JPanel(new BorderLayout(0, 6));
        chooser.setOpaque(false);
        chooser.add(Theme.label("Scholarship"), BorderLayout.NORTH);
        chooser.add(scholarshipBox, BorderLayout.CENTER);
        leftContent.add(chooser, BorderLayout.NORTH);

        JPanel current = new JPanel(new BorderLayout(0, 6));
        current.setOpaque(false);
        current.add(Theme.label("Current details"), BorderLayout.NORTH);
        current.add(Theme.plainScroll(currentText), BorderLayout.CENTER);
        leftContent.add(current, BorderLayout.CENTER);
        JPanel left = titledCard("Select Scholarship", leftContent);

        // ---- right card: criteria form ----
        JPanel documents = new JPanel(new GridLayout(0, 1, 0, 2));
        documents.setOpaque(false);
        for (String type : EligibilityCriteria.ALL_DOCUMENTS) {
            JCheckBox box = new JCheckBox(type);
            box.setOpaque(false);
            box.setFont(Theme.BODY_FONT);
            box.setForeground(Theme.BROWN);
            box.setFocusPainted(false);
            documentBoxes.add(box);
            documents.add(box);
        }
        documents.setPreferredSize(new Dimension(220, 84));

        FormPanel form = new FormPanel(150);
        form.addRow("Academic Program", programBox);
        form.addRow("Minimum CGPA", cgpaField);
        form.addRow("Max Family Income", incomeField);
        form.addRow("Required Documents", documents);
        form.finish();

        RoundedButton cancel = Theme.secondaryButton("Cancel");
        RoundedButton save = Theme.primaryButton("Save Criteria");
        save.setPreferredSize(new Dimension(160, 38));

        JPanel right = titledCard("Eligibility Criteria", form);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(buttonRow(cancel, save), BorderLayout.EAST);
        right.add(bottom, BorderLayout.SOUTH);

        body.add(twoColumns(left, right), BorderLayout.CENTER);

        scholarshipBox.addActionListener(e -> loadSelected());
        cancel.addActionListener(e -> {
            loadSelected();
            Theme.message(statusLabel, "Cancelled. No changes were saved.", false);
        });
        save.addActionListener(e -> save());
    }

    @Override
    public void onShow() {
        String keep = selectedId();
        options = facade.getScholarships();
        scholarshipBox.removeAllItems();
        int index = 0;
        for (int i = 0; i < options.size(); i++) {
            scholarshipBox.addItem(options.get(i).getLabel());
            if (options.get(i).getId().equals(keep)) {
                index = i;
            }
        }
        if (!options.isEmpty()) {
            scholarshipBox.setSelectedIndex(index);
        }
        loadSelected();
    }

    private String selectedId() {
        Scholarship s = selectedScholarship();
        return s == null ? null : s.getId();
    }

    private Scholarship selectedScholarship() {
        int i = scholarshipBox.getSelectedIndex();
        return i >= 0 && i < options.size() ? options.get(i) : null;
    }

    /** Shows the stored criteria of the chosen scholarship, and fills the form with them. */
    private void loadSelected() {
        Scholarship s = selectedScholarship();
        Theme.message(statusLabel, " ", false);
        if (s == null) {
            currentText.setText("No scholarships found. Add one in Manage Scholarships first.");
            return;
        }
        EligibilityCriteria c = s.getCriteria();
        currentText.setText("Category: " + s.getCategory() + "\nProgram: " + s.getProgram() + "\n\n"
                + c.describe());
        currentText.setCaretPosition(0);

        programBox.setSelectedItem(s.getProgram());
        cgpaField.setText(c.isDefined() && c.getMinCgpa() > 0 ? Format.cgpa(c.getMinCgpa()) : "");
        incomeField.setText(c.isDefined() && c.getMaxIncome() > 0 ? String.valueOf((long) c.getMaxIncome()) : "");
        for (JCheckBox box : documentBoxes) {
            box.setSelected(c.getDocuments().contains(box.getText()));
        }
    }

    private void save() {
        Scholarship s = selectedScholarship();
        if (s == null) {
            error("Please select a scholarship.");
            return;
        }

        double minCgpa = 0;
        double maxIncome = 0;
        if (!Validator.isBlank(cgpaField.getText())) {
            Double value = Validator.parseNumber(cgpaField.getText());
            if (value == null || value > 4.0) {
                error("Minimum CGPA must be a number between 0.00 and 4.00.");
                return;
            }
            minCgpa = value;
        }
        if (!Validator.isBlank(incomeField.getText())) {
            Double value = Validator.parseNumber(incomeField.getText());
            if (value == null) {
                error("Maximum family income must be a valid amount, e.g. 50000.");
                return;
            }
            maxIncome = value;
        }
        if (Scholarship.MERIT_BASED.equals(s.getCategory()) && minCgpa <= 0) {
            error("A Merit-Based scholarship needs a minimum CGPA.");
            return;
        }
        if (Scholarship.NEED_BASED.equals(s.getCategory()) && maxIncome <= 0) {
            error("A Need-Based scholarship needs a maximum family income.");
            return;
        }

        List<String> documents = new ArrayList<String>();
        for (JCheckBox box : documentBoxes) {
            if (box.isSelected()) {
                documents.add(box.getText());
            }
        }
        if (documents.isEmpty()) {
            error("Select at least one required document.");
            return;
        }

        if (!confirm("Save these eligibility criteria for \"" + s.getTitle() + "\"?")) {
            Theme.message(statusLabel, "Cancelled. No changes were saved.", false);
            return;
        }
        Result result = facade.saveCriteria(s.getId(), (String) programBox.getSelectedItem(),
                minCgpa, maxIncome, documents);
        if (result.isOk()) {
            info(result.getMessage());
            onShow();
        } else {
            error(result.getMessage());
        }
    }

    private void error(String text) {
        Theme.message(statusLabel, text, true);
    }
}
