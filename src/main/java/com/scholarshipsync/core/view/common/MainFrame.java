
package com.scholarshipsync.core.view.common;

import com.scholarshipsync.app.ApplicationConfig;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.view.admin.DefineEligibilityPanel;
import com.scholarshipsync.core.view.admin.ImportScholarshipPanel;
import com.scholarshipsync.core.view.admin.ManageAccountsPanel;
import com.scholarshipsync.core.view.admin.ManageScholarshipsPanel;
import com.scholarshipsync.core.view.auth.LoginPanel;
import com.scholarshipsync.core.view.committee.ApproveRejectPanel;
import com.scholarshipsync.core.view.committee.ReviewDocumentsPanel;
import com.scholarshipsync.core.view.committee.ScheduleInterviewPanel;
import com.scholarshipsync.core.view.committee.ShortlistApplicationsPanel;
import com.scholarshipsync.core.view.staff.AdvertiseScholarshipPanel;
import com.scholarshipsync.core.view.student.ApplicationStatusPanel;
import com.scholarshipsync.core.view.student.SubmitApplicationPanel;
import com.scholarshipsync.core.view.student.ViewAdvertisementsPanel;

import java.awt.AWTEvent;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

public class MainFrame extends JFrame implements Navigator {

    private static final int IDLE_MINUTES = 10;

    private final ApplicationConfig config;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final Map<String, Screen> screens = new HashMap<>();
    private final Timer idleTimer;

    public MainFrame(ApplicationConfig config) {

        super("ScholarshipSync - Your Future, In Sync.");

        this.config = config;

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        registerScreens();

        getContentPane().add(root);
        getContentPane().setPreferredSize(new Dimension(1100, 700));

        pack();

        setResizable(true);
        setLocationRelativeTo(null);

        idleTimer = new Timer(
                IDLE_MINUTES * 60 * 1000,
                e -> autoLogout()
        );

        idleTimer.setRepeats(false);

        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (config.auth().getCurrentUser() != null) {
                idleTimer.restart();
            }
        }, AWTEvent.MOUSE_EVENT_MASK
                | AWTEvent.MOUSE_MOTION_EVENT_MASK
                | AWTEvent.KEY_EVENT_MASK);

        show(Screens.LOGIN);
    }

    private void registerScreens() {

        register(Screens.LOGIN, new LoginPanel(this, config.auth()));

        register(Screens.DASH_STUDENT,
                new DashboardPanel(this, config.auth(), Role.STUDENT, Arrays.asList(
                        new DashboardPanel.Tile(
                                Screens.VIEW_ADS,
                                "View Advertisements",
                                "See scholarships open for your program, criteria and deadlines."
                        ),
                        new DashboardPanel.Tile(
                                Screens.SUBMIT_APPLICATION,
                                "Submit Application",
                                "Fill in the application form and attach your documents."
                        ),
                        new DashboardPanel.Tile(
                                Screens.APPLICATION_STATUS,
                                "Application Status",
                                "Track your application status."
                        )
                )));

        register(Screens.DASH_ADMIN,
                new DashboardPanel(this, config.auth(), Role.ADMIN, Arrays.asList(
                        new DashboardPanel.Tile(
                                Screens.MANAGE_ACCOUNTS,
                                "Manage Accounts",
                                "Create student and staff accounts."
                        ),
                        new DashboardPanel.Tile(
                                Screens.IMPORT,
                                "Import Scholarships",
                                "Receive scholarship information from HEC and PEEF."
                        ),
                        new DashboardPanel.Tile(
                                Screens.MANAGE,
                                "Manage Scholarships",
                                "Add or update scholarships and set program and category."
                        ),
                        new DashboardPanel.Tile(
                                Screens.ELIGIBILITY,
                                "Eligibility Criteria",
                                "Define CGPA, income and document rules."
                        )
                )));

        register(Screens.DASH_COMMITTEE,
                new DashboardPanel(this, config.auth(), Role.COMMITTEE, Arrays.asList(
                        new DashboardPanel.Tile(
                                Screens.REVIEW_DOCUMENTS,
                                "Review Documents",
                                "Check submitted student documents."
                        ),
                        new DashboardPanel.Tile(
                                Screens.SHORTLIST,
                                "Shortlist Applications",
                                "Shortlist applications that meet requirements."
                        ),
                        new DashboardPanel.Tile(
                                Screens.INTERVIEW,
                                "Schedule Interviews",
                                "Arrange interviews for shortlisted applicants."
                        ),
                        new DashboardPanel.Tile(
                                Screens.APPROVE,
                                "Approve / Reject",
                                "Make the final decision and notify the student."
                        )
                )));

        register(Screens.DASH_MARKETING,
                new DashboardPanel(this, config.auth(), Role.MARKETING, Arrays.asList(
                        new DashboardPanel.Tile(
                                Screens.ADVERTISE,
                                "Advertise Scholarships",
                                "Create and publish scholarship advertisements."
                        )
                )));

        register(Screens.VIEW_ADS,
                new ViewAdvertisementsPanel(this, config.student()));

        register(Screens.SUBMIT_APPLICATION,
                new SubmitApplicationPanel(this, config.student()));

        ApplicationStatusPanel applicationStatus =
                new ApplicationStatusPanel(this, config.student());

        applicationStatus.registerObserver();

        register(Screens.APPLICATION_STATUS, applicationStatus);

        register(Screens.IMPORT,
                new ImportScholarshipPanel(this, config.imports()));

        register(Screens.MANAGE_ACCOUNTS,
                new ManageAccountsPanel(this, config.auth()));

        register(Screens.MANAGE,
                new ManageScholarshipsPanel(this, config.scholarships()));

        register(Screens.ELIGIBILITY,
                new DefineEligibilityPanel(this, config.scholarships()));

        register(Screens.REVIEW_DOCUMENTS,
                new ReviewDocumentsPanel(this, config.committee()));

        register(Screens.SHORTLIST,
                new ShortlistApplicationsPanel(this, config.committee()));

        register(Screens.INTERVIEW,
                new ScheduleInterviewPanel(this, config.committee()));

        register(Screens.APPROVE,
                new ApproveRejectPanel(this, config.committee()));

        register(Screens.ADVERTISE,
                new AdvertiseScholarshipPanel(this, config.advertisements()));
    }

    private <T extends JPanel & Screen> void register(String name, T panel) {
        root.add(panel, name);
        screens.put(name, panel);
    }

    @Override
    public final void show(String screenName) {
        Screen screen = screens.get(screenName);

        if (screen != null) {
            screen.onShow();
        }

        cards.show(root, screenName);
    }

    @Override
    public void showHome() {

        User user = config.auth().getCurrentUser();

        if (user == null) {
            show(Screens.LOGIN);
            return;
        }

        idleTimer.restart();
        show(Screens.homeFor(user.getRole()));
    }

    @Override
    public void logout() {
        idleTimer.stop();
        config.auth().logout();
        show(Screens.LOGIN);
    }

    private void autoLogout() {

        if (config.auth().getCurrentUser() != null) {

            logout();

            JOptionPane.showMessageDialog(
                    this,
                    "You were logged out because of inactivity.",
                    "ScholarshipSync",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
