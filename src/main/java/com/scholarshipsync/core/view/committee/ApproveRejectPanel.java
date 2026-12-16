package com.scholarshipsync.core.view.committee;

import com.scholarshipsync.core.controller.CommitteeController;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
import com.scholarshipsync.common.util.Format;
import com.scholarshipsync.common.validation.common.Validator;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.RoundedButton;
import com.scholarshipsync.core.view.common.ScreenPanel;
import com.scholarshipsync.core.view.common.Screens;
import com.scholarshipsync.core.view.common.Theme;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

/**
 * Committee screen: "Approve / Reject Application" use case.
 * Left: shortlisted applications. Right: their details, a remarks box and
 * the Approve, Reject and Needs Interview buttons.
 * Approving also triggers the approval email through the Observer pattern.
 */
public class ApproveRejectPanel extends ScreenPanel {
    private final CommitteeController facade;

    private final DefaultTableModel model = Theme.model("Application", "Student", "Scholarship", "Status");
    private final JTable table = Theme.table(model);
    private final JLabel detailTitle = Theme.heading("Application Details");
    private final JTextArea detailText = Theme.infoText();
    private final JTextArea remarksArea = Theme.textArea();
    private final JLabel statusLabel = statusLabel();
    private final RoundedButton interviewButton = Theme.secondaryButton("Needs Interview");

    private final List<Application> shown = new ArrayList<>();

    public ApproveRejectPanel(Navigator nav, CommitteeController facade) {
        super(nav, "Approve / Reject Applications", "Make the final decision on shortlisted applications", true);
        this.facade = facade;

        Theme.widths(table, 100, 120, 170, 130);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(Theme.tableScroll(table), BorderLayout.CENTER);

        // ---- right card ----
        JPanel remarks = new JPanel(new BorderLayout(0, 6));
        remarks.setOpaque(false);
        remarks.add(Theme.label("Remarks (required when rejecting)"), BorderLayout.NORTH);
        remarks.add(Theme.areaScroll(remarksArea, 70), BorderLayout.CENTER);

        RoundedButton reject = Theme.secondaryButton("Reject");
        RoundedButton approve = Theme.primaryButton("Approve");
        interviewButton.setPreferredSize(new Dimension(150, 38));
        JPanel buttons = buttonRow(interviewButton, reject, approve);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(remarks, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel right = Theme.card();
        right.setLayout(new BorderLayout(0, 12));
        right.add(detailTitle, BorderLayout.NORTH);
        right.add(Theme.plainScroll(detailText), BorderLayout.CENTER);
        right.add(bottom, BorderLayout.SOUTH);

        body.add(twoColumns(left, right), BorderLayout.CENTER);
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        body.add(footer(statusLabel, spacer), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails(selectedApplication());
            }
        });
        approve.addActionListener(e -> approve());
        reject.addActionListener(e -> reject());
        interviewButton.addActionListener(e -> goToInterview());
    }

    @Override
    public void onShow() {
        load();
        remarksArea.setText("");
        Theme.message(statusLabel, " ", false);
    }

    private void load() {
        shown.clear();
        shown.addAll(facade.getApplications(ApplicationStatus.SHORTLISTED, ApplicationStatus.INTERVIEW));
        model.setRowCount(0);
        for (Application a : shown) {
            model.addRow(new Object[]{a.getId(), a.getStudentName(), a.getScholarshipTitle(), a.getStatus()});
        }
        if (shown.isEmpty()) {
            showDetails(null);
        } else {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private Application selectedApplication() {
        int row = table.getSelectedRow();
        return row >= 0 && row < shown.size() ? shown.get(row) : null;
    }

    private void showDetails(Application a) {
        interviewButton.setEnabled(a != null && a.getStatus() == ApplicationStatus.SHORTLISTED);
        if (a == null) {
            detailTitle.setText("Application Details");
            detailText.setText(shown.isEmpty() ? "There are no applications waiting for a decision."
                    : "Select an application to see its details.");
            return;
        }
        detailTitle.setText(a.getId() + "  -  " + a.getStudentName());
        StringBuilder sb = new StringBuilder();
        sb.append("Student\n");
        sb.append(a.getStudentName()).append("  (").append(a.getStudentId()).append(")\n");
        sb.append(a.getProgram()).append("\n");
        sb.append("CGPA: ").append(Format.cgpa(a.getCgpa()))
                .append("   Family income: ").append(Format.money(a.getFamilyIncome())).append("\n\n");
        sb.append("Scholarship\n").append(a.getScholarshipTitle()).append("\n\n");
        sb.append("Status: ").append(a.getStatus()).append("\n");
        sb.append("Documents: ").append(a.getVerificationStatus()).append("\n");
        if (!Validator.isBlank(a.getInterviewInfo())) {
            sb.append("Interview: ").append(a.getInterviewInfo()).append("\n");
        }
        if (facade.hasApprovedScholarship(a.getStudentId())) {
            sb.append("\nNote: this student already has an approved scholarship.");
        }
        detailText.setText(sb.toString());
        detailText.setCaretPosition(0);
    }

    private void approve() {
        Application a = selectedApplication();
        if (a == null) {
            Theme.message(statusLabel, "Select an application first.", true);
            return;
        }
        if (!confirm("Approve " + a.getId() + " for " + a.getStudentName() + "?")) {
            return;
        }
        Result result = facade.approve(a.getId(), remarksArea.getText().trim());
        if (result.isOk()) {
            info(result.getMessage());
            onShow();
        } else {
            warn(result.getMessage());
            Theme.message(statusLabel, "Approval refused.", true);
        }
    }

    private void reject() {
        Application a = selectedApplication();
        if (a == null) {
            Theme.message(statusLabel, "Select an application first.", true);
            return;
        }
        if (Validator.isBlank(remarksArea.getText())) {
            Theme.message(statusLabel, "Please write the reason for rejection in the remarks box.", true);
            return;
        }
        if (!confirm("Reject " + a.getId() + " for " + a.getStudentName() + "?")) {
            return;
        }
        Result result = facade.reject(a.getId(), remarksArea.getText().trim());
        if (result.isOk()) {
            info(result.getMessage());
            onShow();
        } else {
            warn(result.getMessage());
        }
    }

    private void goToInterview() {
        Application a = selectedApplication();
        if (a == null) {
            Theme.message(statusLabel, "Select an application first.", true);
            return;
        }
        facade.setPreselectedApplication(a.getId());
        nav.show(Screens.INTERVIEW);
    }
}
