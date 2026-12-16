
package com.scholarshipsync.core.view.staff;

import com.scholarshipsync.core.controller.AdvertisementController;
import com.scholarshipsync.core.model.domain.Advertisement;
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

public class AdvertiseScholarshipPanel extends ScreenPanel {

    private final AdvertisementController facade;

    private final JComboBox<String> scholarshipBox =
            Theme.comboBox(new String[0]);

    private final JTextField categoryField = Theme.textField();
    private final JTextField programField = Theme.textField();
    private final JTextField deadlineField = Theme.textField();

    private final JTextArea eligibilityArea = Theme.textArea();
    private final JTextArea adTextArea = Theme.textArea();

    private final DefaultTableModel model =
            Theme.model("Ad ID", "Scholarship", "Status");

    private final JTable table = Theme.table(model);

    private final JLabel statusLabel = statusLabel();

    private final RoundedButton draftButton =
            Theme.secondaryButton("Save as Draft");

    private final RoundedButton publishButton =
            Theme.primaryButton("Publish");

    private List<Scholarship> options = new ArrayList<>();
    private final List<Advertisement> ads = new ArrayList<>();

    private boolean updating = false;

    public AdvertiseScholarshipPanel(
            Navigator nav,
            AdvertisementController facade) {

        super(nav, "Advertise Scholarships",
                "Publish scholarship notices for students", true);

        this.facade = facade;

        Theme.lock(categoryField);
        Theme.lock(programField);

        eligibilityArea.setEditable(false);
        eligibilityArea.setBackground(Theme.CREAM_DARK);

        deadlineField.setToolTipText("Format: dd-MM-yyyy");

        Theme.widths(table, 80, 270, 90);

        FormPanel form = new FormPanel(130);

        form.addRow("Scholarship", scholarshipBox);
        form.addRow("Category", categoryField);
        form.addRow("Program", programField);
        form.addRow("Deadline", deadlineField);
        form.addRow("Eligibility",
                Theme.areaScroll(eligibilityArea, 92));
        form.addRow("Advertisement",
                Theme.areaScroll(adTextArea, 80), true);

        publishButton.setPreferredSize(
                new Dimension(130, 38));

        JPanel left = titledCard("New Advertisement", form);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(buttonRow(draftButton, publishButton),
                BorderLayout.EAST);

        left.add(bottom, BorderLayout.SOUTH);

        JPanel right = titledCard(
                "Advertisements",
                Theme.tableScroll(table));

        body.add(twoColumns(left, right), BorderLayout.CENTER);

        scholarshipBox.addActionListener(e -> {
            if (!updating) {
                loadSelected();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating) {
                selectScholarshipOfSelectedAd();
            }
        });

        draftButton.addActionListener(e -> save(false));
        publishButton.addActionListener(e -> save(true));
    }

    @Override
    public void onShow() {

        updating = true;

        options = facade.getAdvertisableScholarships();

        scholarshipBox.removeAllItems();

        for (Scholarship s : options) {

            // Show both ID and title in the dropdown.
            scholarshipBox.addItem(
                    s.getId() + " - " + s.getTitle());
        }

        updating = false;

        boolean ready = !options.isEmpty();

        draftButton.setEnabled(ready);
        publishButton.setEnabled(ready);

        loadAds();

        if (ready) {

            scholarshipBox.setSelectedIndex(0);
            loadSelected();

            Theme.message(statusLabel, " ", false);

        } else {

            clearForm();

            Theme.message(statusLabel,
                    "No scholarship is ready. Define eligibility criteria first.",
                    true);
        }
    }

    private void loadAds() {

        ads.clear();
        ads.addAll(facade.getAdvertisements());

        model.setRowCount(0);

        for (Advertisement ad : ads) {

            Scholarship s =
                    facade.getScholarship(ad.getScholarshipId());

            model.addRow(new Object[]{
                    ad.getId(),
                    s == null ? "-" : s.getTitle(),
                    ad.getStatusLabel()
            });
        }
    }

    private Scholarship selectedScholarship() {

        int index = scholarshipBox.getSelectedIndex();

        return index >= 0 && index < options.size()
                ? options.get(index)
                : null;
    }

    private void clearForm() {

        categoryField.setText("");
        programField.setText("");
        deadlineField.setText("");
        eligibilityArea.setText("");
        adTextArea.setText("");
    }

    private void loadSelected() {

        Scholarship s = selectedScholarship();

        if (s == null) {
            clearForm();
            return;
        }

        categoryField.setText(s.getCategory());
        programField.setText(s.getProgram());

        deadlineField.setText(
                Format.date(s.getDeadline()));

        eligibilityArea.setText(
                s.getCriteria().describe());

        eligibilityArea.setCaretPosition(0);

        Advertisement ad =
                facade.getAdvertisementFor(s.getId());

        adTextArea.setText(
                ad == null ? "" : ad.getText());

        adTextArea.setCaretPosition(0);

        Theme.message(statusLabel, " ", false);

        updating = true;

        table.clearSelection();

        for (int i = 0; i < ads.size(); i++) {

            if (ads.get(i).getScholarshipId()
                    .equals(s.getId())) {

                table.setRowSelectionInterval(i, i);
                break;
            }
        }

        updating = false;
    }

    private void selectScholarshipOfSelectedAd() {

        int row = table.getSelectedRow();

        if (row < 0 || row >= ads.size()) {
            return;
        }

        String scholarshipId =
                ads.get(row).getScholarshipId();

        for (int i = 0; i < options.size(); i++) {

            if (options.get(i).getId().equals(scholarshipId)) {

                scholarshipBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void save(boolean publish) {

        Scholarship s = selectedScholarship();

        // Diagnostic: identify the selected scholarship.
        System.out.println("\n========== ADVERTISEMENT SAVE CHECK ==========");

        System.out.println("Selected dropdown index: "
                + scholarshipBox.getSelectedIndex());

        System.out.println("Selected dropdown text: "
                + scholarshipBox.getSelectedItem());

        System.out.println("Selected scholarship ID: "
                + (s == null ? "NULL" : s.getId()));

        if (s == null) {

            error("Please select a scholarship.");
            return;
        }

        if (Validator.isBlank(adTextArea.getText())
                || Validator.isBlank(deadlineField.getText())) {

            error("Please complete the advertisement text and the deadline.");
            return;
        }

        LocalDate deadline =
                Validator.parseDate(deadlineField.getText());

        if (deadline == null) {

            error("Deadline must be a valid date in dd-MM-yyyy format.");
            return;
        }

        if (publish && deadline.isBefore(LocalDate.now())) {

            error("A published advertisement needs a deadline that is today or later.");
            return;
        }

        System.out.println("Scholarship ID being sent to facade: "
                + s.getId());

        Result result = facade.saveAdvertisement(
                s.getId(),
                adTextArea.getText().trim(),
                deadline,
                publish
        );

        System.out.println("Advertisement save result: "
                + result.getMessage());

        System.out.println("================================================\n");

        if (result.isOk()) {

            info(result.getMessage());

            String keep = s.getId();

            onShow();

            for (int i = 0; i < options.size(); i++) {

                if (options.get(i).getId().equals(keep)) {

                    scholarshipBox.setSelectedIndex(i);
                    break;
                }
            }

        } else {

            error(result.getMessage());
        }
    }

    private void error(String text) {
        Theme.message(statusLabel, text, true);
    }
}
