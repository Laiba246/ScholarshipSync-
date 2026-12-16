package com.scholarshipsync.core.view.committee;

import com.scholarshipsync.core.controller.CommitteeController;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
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
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Committee screen: "Schedule Interviews" use case.
 * Shortlisted applicants are listed on the left; the date, time and venue
 * of the interview are entered on the right.
 */
public class ScheduleInterviewPanel extends ScreenPanel {
    private final CommitteeController facade;

    private final DefaultTableModel model = Theme.model("Application", "Student", "Scholarship");
    private final JTable table = Theme.table(model);

    private final JTextField applicantField = Theme.textField();
    private final JTextField dateField = Theme.textField();
    private final JComboBox<String> timeBox = Theme.comboBox(buildTimes());
    private final JComboBox<String> modeBox = Theme.comboBox(new String[]{"On Campus", "Online"});
    private final JTextField venueField = Theme.textField();
    private final JLabel statusLabel = statusLabel();

    private final List<Application> shown = new ArrayList<>();

    public ScheduleInterviewPanel(Navigator nav, CommitteeController facade) {
        super(nav, "Schedule Interviews", "Arrange interviews for shortlisted applicants", true);
        this.facade = facade;
        Theme.lock(applicantField);
        dateField.setToolTipText("Format: dd-MM-yyyy");

        Theme.widths(table, 100, 150, 250);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(Theme.tableScroll(table), BorderLayout.CENTER);

        FormPanel form = new FormPanel(120);
        form.addRow("Applicant", applicantField);
        form.addRow("Date", dateField);
        form.addRow("Time", timeBox);
        form.addRow("Mode", modeBox);
        form.addRow("Venue / Link", venueField);
        form.finish();

        RoundedButton clear = Theme.secondaryButton("Clear");
        RoundedButton schedule = Theme.primaryButton("Schedule Interview");
        schedule.setPreferredSize(new Dimension(180, 38));

        JPanel right = titledCard("Interview Details", form);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(buttonRow(clear, schedule), BorderLayout.EAST);
        right.add(bottom, BorderLayout.SOUTH);

        body.add(twoColumns(left, right), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Application a = selectedApplication();
                applicantField.setText(a == null ? "" : a.getLabel());
            }
        });
        clear.addActionListener(e -> clearForm());
        schedule.addActionListener(e -> schedule());
    }

    /** Interview slots from 09:00 to 16:30, every 30 minutes. */
    private static String[] buildTimes() {
        List<String> times = new ArrayList<>();
        for (int hour = 9; hour <= 16; hour++) {
            times.add(String.format("%02d:00", hour));
            times.add(String.format("%02d:30", hour));
        }
        return times.toArray(String[]::new);
    }

    @Override
    public void onShow() {
        String wanted = facade.takePreselectedApplication();
        load(wanted);
        clearFormFields();
        Theme.message(statusLabel, " ", false);
    }

    private void load(String selectId) {
        shown.clear();
        shown.addAll(facade.getApplications(ApplicationStatus.SHORTLISTED));
        model.setRowCount(0);
        int select = 0;
        for (int i = 0; i < shown.size(); i++) {
            Application a = shown.get(i);
            model.addRow(new Object[]{a.getId(), a.getStudentName(), a.getScholarshipTitle()});
            if (a.getId().equals(selectId)) {
                select = i;
            }
        }
        if (shown.isEmpty()) {
            applicantField.setText("");
            Theme.message(statusLabel, "There are no shortlisted applications waiting for an interview.", false);
        } else {
            table.setRowSelectionInterval(select, select);
        }
    }

    private Application selectedApplication() {
        int row = table.getSelectedRow();
        return row >= 0 && row < shown.size() ? shown.get(row) : null;
    }

    private void clearFormFields() {
        dateField.setText("");
        timeBox.setSelectedIndex(0);
        modeBox.setSelectedIndex(0);
        venueField.setText("");
    }

    private void clearForm() {
        clearFormFields();
        Theme.message(statusLabel, " ", false);
    }

    private void schedule() {
        Application a = selectedApplication();
        if (a == null) {
            error("Select a shortlisted application first.");
            return;
        }
        if (Validator.isBlank(dateField.getText()) || Validator.isBlank(venueField.getText())) {
            error("Please enter the interview date and the venue or link.");
            return;
        }
        LocalDate date = Validator.parseDate(dateField.getText());
        if (date == null) {
            error("Date must be valid and written as dd-MM-yyyy.");
            return;
        }
        if (date.isBefore(LocalDate.now())) {
            error("The interview date cannot be in the past.");
            return;
        }

        Result result = facade.scheduleInterview(a.getId(), date, (String) timeBox.getSelectedItem(),
                (String) modeBox.getSelectedItem(), venueField.getText().trim());
        if (result.isOk()) {
            info(result.getMessage());
            load(null);
            clearFormFields();
            Theme.message(statusLabel, "Interview scheduled.", false);
        } else {
            error(result.getMessage());
        }
    }

    private void error(String text) {
        Theme.message(statusLabel, text, true);
    }
}
