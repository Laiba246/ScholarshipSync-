package com.scholarshipsync.core.view.student;

import com.scholarshipsync.core.controller.StudentController;
import com.scholarshipsync.core.model.domain.Advertisement;
import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.common.util.Format;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.RoundedButton;
import com.scholarshipsync.core.view.common.ScreenPanel;
import com.scholarshipsync.core.view.common.Screens;
import com.scholarshipsync.core.view.common.Theme;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Student screen: "View Advertisement" use case.
 * Left: list of published advertisements. Right: details of the selected one
 * and an Apply button (only when the student is allowed to apply).
 */
public class ViewAdvertisementsPanel extends ScreenPanel {
    private final StudentController facade;

    private final JComboBox<String> filterBox = Theme.comboBox(new String[]{"My Program", "All Programs"});
    private final DefaultTableModel model = Theme.model("Scholarship", "Category", "Deadline");
    private final JTable table = Theme.table(model);

    private final JLabel detailTitle = Theme.heading("Scholarship Details");
    private final JTextArea detailText = Theme.infoText();
    private final JLabel eligibilityLabel = statusLabel();
    private final RoundedButton applyButton = Theme.primaryButton("Apply Now");

    private final List<Scholarship> shown = new ArrayList<>();

    public ViewAdvertisementsPanel(Navigator nav, StudentController facade) {
        super(nav, "Scholarship Advertisements", "Browse open scholarships and apply", true);
        this.facade = facade;

        Theme.widths(table, 230, 110, 110);

        // ---- filter row ----
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);
        filterBox.setPreferredSize(new java.awt.Dimension(180, Theme.FIELD_HEIGHT));
        filterRow.add(Theme.label("Show scholarships for:"));
        filterRow.add(filterBox);

        // ---- left: list ----
        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(filterRow, BorderLayout.NORTH);
        left.add(Theme.tableScroll(table), BorderLayout.CENTER);

        // ---- right: details ----
        JPanel right = Theme.card();
        right.setLayout(new BorderLayout(0, 12));
        right.add(detailTitle, BorderLayout.NORTH);
        right.add(Theme.plainScroll(detailText), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(eligibilityLabel, BorderLayout.NORTH);
        bottom.add(buttonRow(applyButton), BorderLayout.SOUTH);
        right.add(bottom, BorderLayout.SOUTH);

        body.add(twoColumns(left, right), BorderLayout.CENTER);

        // ---- behaviour ----
        filterBox.addActionListener(e -> loadAdvertisements());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails(selectedScholarship());
            }
        });
        applyButton.addActionListener(e -> {
            Scholarship s = selectedScholarship();
            if (s != null) {
                facade.setPreselectedScholarship(s.getId());
                nav.show(Screens.SUBMIT_APPLICATION);
            }
        });
    }

    @Override
    public void onShow() {
        loadAdvertisements();
    }

    private void loadAdvertisements() {
        User me = facade.getCurrentUser();
        boolean onlyMine = filterBox.getSelectedIndex() == 0;

        shown.clear();
        model.setRowCount(0);
        for (Advertisement ad : facade.getPublishedAdvertisements()) {
            Scholarship s = facade.getScholarship(ad.getScholarshipId());
            if (s == null) {
                continue;
            }
            if (onlyMine && me != null && !s.getProgram().equals(me.getProgram())) {
                continue;
            }
            shown.add(s);
            model.addRow(new Object[]{s.getTitle(), s.getCategory(), Format.date(s.getDeadline())});
        }

        if (shown.isEmpty()) {
            showDetails(null);
        } else {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private Scholarship selectedScholarship() {
        int row = table.getSelectedRow();
        return row >= 0 && row < shown.size() ? shown.get(row) : null;
    }

    private void showDetails(Scholarship s) {
        applyButton.setEnabled(false);
        if (s == null) {
            detailTitle.setText("Scholarship Details");
            detailText.setText(shown.isEmpty()
                    ? "No scholarships are currently available."
                    : "Select a scholarship from the list to see its details.");
            Theme.message(eligibilityLabel, " ", false);
            return;
        }

        Advertisement ad = facade.getAdvertisementFor(s.getId());
        detailTitle.setText(s.getTitle());
        StringBuilder sb = new StringBuilder();
        sb.append("Category: ").append(s.getCategory()).append("\n");
        sb.append("Program: ").append(s.getProgram()).append("\n");
        if (s.getAmount() > 0) {
            sb.append("Funding: ").append(Format.money(s.getAmount()))
                    .append(" (").append(s.getSeats()).append(" seats)\n");
        }
        sb.append("Application deadline: ").append(Format.date(s.getDeadline())).append("\n\n");
        sb.append("About this scholarship\n");
        sb.append(ad != null ? ad.getText() : s.getDescription()).append("\n\n");
        sb.append("Eligibility criteria\n").append(s.getCriteria().describe());
        detailText.setText(sb.toString());
        detailText.setCaretPosition(0);

        // Can this student apply?
        User me = facade.getCurrentUser();
        if (me != null && !s.getProgram().equals(me.getProgram())) {
            Theme.message(eligibilityLabel, "Not eligible: this scholarship is only for " + s.getProgram() + " students.", true);
        } else if (!s.isOpen()) {
            Theme.message(eligibilityLabel, "Applications for this scholarship are closed.", true);
        } else if (me != null && facade.hasApprovedScholarship(me.getId())) {
            Theme.message(eligibilityLabel, "You already have an approved scholarship.", true);
        } else {
            Theme.message(eligibilityLabel, "Open for applications until " + Format.date(s.getDeadline()) + ".", false);
            applyButton.setEnabled(true);
        }
    }
}
