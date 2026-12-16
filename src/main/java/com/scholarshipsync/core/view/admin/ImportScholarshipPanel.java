package com.scholarshipsync.core.view.admin;

import com.scholarshipsync.core.controller.ImportController;
import com.scholarshipsync.common.exception.PortalException;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.dto.ScholarshipInfo;
import com.scholarshipsync.common.util.Format;
import com.scholarshipsync.core.view.common.Navigator;
import com.scholarshipsync.core.view.common.RoundedButton;
import com.scholarshipsync.core.view.common.ScreenPanel;
import com.scholarshipsync.core.view.common.Theme;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin screen: "Import Scholarship Information" use case.
 * Pick a portal, fetch its scholarships, review them, then confirm the import.
 * The portal-specific work is hidden behind the PortalAdapter interface.
 */
public class ImportScholarshipPanel extends ScreenPanel {
    private final ImportController facade;

    private final JComboBox<String> portalBox;
    private final DefaultTableModel model = Theme.model("Title", "Category", "Program", "Deadline", "Result");
    private final JTable table = Theme.table(model);
    private final JLabel statusLabel = statusLabel();
    private final RoundedButton confirmButton = Theme.primaryButton("Confirm Import");

    private List<ScholarshipInfo> fetched = new ArrayList<>();
    private int newCount = 0;

    public ImportScholarshipPanel(Navigator nav, ImportController facade) {
        super(nav, "Import Scholarships", "Receive scholarship information from external portals", true);
        this.facade = facade;
        portalBox = Theme.comboBox(facade.getPortalNames());

        Theme.widths(table, 330, 120, 180, 120, 120);

        // ---- top row ----
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        portalBox.setPreferredSize(new Dimension(220, Theme.FIELD_HEIGHT));
        RoundedButton fetch = Theme.primaryButton("Fetch Scholarships");
        fetch.setPreferredSize(new Dimension(180, 38));
        top.add(Theme.label("External portal:"));
        top.add(portalBox);
        top.add(fetch);

        // ---- middle: table ----
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(top, BorderLayout.NORTH);
        center.add(Theme.tableScroll(table), BorderLayout.CENTER);
        body.add(center, BorderLayout.CENTER);

        // ---- footer ----
        RoundedButton cancel = Theme.secondaryButton("Cancel");
        confirmButton.setPreferredSize(new Dimension(160, 38));
        body.add(footer(statusLabel, buttonRow(cancel, confirmButton)), BorderLayout.SOUTH);

        fetch.addActionListener(e -> fetchFromPortal());
        cancel.addActionListener(e -> reset("Import cancelled. Nothing was saved."));
        confirmButton.addActionListener(e -> confirmImport());
    }

    @Override
    public void onShow() {
        reset(" ");
    }

    private void reset(String message) {
        fetched = new ArrayList<>();
        newCount = 0;
        model.setRowCount(0);
        confirmButton.setEnabled(false);
        Theme.message(statusLabel, message, false);
    }

    private void fetchFromPortal() {
        String portal = (String) portalBox.getSelectedItem();
        try {
            fetched = facade.fetchFromPortal(portal);
        } catch (PortalException ex) {
            reset(" ");
            Theme.message(statusLabel, "The portal is unavailable right now. Please try again later.", true);
            return;
        } catch (RuntimeException ex) {
            reset(" ");
            Theme.message(statusLabel, "Something went wrong while importing. Nothing was saved.", true);
            return;
        }

        model.setRowCount(0);
        newCount = 0;
        for (ScholarshipInfo info : fetched) {
            boolean duplicate = facade.isDuplicate(info);
            if (!duplicate) {
                newCount++;
            }
            model.addRow(new Object[]{info.getTitle(), info.getCategory(), info.getProgram(),
                    Format.date(info.getDeadline()), duplicate ? "Already exists" : "New"});
        }

        confirmButton.setEnabled(newCount > 0);
        if (newCount == 0) {
            Theme.message(statusLabel, "No new updates found. All scholarships are already in the system.", false);
        } else {
            Theme.message(statusLabel, newCount + " new scholarship(s) found. Press Confirm Import to save them.", false);
        }
    }

    private void confirmImport() {
        Result result = facade.importScholarships(fetched);
        if (result.isOk()) {
            info(result.getMessage());
            reset("Import completed.");
        } else {
            Theme.message(statusLabel, result.getMessage(), true);
        }
    }
}
