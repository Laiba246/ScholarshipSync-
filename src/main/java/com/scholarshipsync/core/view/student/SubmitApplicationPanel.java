
package com.scholarshipsync.core.view.student;

import com.scholarshipsync.core.controller.StudentController;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.domain.EligibilityCriteria;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.domain.SubmittedDocument;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.common.util.Format;
import com.scholarshipsync.common.validation.common.Validator;
import com.scholarshipsync.core.view.common.FormPanel;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.RoundedButton;
import com.scholarshipsync.core.view.common.ScreenPanel;
import com.scholarshipsync.core.view.common.Screens;
import com.scholarshipsync.core.view.common.Theme;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SubmitApplicationPanel extends ScreenPanel {

    private final StudentController facade;

    private static final long MAX_FILE_SIZE = 2L * 1024 * 1024;

    private final JTextField regField = Theme.textField();
    private final JTextField nameField = Theme.textField();
    private final JTextField programField = Theme.textField();
    private final JComboBox<String> scholarshipBox = Theme.comboBox(new String[0]);
    private final JTextField cgpaField = Theme.textField();
    private final JTextField incomeField = Theme.textField();
    private final JTextField contactField = Theme.textField();
    private final JTextArea statementArea = Theme.textArea();

    private final JTextArea criteriaText = Theme.infoText();
    private final List<DocumentRow> documentRows = new ArrayList<>();

    private final JLabel statusLabel = statusLabel();
    private final JLabel autoSaveLabel = Theme.muted(" ");

    private List<Scholarship> options = new ArrayList<>();
    private String lastUserId = "";

    public SubmitApplicationPanel(Navigator nav, StudentController facade) {

        super(nav, "Submit Application",
                "Fill in the form and attach your documents", true);

        this.facade = facade;

        Theme.lock(regField);
        Theme.lock(nameField);
        Theme.lock(programField);

        FormPanel form = new FormPanel(130);

        form.addRow("Registration No.", regField);
        form.addRow("Full Name", nameField);
        form.addRow("Program", programField);
        form.addRow("Scholarship", scholarshipBox);
        form.addRow("CGPA (0 - 4)", cgpaField);
        form.addRow("Family Income", incomeField);
        form.addRow("Contact Number", contactField);
        form.addRow("Statement", Theme.areaScroll(statementArea, 70), true);

        JPanel left = titledCard("Application Form", form);

        JPanel rightContent = new JPanel(new BorderLayout(0, 14));
        rightContent.setOpaque(false);

        JPanel criteriaBox = new JPanel(new BorderLayout(0, 6));
        criteriaBox.setOpaque(false);

        criteriaBox.add(Theme.label("Eligibility criteria"), BorderLayout.NORTH);

        criteriaText.setFont(Theme.SMALL_FONT);
        criteriaBox.add(criteriaText, BorderLayout.CENTER);
        criteriaBox.setPreferredSize(new Dimension(100, 110));

        rightContent.add(criteriaBox, BorderLayout.NORTH);

        JPanel documents = new JPanel(new java.awt.GridLayout(0, 1, 0, 10));
        documents.setOpaque(false);

        for (String type : EligibilityCriteria.ALL_DOCUMENTS) {

            DocumentRow row = new DocumentRow(type);

            documentRows.add(row);
            documents.add(row.panel);
        }

        JPanel docWrap = new JPanel(new BorderLayout(0, 6));
        docWrap.setOpaque(false);

        docWrap.add(Theme.label(
                "Documents (PDF, JPG or PNG, max 2 MB each)"),
                BorderLayout.NORTH);

        JPanel docTop = new JPanel(new BorderLayout());
        docTop.setOpaque(false);
        docTop.add(documents, BorderLayout.NORTH);

        docWrap.add(docTop, BorderLayout.CENTER);

        rightContent.add(docWrap, BorderLayout.CENTER);
        rightContent.add(autoSaveLabel, BorderLayout.SOUTH);

        JPanel right = titledCard("Requirements & Documents", rightContent);

        body.add(twoColumns(left, right), BorderLayout.CENTER);

        RoundedButton clear = Theme.secondaryButton("Clear Form");
        RoundedButton submit = Theme.primaryButton("Submit Application");

        submit.setPreferredSize(new Dimension(180, 38));

        body.add(footer(statusLabel, buttonRow(clear, submit)),
                BorderLayout.SOUTH);

        clear.addActionListener(e -> clearForm());
        submit.addActionListener(e -> submit());

        scholarshipBox.addActionListener(e -> updateRequirements());

        new Timer(10000, e -> {
            if (isShowing()) {
                saveDraft();
            }
        }).start();
    }

    @Override
    public void onShow() {

        User me = facade.getCurrentUser();

        if (me == null) {
            return;
        }

        if (!me.getId().equals(lastUserId)) {
            clearForm();
            lastUserId = me.getId();
        }

        regField.setText(me.getId());
        nameField.setText(me.getName());
        programField.setText(me.getProgram());

        Theme.message(statusLabel, " ", false);

        loadScholarships();
        restoreDraftIfFormIsEmpty(me.getId());
    }

    private void loadScholarships() {

        String keep = selectedId();
        String wanted = facade.takePreselectedScholarship();

        if (wanted == null) {
            wanted = keep;
        }

        options = facade.getApplicableScholarships();

        scholarshipBox.removeAllItems();

        int index = -1;

        for (int i = 0; i < options.size(); i++) {

            scholarshipBox.addItem(options.get(i).getLabel());

            if (options.get(i).getId().equals(wanted)) {
                index = i;
            }
        }

        if (!options.isEmpty()) {
            scholarshipBox.setSelectedIndex(Math.max(index, 0));
        }

        updateRequirements();
    }

    private String selectedId() {

        int i = scholarshipBox.getSelectedIndex();

        return i >= 0 && i < options.size()
                ? options.get(i).getId()
                : null;
    }

    private Scholarship selectedScholarship() {

        int i = scholarshipBox.getSelectedIndex();

        return i >= 0 && i < options.size()
                ? options.get(i)
                : null;
    }

    private void updateRequirements() {

        Scholarship s = selectedScholarship();

        if (s == null) {

            criteriaText.setText(
                    "No open scholarships are available for your program right now.");

            for (DocumentRow row : documentRows) {
                row.setRequired(false);
            }

            return;
        }

        criteriaText.setText(
                s.getCategory() + "  |  Deadline: "
                + Format.date(s.getDeadline()) + "\n"
                + s.getCriteria().describe());

        for (DocumentRow row : documentRows) {

            row.setRequired(
                    s.getCriteria().getDocuments().contains(row.type));
        }
    }

    private void saveDraft() {

        User me = facade.getCurrentUser();

        if (me == null) {
            return;
        }

        Map<String, String> values = new HashMap<>();

        String id = selectedId();

        values.put("scholarship", id == null ? "" : id);
        values.put("cgpa", cgpaField.getText());
        values.put("income", incomeField.getText());
        values.put("contact", contactField.getText());
        values.put("statement", statementArea.getText());

        boolean anything =
                !Validator.isBlank(cgpaField.getText())
                || !Validator.isBlank(incomeField.getText())
                || !Validator.isBlank(contactField.getText())
                || !Validator.isBlank(statementArea.getText());

        if (anything) {

            facade.saveDraft(me.getId(), values);

            autoSaveLabel.setText(
                    "Progress auto-saved at "
                    + LocalTime.now().format(
                            DateTimeFormatter.ofPattern("HH:mm:ss")));
        }
    }

    private void restoreDraftIfFormIsEmpty(String studentId) {

        boolean empty =
                Validator.isBlank(cgpaField.getText())
                && Validator.isBlank(incomeField.getText())
                && Validator.isBlank(contactField.getText())
                && Validator.isBlank(statementArea.getText());

        Map<String, String> draft = facade.getDraft(studentId);

        if (!empty || draft == null) {
            return;
        }

        cgpaField.setText(draft.get("cgpa"));
        incomeField.setText(draft.get("income"));
        contactField.setText(draft.get("contact"));
        statementArea.setText(draft.get("statement"));

        autoSaveLabel.setText("Your saved progress was restored.");
    }

    // Checks whether two document fields contain the same selected file.
    private boolean hasDuplicateDocuments() {

        Set<String> selectedFiles = new HashSet<>();

        for (DocumentRow row : documentRows) {

            if (row.file == null) {
                continue;
            }

            try {

                String filePath = row.file.getCanonicalPath();

                if (!selectedFiles.add(filePath)) {

                    error("The same file cannot be uploaded for multiple documents. "
                            + "Please select a different file for each document.");

                    return true;
                }

            } catch (IOException ex) {

                error("Unable to verify the selected document. Please select it again.");

                return true;
            }
        }

        return false;
    }

    private void submit() {

        User me = facade.getCurrentUser();
        Scholarship s = selectedScholarship();

        if (me == null) {
            return;
        }

        if (s == null) {
            error("Please select a scholarship to apply for.");
            return;
        }

        if (Validator.isBlank(cgpaField.getText())
                || Validator.isBlank(incomeField.getText())
                || Validator.isBlank(contactField.getText())
                || Validator.isBlank(statementArea.getText())) {

            error("Please complete all required fields.");
            return;
        }

        Double cgpa = Validator.parseNumber(cgpaField.getText());

        if (cgpa == null || cgpa > 4.0 || cgpa < 0.0) {
            error("CGPA must be a number between 0.00 and 4.00.");
            return;
        }

        Double income = Validator.parseNumber(incomeField.getText());

        if (income == null || income < 0.0) {
            error("Family income must be a valid non-negative amount, e.g. 45000.");
            return;
        }

        if (!Validator.isValidPhone(contactField.getText())) {
            error("Enter a valid mobile number, e.g. 03001234567.");
            return;
        }

        // Check that every required document has been attached.
        for (DocumentRow row : documentRows) {

            if (s.getCriteria().getDocuments().contains(row.type)
                    && row.file == null) {

                error("Please attach the required document: "
                        + row.type + ".");
                return;
            }
        }

        // Prevent the same file from being submitted more than once.
        if (hasDuplicateDocuments()) {
            return;
        }

        Application app = new Application();

        app.setStudentId(me.getId());
        app.setStudentName(me.getName());
        app.setStudentEmail(me.getEmail());
        app.setProgram(me.getProgram());
        app.setScholarshipId(s.getId());
        app.setScholarshipTitle(s.getTitle());
        app.setCgpa(cgpa);
        app.setFamilyIncome(income);
        app.setContact(contactField.getText().trim());
        app.setStatement(statementArea.getText().trim());

        // Add selected documents to the application.
        for (DocumentRow row : documentRows) {

            if (row.file != null) {

                app.getDocuments().add(new SubmittedDocument(
                        row.type,
                        row.file.getName(),
                        row.file.getAbsolutePath(),
                        SubmittedDocument.PENDING
                ));
            }
        }

        Result result = facade.submitApplication(app);

        if (result.isOk()) {

            info(result.getMessage());
            clearForm();
            nav.show(Screens.APPLICATION_STATUS);

        } else {

            error(result.getMessage());
        }
    }

    private void error(String text) {
        Theme.message(statusLabel, text, true);
    }

    private void clearForm() {

        cgpaField.setText("");
        incomeField.setText("");
        contactField.setText("");
        statementArea.setText("");

        autoSaveLabel.setText(" ");

        Theme.message(statusLabel, " ", false);

        for (DocumentRow row : documentRows) {
            row.clear();
        }
    }

    private class DocumentRow {

        final String type;

        final JPanel panel =
                new JPanel(new BorderLayout(10, 0));

        final JLabel label = Theme.label("");
        final JTextField fileField = Theme.textField();

        File file;

        DocumentRow(String type) {

            this.type = type;

            panel.setOpaque(false);

            label.setPreferredSize(
                    new Dimension(150, Theme.FIELD_HEIGHT));

            panel.setPreferredSize(
                    new Dimension(100, Theme.FIELD_HEIGHT));

            Theme.lock(fileField);

            RoundedButton browse =
                    Theme.secondaryButton("Browse");

            browse.setPreferredSize(
                    new Dimension(90, Theme.FIELD_HEIGHT));

            browse.addActionListener(e -> choose());

            setRequired(false);

            JPanel fileSide =
                    new JPanel(new BorderLayout(8, 0));

            fileSide.setOpaque(false);

            fileSide.add(fileField, BorderLayout.CENTER);
            fileSide.add(browse, BorderLayout.EAST);

            panel.add(label, BorderLayout.WEST);
            panel.add(fileSide, BorderLayout.CENTER);
        }

        private void setRequired(boolean required) {

            label.setText(required ? type + " *" : type);
        }

        void clear() {

            file = null;
            fileField.setText("");
        }

        private void choose() {

            JFileChooser chooser = new JFileChooser();

            chooser.setFileFilter(
                    new FileNameExtensionFilter(
                            "PDF or image files",
                            "pdf", "jpg", "jpeg", "png"));

            if (chooser.showOpenDialog(
                    SubmitApplicationPanel.this)
                    != JFileChooser.APPROVE_OPTION) {

                return;
            }

            File chosen = chooser.getSelectedFile();

            if (chosen.length() > MAX_FILE_SIZE) {

                error("This file is larger than 2 MB. Please choose a smaller file.");
                return;
            }

            // Check against files already selected in other document fields.
            try {

                String chosenPath = chosen.getCanonicalPath();

                for (DocumentRow row : documentRows) {

                    if (row != this && row.file != null
                            && row.file.getCanonicalPath().equals(chosenPath)) {

                        error("You have already selected this file for "
                                + row.type + ". Please choose a different file.");

                        return;
                    }
                }

            } catch (IOException ex) {

                error("Unable to verify this file. Please select it again.");
                return;
            }

            file = chosen;
            fileField.setText(chosen.getName());

            Theme.message(statusLabel, " ", false);
        }
    }
}
