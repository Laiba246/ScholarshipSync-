package com.scholarshipsync.core.view.student;

import com.scholarshipsync.core.controller.StudentController;
import com.scholarshipsync.common.integration.notification.StatusObserver;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.common.util.Format;
import com.scholarshipsync.common.validation.common.Validator;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.ScreenPanel;
import com.scholarshipsync.core.view.common.Theme;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Student screen: "View Application Status" use case (read-only).
 *
 * OBSERVER PATTERN: this screen is an observer of application status changes.
 * Whenever the committee changes a status, the change is remembered here and
 * shown as a banner the next time that student opens the screen.
 */
public class ApplicationStatusPanel extends ScreenPanel implements StatusObserver {
    private final StudentController facade;

    private final DefaultTableModel model = Theme.model("Application ID", "Scholarship", "Submitted", "Status");
    private final JTable table = Theme.table(model);
    private final JTextArea detailText = Theme.infoText();
    private final JLabel detailTitle = Theme.heading("Application Details");

    private final JPanel banner = new JPanel(new BorderLayout());
    private final JLabel bannerLabel = new JLabel(" ");
    private final JPanel bannerWrap;

    private final List<Application> shown = new ArrayList<>();
    private final Map<String, List<String>> pendingNotes = new HashMap<>();

    public void registerObserver() {
        facade.addStatusObserver(this);
    }

    public ApplicationStatusPanel(Navigator nav, StudentController facade) {
        super(nav, "Application Status", "Track your scholarship applications", true);
        this.facade = facade;
        Theme.widths(table, 95, 180, 100, 140);

        // ---- update banner (hidden until there is news) ----
        banner.setBackground(Theme.SAGE);
        banner.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        bannerLabel.setFont(Theme.SMALL_FONT);
        bannerLabel.setForeground(Theme.CREAM);
        banner.add(bannerLabel, BorderLayout.CENTER);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        wrap.add(banner, BorderLayout.CENTER);
        wrap.setVisible(false);
        this.bannerWrap = wrap;
        body.add(bannerWrap, BorderLayout.NORTH);

        // ---- left: my applications ----
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(Theme.tableScroll(table), BorderLayout.CENTER);

        // ---- right: details ----
        JPanel right = Theme.card();
        right.setLayout(new BorderLayout(0, 12));
        right.add(detailTitle, BorderLayout.NORTH);
        right.add(Theme.plainScroll(detailText), BorderLayout.CENTER);

        body.add(twoColumns(left, right), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails(selectedApplication());
            }
        });
    }

    // ---- Observer: called by ApplicationService whenever a status changes ----
    @Override
    public void onStatusChanged(Application application) {
        List<String> notes = pendingNotes.get(application.getStudentId());
        if (notes == null) {
            notes = new ArrayList<>();
            pendingNotes.put(application.getStudentId(), notes);
        }
        notes.add(application.getId() + " is now " + application.getStatus());
    }

    @Override
    public void onShow() {
        loadApplications();

        User me = facade.getCurrentUser();
        List<String> notes = me == null ? null : pendingNotes.remove(me.getId());
        if (notes == null || notes.isEmpty()) {
            bannerWrap.setVisible(false);
        } else {
            StringBuilder sb = new StringBuilder("<html>Status update: ");
            for (int i = 0; i < notes.size(); i++) {
                sb.append(i > 0 ? "  |  " : "").append(notes.get(i));
            }
            bannerLabel.setText(sb.append("</html>").toString());
            bannerWrap.setVisible(true);
        }
    }

    private void loadApplications() {
        shown.clear();
        shown.addAll(facade.getMyApplications());
        model.setRowCount(0);
        for (Application a : shown) {
            model.addRow(new Object[]{a.getId(), a.getScholarshipTitle(), Format.date(a.getSubmittedDate()), a.getStatus()});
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
        if (a == null) {
            detailTitle.setText("Application Details");
            detailText.setText(shown.isEmpty()
                    ? "You have not submitted any applications yet."
                    : "Select an application to see its details.");
            return;
        }
        Scholarship s = facade.getScholarship(a.getScholarshipId());

        detailTitle.setText(a.getId() + "  -  " + a.getStatus());
        StringBuilder sb = new StringBuilder();
        sb.append("Status message\n").append(statusMessage(a)).append("\n\n");
        sb.append("Application\n");
        sb.append("Submitted on: ").append(Format.date(a.getSubmittedDate())).append("\n");
        sb.append("CGPA: ").append(Format.cgpa(a.getCgpa())).append("\n");
        sb.append("Family income: ").append(Format.money(a.getFamilyIncome())).append("\n");
        sb.append("Documents: ").append(a.getVerificationStatus()).append("\n\n");
        sb.append("Scholarship\n");
        sb.append(a.getScholarshipTitle()).append("\n");
        if (s != null) {
            sb.append(s.getCategory()).append("  |  ").append(s.getProgram()).append("\n");
            sb.append("Deadline: ").append(Format.date(s.getDeadline()));
        }
        detailText.setText(sb.toString());
        detailText.setCaretPosition(0);
    }

    private String statusMessage(Application a) {
        return switch (a.getStatus()) {
            case PENDING -> "Your application has been received and is waiting for review.";
            case SHORTLISTED -> "Good news! Your application has been shortlisted. Please wait for the next update.";
            case INTERVIEW -> "Your interview is scheduled for " + a.getInterviewInfo() + ".";
            case APPROVED -> "Congratulations! Your scholarship has been approved.";
            case REJECTED -> "Sorry, your application was not successful."
                    + (Validator.isBlank(a.getRemarks()) ? "" : "\nReason: " + a.getRemarks());
        };
    }
}
