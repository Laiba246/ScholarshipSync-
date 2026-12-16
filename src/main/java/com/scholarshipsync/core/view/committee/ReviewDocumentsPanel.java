package com.scholarshipsync.core.view.committee;

import com.scholarshipsync.core.controller.CommitteeController;
import com.scholarshipsync.core.model.domain.Application;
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
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

/**
 * Committee screen: "Review Documents" use case.
 * Left: applications waiting for a document check. Right: the documents of the
 * selected application, which the committee marks Verified or Invalid.
 */
public class ReviewDocumentsPanel extends ScreenPanel {
    private final CommitteeController facade;

    private final DefaultTableModel applicationModel =
            Theme.model("Application", "Student", "Scholarship", "Documents");
    private final JTable applicationTable = Theme.table(applicationModel);

    private final DefaultTableModel documentModel = Theme.model("Document", "File", "Status");
    private final JTable documentTable = Theme.table(documentModel);

    private final JLabel studentLabel = Theme.label("Select an application to review its documents.");
    private final JLabel statusLabel = statusLabel();

    private final List<Application> shown = new ArrayList<>();

    public ReviewDocumentsPanel(Navigator nav, CommitteeController facade) {
        super(nav, "Review Documents", "Check the documents each student has submitted", true);
        this.facade = facade;

        Theme.widths(applicationTable, 100, 120, 190, 90);
        Theme.widths(documentTable, 130, 170, 90);

        // ---- left: applications ----
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(Theme.tableScroll(applicationTable), BorderLayout.CENTER);

        // ---- right: documents ----
        RoundedButton invalid = Theme.secondaryButton("Mark Invalid");
        RoundedButton verified = Theme.primaryButton("Mark Verified");
        verified.setPreferredSize(new Dimension(150, 38));

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(studentLabel, BorderLayout.NORTH);
        content.add(Theme.tableScroll(documentTable), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(buttonRow(invalid, verified), BorderLayout.EAST);
        content.add(bottom, BorderLayout.SOUTH);
        JPanel right = titledCard("Submitted Documents", content);

        body.add(twoColumns(left, right), BorderLayout.CENTER);

        applicationTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadDocuments();
            }
        });
        verified.addActionListener(e -> mark(SubmittedDocument.VERIFIED));
        invalid.addActionListener(e -> mark(SubmittedDocument.INVALID));
    }

    @Override
    public void onShow() {
        loadApplications(null);
    }

    private void loadApplications(String keepId) {
        shown.clear();
        shown.addAll(facade.getApplications(ApplicationStatus.PENDING, ApplicationStatus.SHORTLISTED));
        applicationModel.setRowCount(0);
        int select = -1;
        for (int i = 0; i < shown.size(); i++) {
            Application a = shown.get(i);
            applicationModel.addRow(new Object[]{a.getId(), a.getStudentName(), a.getScholarshipTitle(),
                    a.getVerificationStatus()});
            if (a.getId().equals(keepId)) {
                select = i;
            }
        }
        if (select < 0 && !shown.isEmpty()) {
            select = 0;
        }
        if (select >= 0) {
            applicationTable.setRowSelectionInterval(select, select);
        } else {
            loadDocuments();
        }
    }

    private Application selectedApplication() {
        int row = applicationTable.getSelectedRow();
        return row >= 0 && row < shown.size() ? shown.get(row) : null;
    }

    private void loadDocuments() {
        documentModel.setRowCount(0);
        Application a = selectedApplication();
        if (a == null) {
            studentLabel.setText(shown.isEmpty() ? "There are no applications to review."
                    : "Select an application to review its documents.");
            return;
        }
        studentLabel.setText(a.getStudentName() + "  (" + a.getStudentId() + ")   CGPA "
                + Format.cgpa(a.getCgpa()) + "   Income " + Format.money(a.getFamilyIncome()));
        for (SubmittedDocument doc : a.getDocuments()) {
            documentModel.addRow(new Object[]{doc.getType(), doc.getFileName(), doc.getStatus()});
        }
        if (documentModel.getRowCount() > 0) {
            documentTable.setRowSelectionInterval(0, 0);
        }
    }

    private void mark(String status) {
        Application a = selectedApplication();
        int docRow = documentTable.getSelectedRow();
        if (a == null || docRow < 0) {
            Theme.message(statusLabel, "Select an application and a document first.", true);
            return;
        }
        Result result = facade.setDocumentStatus(a.getId(), docRow, status);
        loadApplications(a.getId());
        if (docRow < documentModel.getRowCount()) {
            documentTable.setRowSelectionInterval(docRow, docRow);
        }
        Theme.message(statusLabel, result.getMessage(), !result.isOk());
    }
}
