package com.scholarshipsync.core.view.committee;

import com.scholarshipsync.core.controller.CommitteeController;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.domain.SubmittedDocument;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
import com.scholarshipsync.common.util.Format;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.RoundedButton;
import com.scholarshipsync.core.view.common.ScreenPanel;
import com.scholarshipsync.core.view.common.Theme;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

/**
 * Committee screen: "Shortlist Applications" use case.
 * Pending applications are listed on the left. The committee can select one
 * or more and shortlist them; applications that do not meet the requirements
 * are not shortlisted and the reason is shown.
 */
public class ShortlistApplicationsPanel extends ScreenPanel {
    private final CommitteeController facade;

    private final DefaultTableModel model = Theme.model("Application", "Student", "CGPA", "Documents");
    private final JTable table = Theme.table(model);
    private final JLabel detailTitle = Theme.heading("Application Details");
    private final JTextArea detailText = Theme.infoText();
    private final JLabel statusLabel = statusLabel();

    private final List<Application> shown = new ArrayList<Application>();

    public ShortlistApplicationsPanel(Navigator nav, CommitteeController facade) {
        super(nav, "Shortlist Applications", "Select the applications that meet all requirements", true);
        this.facade = facade;
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        Theme.widths(table, 100, 170, 70, 100);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(Theme.tableScroll(table), BorderLayout.CENTER);

        JPanel right = Theme.card();
        right.setLayout(new BorderLayout(0, 12));
        right.add(detailTitle, BorderLayout.NORTH);
        right.add(Theme.plainScroll(detailText), BorderLayout.CENTER);

        body.add(twoColumns(left, right), BorderLayout.CENTER);

        RoundedButton shortlist = Theme.primaryButton("Shortlist Selected");
        shortlist.setPreferredSize(new Dimension(190, 38));
        body.add(footer(statusLabel, buttonRow(shortlist)), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails(firstSelected());
            }
        });
        shortlist.addActionListener(e -> shortlistSelected());
    }

    @Override
    public void onShow() {
        load();
        Theme.message(statusLabel, " ", false);
    }

    private void load() {
        shown.clear();
        shown.addAll(facade.getApplications(ApplicationStatus.PENDING));
        model.setRowCount(0);
        for (Application a : shown) {
            model.addRow(new Object[]{a.getId(), a.getStudentName(), Format.cgpa(a.getCgpa()), a.getVerificationStatus()});
        }
        if (shown.isEmpty()) {
            showDetails(null);
        } else {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private Application firstSelected() {
        int row = table.getSelectedRow();
        return row >= 0 && row < shown.size() ? shown.get(row) : null;
    }

    private void showDetails(Application a) {
        if (a == null) {
            detailTitle.setText("Application Details");
            detailText.setText(shown.isEmpty() ? "There are no pending applications."
                    : "Select an application to see its details.");
            return;
        }
        Scholarship s = facade.getScholarship(a.getScholarshipId());
        detailTitle.setText(a.getId() + "  -  " + a.getStudentName());

        String problem = facade.getEligibilityProblem(a);
        String docs = a.getVerificationStatus();
        String verdict;
        if (!SubmittedDocument.VERIFIED.equals(docs)) {
            verdict = "Cannot be shortlisted yet: documents are " + docs.toLowerCase() + ".";
        } else if (problem != null) {
            verdict = "Cannot be shortlisted. " + problem;
        } else {
            verdict = "Meets all requirements. Ready to shortlist.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Student\n");
        sb.append(a.getStudentName()).append("  (").append(a.getStudentId()).append(")\n");
        sb.append(a.getProgram()).append("\n");
        sb.append("CGPA: ").append(Format.cgpa(a.getCgpa())).append("\n");
        sb.append("Family income: ").append(Format.money(a.getFamilyIncome())).append("\n\n");
        sb.append("Scholarship\n").append(a.getScholarshipTitle()).append("\n");
        if (s != null) {
            sb.append(s.getCriteria().describe()).append("\n\n");
        }
        sb.append("Check result\n").append(verdict);
        detailText.setText(sb.toString());
        detailText.setCaretPosition(0);
    }

    private void shortlistSelected() {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) {
            Theme.message(statusLabel, "Select at least one application.", true);
            return;
        }
        List<String> ids = new ArrayList<String>();
        for (int row : rows) {
            ids.add(shown.get(row).getId());
        }

        int done = 0;
        StringBuilder skipped = new StringBuilder();
        for (String id : ids) {
            Result result = facade.shortlist(id);
            if (result.isOk()) {
                done++;
            } else {
                skipped.append("\n").append(id).append(": ").append(result.getMessage());
            }
        }
        load();

        String message = done + " application(s) shortlisted.";
        if (skipped.length() > 0) {
            warn(message + "\nNot shortlisted:" + skipped);
            Theme.message(statusLabel, message, done == 0);
        } else {
            Theme.message(statusLabel, message, false);
        }
    }
}
