package view;

import controller.LibraryController;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Staff / Library Member Dashboard inspired directly by the reference UI:
 * Navigation: Resources | Library Members | User Info | Locked Requests (N) | Issue | Return | Records
 * Bottom bar: Clear all data | Save records to file | Open records file
 */
public class LibraryMemberDashboardFrame extends JFrame {
    private final LibraryController controller;
    private final LibraryMember currentMember;
    private final Runnable refreshListener;

    private String activeTab = "MEMBERS";
    private JPanel navPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    // 1. Resources
    private DefaultTableModel resourcesModel;
    private JTable resourcesTable;
    private JTextField resourceSearchField;

    // 2. Library Members
    private DefaultTableModel membersModel;
    private JTable membersTable;
    private JTextField memberSearchField;

    // 3. User Info
    private DefaultTableModel usersModel;
    private JTable usersTable;
    private JTextField userSearchField;

    // 4. Locked Requests
    private DefaultTableModel lockedModel;
    private JTable lockedTable;
    private JTextField lockedSearchField;

    // 5. Issue
    private JComboBox<String> issueUserCombo;
    private JComboBox<String> issueResourceCombo;
    private JLabel issueCheckLabel;

    // 6. Return
    private DefaultTableModel returnModel;
    private JTable returnTable;
    private JTextField returnSearchField;

    // 7. Records
    private DefaultTableModel recordsModel;
    private JComboBox<String> recordsFilterCombo;
    private JTextField recordsSearchField;

    public LibraryMemberDashboardFrame(LibraryController controller, LibraryMember currentMember) {
        this.controller = controller;
        this.currentMember = currentMember;

        setTitle("Digital Library Management System - Library Member Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ThemeConstants.CANVAS_BG);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(ThemeConstants.CANVAS_BG);
        body.setBorder(new EmptyBorder(16, 24, 16, 24));

        navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        navPanel.setBackground(ThemeConstants.CANVAS_BG);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.BORDER_SUBTLE),
                new EmptyBorder(22, 26, 22, 26)
        ));

        contentPanel.add(createResourcesTab(), "RESOURCES");
        contentPanel.add(createMembersTab(), "MEMBERS");
        contentPanel.add(createUsersTab(), "USERS");
        contentPanel.add(createLockedRequestsTab(), "LOCKED");
        contentPanel.add(createIssueTab(), "ISSUE");
        contentPanel.add(createReturnTab(), "RETURN");
        contentPanel.add(createRecordsTab(), "RECORDS");

        body.add(navPanel, BorderLayout.NORTH);
        body.add(contentPanel, BorderLayout.CENTER);
        body.add(createBottomUtilityBar(), BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);

        rebuildNavBar();
        cardLayout.show(contentPanel, activeTab);

        refreshListener = () -> SwingUtilities.invokeLater(this::refreshAllTabs);
        controller.addRefreshListener(refreshListener);
        refreshAllTabs();
    }

    @Override
    public void dispose() {
        controller.removeRefreshListener(refreshListener);
        super.dispose();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setBackground(ThemeConstants.HEADER_BLUE);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Digital Library Management System");
        title.setFont(ThemeConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Built with OOP and MVC: Model, View, Controller");
        subtitle.setFont(ThemeConstants.SUBTITLE_FONT);
        subtitle.setForeground(new Color(219, 234, 254));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel sessionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        sessionRow.setBackground(ThemeConstants.HEADER_BLUE);
        JLabel logged = new JLabel("Logged in as Library member: " + currentMember.getName() + " (" + currentMember.getMemberId() + ")");
        logged.setFont(ThemeConstants.BODY_FONT);
        logged.setForeground(Color.WHITE);

        JButton logoutBtn = ThemeConstants.createActionButton("Log out", ThemeConstants.HEADER_LOGOUT_BG, Color.WHITE);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame(controller).setVisible(true);
        });

        sessionRow.add(logged);
        sessionRow.add(logoutBtn);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(10));
        header.add(sessionRow);
        return header;
    }

    private void rebuildNavBar() {
        navPanel.removeAll();
        int activeLocked = controller.getActiveReservations().size();

        addNavButton("Resources", "RESOURCES");
        addNavButton("Library Members", "MEMBERS");
        addNavButton("User Info", "USERS");
        addNavButton("Locked Requests (" + activeLocked + ")", "LOCKED");
        addNavButton("Issue", "ISSUE");
        addNavButton("Return", "RETURN");
        addNavButton("Records", "RECORDS");

        navPanel.revalidate();
        navPanel.repaint();
    }

    private void addNavButton(String label, String key) {
        JButton btn = ThemeConstants.createNavButton(label, activeTab.equals(key));
        btn.addActionListener(e -> {
            activeTab = key;
            rebuildNavBar();
            cardLayout.show(contentPanel, key);
            refreshAllTabs();
        });
        navPanel.add(btn);
    }

    // --- TAB 1: RESOURCES ---

    private JPanel createResourcesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("Resources");
        title.setFont(ThemeConstants.SECTION_FONT);
        JLabel desc = new JLabel("Manage books, journals, and magazines. Add, edit, delete, or inspect availability and locked status.");
        desc.setFont(ThemeConstants.BODY_FONT);
        desc.setForeground(ThemeConstants.TEXT_MUTED);

        resourceSearchField = ThemeConstants.createSearchField("Search by ID, title, author, category, or status");
        attachDocListener(resourceSearchField, this::refreshResourcesTab);

        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(desc);
        top.add(Box.createVerticalStrut(10));
        top.add(resourceSearchField);

        resourcesModel = new DefaultTableModel(new String[]{"ID", "Type", "Title", "Author", "Year", "Category", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        resourcesTable = new JTable(resourcesModel);
        ThemeConstants.styleTable(resourcesTable);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton addBtn = ThemeConstants.createActionButton("Add Resource", ThemeConstants.NAV_BLUE, Color.WHITE);
        JButton editBtn = ThemeConstants.createActionButton("Edit", ThemeConstants.MUTED_SLATE, Color.WHITE);
        JButton viewBtn = ThemeConstants.createActionButton("View Info", ThemeConstants.NAV_BLUE, Color.WHITE);
        JButton deleteBtn = ThemeConstants.createActionButton("Delete", ThemeConstants.DANGER_RED, Color.WHITE);

        addBtn.addActionListener(e -> showAddOrEditResourceDialog(null));
        editBtn.addActionListener(e -> {
            String id = getSelectedId(resourcesTable, resourcesModel);
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Select a resource to edit.");
                return;
            }
            controller.getAllResources().stream().filter(r -> r.getResourceId().equals(id)).findFirst()
                    .ifPresent(this::showAddOrEditResourceDialog);
        });
        viewBtn.addActionListener(e -> {
            String id = getSelectedId(resourcesTable, resourcesModel);
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Select a resource to inspect.");
                return;
            }
            controller.getAllResources().stream().filter(r -> r.getResourceId().equals(id)).findFirst()
                    .ifPresent(r -> JOptionPane.showMessageDialog(this, r.displayResourceInfo(), r.getTitle(), JOptionPane.INFORMATION_MESSAGE));
        });
        deleteBtn.addActionListener(e -> {
            String id = getSelectedId(resourcesTable, resourcesModel);
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Select a resource to delete.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete resource " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String err = controller.deleteResource(id);
                if (err != null) {
                    JOptionPane.showMessageDialog(this, err, "Delete Error", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(viewBtn);
        actions.add(deleteBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(resourcesTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // --- TAB 2: LIBRARY MEMBERS ---

    private JPanel createMembersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("Library Members");
        title.setFont(ThemeConstants.SECTION_FONT);
        JLabel desc = new JLabel("Everyone who registers as a library member appears here. Open a member to see the items they issued and the returns they handled during their shift.");
        desc.setFont(ThemeConstants.BODY_FONT);
        desc.setForeground(ThemeConstants.TEXT_MUTED);

        memberSearchField = ThemeConstants.createSearchField("Search by ID or name");
        attachDocListener(memberSearchField, this::refreshMembersTab);

        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(desc);
        top.add(Box.createVerticalStrut(10));
        top.add(memberSearchField);

        membersModel = new DefaultTableModel(new String[]{"ID", "Name", "Items issued", "Items received back", "Role / Shift"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        membersTable = new JTable(membersModel);
        ThemeConstants.styleTable(membersTable);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton viewInfoBtn = ThemeConstants.createActionButton("View info", ThemeConstants.NAV_BLUE, Color.WHITE);
        JButton deleteBtn = ThemeConstants.createActionButton("Delete", ThemeConstants.DANGER_RED, Color.WHITE);

        viewInfoBtn.addActionListener(e -> {
            String id = getSelectedId(membersTable, membersModel);
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Select a library member first.");
                return;
            }
            showMemberDetailsDialog(id);
        });
        deleteBtn.addActionListener(e -> {
            String id = getSelectedId(membersTable, membersModel);
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Select a library member to delete.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete library member " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String err = controller.deleteMember(id, currentMember.getMemberId());
                if (err != null) {
                    JOptionPane.showMessageDialog(this, err, "Cannot Delete", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        actions.add(viewInfoBtn);
        actions.add(deleteBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(membersTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // --- TAB 3: USER INFO ---

    private JPanel createUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("User Info");
        title.setFont(ThemeConstants.SECTION_FONT);
        JLabel desc = new JLabel("Inspect registered library users, contact details, currently locked resources, and borrowing history.");
        desc.setFont(ThemeConstants.BODY_FONT);
        desc.setForeground(ThemeConstants.TEXT_MUTED);

        userSearchField = ThemeConstants.createSearchField("Search by User ID, name, or email");
        attachDocListener(userSearchField, this::refreshUsersTab);

        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(desc);
        top.add(Box.createVerticalStrut(10));
        top.add(userSearchField);

        usersModel = new DefaultTableModel(new String[]{"User ID", "Name", "Contact Details", "Active Locks", "Issued", "Returned"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        usersTable = new JTable(usersModel);
        ThemeConstants.styleTable(usersTable);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton viewBtn = ThemeConstants.createActionButton("View Info", ThemeConstants.NAV_BLUE, Color.WHITE);
        viewBtn.addActionListener(e -> {
            String id = getSelectedId(usersTable, usersModel);
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Select a user first.");
                return;
            }
            showUserDetailsDialog(id);
        });
        actions.add(viewBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(usersTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // --- TAB 4: LOCKED REQUESTS ---

    private JPanel createLockedRequestsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("Locked Requests");
        title.setFont(ThemeConstants.SECTION_FONT);
        JLabel desc = new JLabel("Process 60-minute user reservations when they arrive to collect resources. Expired requests release automatically.");
        desc.setFont(ThemeConstants.BODY_FONT);
        desc.setForeground(ThemeConstants.TEXT_MUTED);

        lockedSearchField = ThemeConstants.createSearchField("Search by Request ID, User ID/Name, or Resource Name");
        attachDocListener(lockedSearchField, this::refreshLockedTab);

        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(desc);
        top.add(Box.createVerticalStrut(10));
        top.add(lockedSearchField);

        lockedModel = new DefaultTableModel(
                new String[]{"Request ID", "User ID", "User Name", "Resource ID", "Resource Name", "Reserved At", "Remaining Time", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        lockedTable = new JTable(lockedModel);
        ThemeConstants.styleTable(lockedTable);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton confirmIssueBtn = ThemeConstants.createActionButton("Confirm Issue (LOCKED -> ISSUED)", ThemeConstants.NAV_BLUE, Color.WHITE);
        JButton cancelReqBtn = ThemeConstants.createActionButton("Cancel Reservation", ThemeConstants.DANGER_RED, Color.WHITE);

        confirmIssueBtn.addActionListener(e -> {
            String reqId = getSelectedId(lockedTable, lockedModel);
            if (reqId == null) {
                JOptionPane.showMessageDialog(this, "Select an active reservation request first.");
                return;
            }
            String err = controller.fulfillReservation(reqId, currentMember.getMemberId());
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Issue Failed", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Resource issued and reservation marked FULFILLED.");
            }
        });

        cancelReqBtn.addActionListener(e -> {
            String reqId = getSelectedId(lockedTable, lockedModel);
            if (reqId == null) {
                JOptionPane.showMessageDialog(this, "Select an active reservation request first.");
                return;
            }
            String err = controller.cancelReservation(reqId, null);
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Cancel Failed", JOptionPane.WARNING_MESSAGE);
            }
        });

        actions.add(confirmIssueBtn);
        actions.add(cancelReqBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(lockedTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // --- TAB 5: ISSUE ---

    private JPanel createIssueTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("Issue Resource");
        title.setFont(ThemeConstants.SECTION_FONT);
        JLabel desc = new JLabel("Issue an available resource or fulfill a user's active reservation lock.");
        desc.setFont(ThemeConstants.BODY_FONT);
        desc.setForeground(ThemeConstants.TEXT_MUTED);
        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(desc);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(248, 250, 252));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.BORDER_SUBTLE),
                new EmptyBorder(24, 24, 24, 24)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        issueUserCombo = new JComboBox<>();
        issueResourceCombo = new JComboBox<>();
        issueCheckLabel = new JLabel("Select a user and resource to verify eligibility.");
        issueCheckLabel.setFont(ThemeConstants.BODY_FONT);

        issueUserCombo.addActionListener(e -> updateIssueEligibilityHint());
        issueResourceCombo.addActionListener(e -> updateIssueEligibilityHint());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Select User:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(issueUserCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Select Resource:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(issueResourceCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(issueCheckLabel, gbc);

        JButton issueBtn = ThemeConstants.createActionButton("Confirm Issue", ThemeConstants.NAV_BLUE, Color.WHITE);
        issueBtn.addActionListener(e -> {
            String userSel = (String) issueUserCombo.getSelectedItem();
            String resSel = (String) issueResourceCombo.getSelectedItem();
            if (userSel == null || resSel == null) return;
            String userId = userSel.split(" - ")[0].trim();
            String resId = resSel.split(" - ")[0].trim();
            String err = controller.issueResource(userId, resId, currentMember.getMemberId());
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Cannot Issue", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Issued " + resId + " to " + userId + ".");
            }
        });

        gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        form.add(issueBtn, gbc);

        panel.add(top, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        return panel;
    }

    // --- TAB 6: RETURN ---

    private JPanel createReturnTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("Process Return");
        title.setFont(ThemeConstants.SECTION_FONT);
        JLabel desc = new JLabel("Select an issued resource to process its return and automatically calculate overdue fines if past due date.");
        desc.setFont(ThemeConstants.BODY_FONT);
        desc.setForeground(ThemeConstants.TEXT_MUTED);

        returnSearchField = ThemeConstants.createSearchField("Search issued resources by ID, title, or borrower");
        attachDocListener(returnSearchField, this::refreshReturnTab);

        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(desc);
        top.add(Box.createVerticalStrut(10));
        top.add(returnSearchField);

        returnModel = new DefaultTableModel(
                new String[]{"Resource ID", "Title", "Tx ID", "Borrower", "Issue Date", "Due Date", "Overdue Days"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        returnTable = new JTable(returnModel);
        ThemeConstants.styleTable(returnTable);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton returnBtn = ThemeConstants.createActionButton("Confirm Return", ThemeConstants.NAV_BLUE, Color.WHITE);
        returnBtn.addActionListener(e -> {
            String resId = getSelectedId(returnTable, returnModel);
            if (resId == null) {
                JOptionPane.showMessageDialog(this, "Select an issued resource row first.");
                return;
            }
            LibraryManager.ReturnOutcome outcome = controller.returnResource(resId, currentMember.getMemberId());
            if (!outcome.isSuccess()) {
                JOptionPane.showMessageDialog(this, outcome.getMessage(), "Return Error", JOptionPane.WARNING_MESSAGE);
            } else if (outcome.getFine() != null) {
                Fine f = outcome.getFine();
                JOptionPane.showMessageDialog(this,
                        String.format("Resource returned.%nOverdue by %d day(s).%nAssessed Fine: $%.2f (%s)",
                                f.getOverdueDays(), f.getAmount(), f.getFineId()),
                        "Return Processed with Overdue Fine", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Resource returned on time. No fine assessed.");
            }
        });
        actions.add(returnBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(returnTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // --- TAB 7: RECORDS ---

    private JPanel createRecordsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("Records & Ledger");
        title.setFont(ThemeConstants.SECTION_FONT);
        JLabel desc = new JLabel("Inspect all issued/returned transactions, reservation history, expired locks, overdue items, and fines.");
        desc.setFont(ThemeConstants.BODY_FONT);
        desc.setForeground(ThemeConstants.TEXT_MUTED);

        JPanel controls = new JPanel(new BorderLayout(10, 0));
        controls.setBackground(Color.WHITE);
        recordsSearchField = ThemeConstants.createSearchField("Search records by ID, user, or resource");
        attachDocListener(recordsSearchField, this::refreshRecordsTab);
        recordsFilterCombo = new JComboBox<>(new String[]{
                "All Transactions", "Issued Only", "Returned Only", "Overdue Resources",
                "Reservation History", "Expired Reservations", "Fine Records"
        });
        recordsFilterCombo.addActionListener(e -> refreshRecordsTab());
        controls.add(recordsSearchField, BorderLayout.CENTER);
        controls.add(recordsFilterCombo, BorderLayout.EAST);

        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(desc);
        top.add(Box.createVerticalStrut(10));
        top.add(controls);

        recordsModel = new DefaultTableModel(new String[]{"Record ID", "Type", "User", "Resource", "Dates / Details", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable recordsTable = new JTable(recordsModel);
        ThemeConstants.styleTable(recordsTable);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton payFineBtn = ThemeConstants.createActionButton("Mark Selected Fine Paid", ThemeConstants.ACTIVE_ORANGE, ThemeConstants.TEXT_DARK);
        payFineBtn.addActionListener(e -> {
            String id = getSelectedId(recordsTable, recordsModel);
            if (id != null && id.startsWith("FINE-")) {
                controller.markFinePaid(id);
            } else {
                JOptionPane.showMessageDialog(this, "Switch filter to 'Fine Records' and select a fine row.");
            }
        });
        actions.add(payFineBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(recordsTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // --- BOTTOM UTILITY BAR (Matching screenshot) ---

    private JPanel createBottomUtilityBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        bar.setBackground(ThemeConstants.CANVAS_BG);

        JButton clearBtn = ThemeConstants.createActionButton("Clear all data", ThemeConstants.MUTED_SLATE, Color.WHITE);
        JButton saveBtn = ThemeConstants.createActionButton("Save records to file", ThemeConstants.MUTED_SLATE, Color.WHITE);
        JButton openBtn = ThemeConstants.createActionButton("Open records file", ThemeConstants.MUTED_SLATE, Color.WHITE);

        clearBtn.addActionListener(e -> {
            int opt = JOptionPane.showConfirmDialog(this,
                    "Reset all library data to initial sample records?",
                    "Clear All Data", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                controller.resetAllData();
                JOptionPane.showMessageDialog(this, "All data reset to sample records.");
            }
        });

        saveBtn.addActionListener(e -> {
            try {
                Path report = controller.exportRecordsReport();
                JOptionPane.showMessageDialog(this, "Saved all data & exported report to:\n" + report.toAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        openBtn.addActionListener(e -> {
            try {
                controller.exportRecordsReport();
                if (!controller.openRecordsReport()) {
                    JOptionPane.showMessageDialog(this, "Data directory: " + controller.getDataDirectoryPath());
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening file: " + ex.getMessage());
            }
        });

        bar.add(clearBtn);
        bar.add(saveBtn);
        bar.add(openBtn);
        return bar;
    }

    // --- REFRESH LOGIC ---

    private void refreshAllTabs() {
        rebuildNavBar();
        refreshResourcesTab();
        refreshMembersTab();
        refreshUsersTab();
        refreshLockedTab();
        refreshIssueTab();
        refreshReturnTab();
        refreshRecordsTab();
    }

    private void refreshResourcesTab() {
        String selectedId = getSelectedId(resourcesTable, resourcesModel);
        String q = resourceSearchField.getText().trim().toLowerCase();
        resourcesModel.setRowCount(0);
        for (LibraryResource r : controller.getAllResources()) {
            if (q.isEmpty() || r.getResourceId().toLowerCase().contains(q) || r.getTitle().toLowerCase().contains(q)
                    || r.getAuthor().toLowerCase().contains(q) || r.getCategory().toLowerCase().contains(q)
                    || r.getStatus().getDisplayName().toLowerCase().contains(q)) {
                resourcesModel.addRow(new Object[]{
                        r.getResourceId(), r.getResourceType().getLabel(), r.getTitle(),
                        r.getAuthor(), r.getPublicationYear(), r.getCategory(), r.getStatus().getDisplayName()
                });
            }
        }
        restoreSelection(resourcesTable, resourcesModel, selectedId);
    }

    private void refreshMembersTab() {
        String selectedId = getSelectedId(membersTable, membersModel);
        String q = memberSearchField.getText().trim().toLowerCase();
        membersModel.setRowCount(0);
        for (LibraryMember m : controller.getAllMembers()) {
            if (q.isEmpty() || m.getMemberId().toLowerCase().contains(q) || m.getName().toLowerCase().contains(q)) {
                membersModel.addRow(new Object[]{
                        m.getMemberId(), m.getName(), m.getItemsIssued(), m.getItemsReturned(), m.getRole() + " (" + m.getShift() + ")"
                });
            }
        }
        restoreSelection(membersTable, membersModel, selectedId);
    }

    private void refreshUsersTab() {
        String selectedId = getSelectedId(usersTable, usersModel);
        String q = userSearchField.getText().trim().toLowerCase();
        usersModel.setRowCount(0);
        List<Reservation> activeRes = controller.getActiveReservations();
        List<Transaction> txs = controller.getAllTransactions();
        for (User u : controller.getAllUsers()) {
            if (q.isEmpty() || u.getUserId().toLowerCase().contains(q) || u.getName().toLowerCase().contains(q)
                    || u.getEmail().toLowerCase().contains(q)) {
                long locks = activeRes.stream().filter(r -> r.getUserId().equals(u.getUserId())).count();
                long issued = txs.stream().filter(t -> t.getUserId().equals(u.getUserId()) && t.getStatus() == Transaction.Status.ISSUED).count();
                long returned = txs.stream().filter(t -> t.getUserId().equals(u.getUserId()) && t.getStatus() == Transaction.Status.RETURNED).count();
                usersModel.addRow(new Object[]{u.getUserId(), u.getName(), u.getContactInfo(), locks, issued, returned});
            }
        }
        restoreSelection(usersTable, usersModel, selectedId);
    }

    private void refreshLockedTab() {
        String selectedId = getSelectedId(lockedTable, lockedModel);
        String q = lockedSearchField.getText().trim().toLowerCase();
        long now = System.currentTimeMillis();
        lockedModel.setRowCount(0);
        for (Reservation r : controller.getAllReservations()) {
            if (q.isEmpty() || r.getRequestId().toLowerCase().contains(q) || r.getUserId().toLowerCase().contains(q)
                    || r.getUserName().toLowerCase().contains(q) || r.getResourceTitle().toLowerCase().contains(q)) {
                lockedModel.addRow(new Object[]{
                        r.getRequestId(), r.getUserId(), r.getUserName(), r.getResourceId(),
                        r.getResourceTitle(), r.getFormattedCreatedAt(),
                        r.getStatus() == Reservation.Status.ACTIVE ? r.getFormattedRemainingTime(now) : "-",
                        r.getStatus().getLabel()
                });
            }
        }
        restoreSelection(lockedTable, lockedModel, selectedId);
    }

    private void refreshIssueTab() {
        if (issueUserCombo == null || issueResourceCombo == null) return;
        Object prevUser = issueUserCombo.getSelectedItem();
        Object prevRes = issueResourceCombo.getSelectedItem();

        issueUserCombo.removeAllItems();
        for (User u : controller.getAllUsers()) {
            issueUserCombo.addItem(u.getUserId() + " - " + u.getName());
        }
        issueResourceCombo.removeAllItems();
        for (LibraryResource r : controller.getAllResources()) {
            if (r.getStatus() != ResourceStatus.ISSUED) {
                issueResourceCombo.addItem(r.getResourceId() + " - " + r.getTitle() + " [" + r.getStatus().getDisplayName() + "]");
            }
        }
        if (prevUser != null) issueUserCombo.setSelectedItem(prevUser);
        if (prevRes != null) issueResourceCombo.setSelectedItem(prevRes);
        updateIssueEligibilityHint();
    }

    private void updateIssueEligibilityHint() {
        String userSel = (String) issueUserCombo.getSelectedItem();
        String resSel = (String) issueResourceCombo.getSelectedItem();
        if (userSel == null || resSel == null) {
            issueCheckLabel.setText("No eligible resources available to issue.");
            return;
        }
        String userId = userSel.split(" - ")[0].trim();
        String resId = resSel.split(" - ")[0].trim();
        Optional<LibraryResource> resOpt = controller.getAllResources().stream().filter(r -> r.getResourceId().equals(resId)).findFirst();
        if (resOpt.isEmpty()) return;
        LibraryResource r = resOpt.get();
        if (r.getStatus() == ResourceStatus.AVAILABLE) {
            issueCheckLabel.setText("Eligible: Resource is AVAILABLE. Loan period: " + r.getLoanPeriodDays() + " days.");
        } else if (r.getStatus() == ResourceStatus.LOCKED) {
            Optional<Reservation> active = controller.getActiveReservations().stream()
                    .filter(req -> req.getResourceId().equals(resId)).findFirst();
            if (active.isPresent() && active.get().getUserId().equals(userId)) {
                issueCheckLabel.setText("Eligible: Reserved by this user (" + active.get().getRequestId() + ").");
            } else {
                issueCheckLabel.setText("Blocked: Locked by another user.");
            }
        }
    }

    private void refreshReturnTab() {
        String selectedId = getSelectedId(returnTable, returnModel);
        String q = returnSearchField.getText().trim().toLowerCase();
        long now = System.currentTimeMillis();
        returnModel.setRowCount(0);
        for (Transaction tx : controller.getAllTransactions()) {
            if (tx.getStatus() == Transaction.Status.ISSUED) {
                if (q.isEmpty() || tx.getResourceId().toLowerCase().contains(q)
                        || tx.getResourceTitle().toLowerCase().contains(q)
                        || tx.getUserName().toLowerCase().contains(q)) {
                    returnModel.addRow(new Object[]{
                            tx.getResourceId(), tx.getResourceTitle(), tx.getTransactionId(),
                            tx.getUserName() + " (" + tx.getUserId() + ")",
                            tx.getFormattedIssueDate(), tx.getFormattedDueDate(),
                            tx.getOverdueDays(now)
                    });
                }
            }
        }
        restoreSelection(returnTable, returnModel, selectedId);
    }

    private void refreshRecordsTab() {
        if (recordsModel == null) return;
        String filter = (String) recordsFilterCombo.getSelectedItem();
        String q = recordsSearchField.getText().trim().toLowerCase();
        long now = System.currentTimeMillis();
        recordsModel.setRowCount(0);

        if ("Reservation History".equals(filter) || "Expired Reservations".equals(filter)) {
            for (Reservation r : controller.getAllReservations()) {
                if ("Expired Reservations".equals(filter) && r.getStatus() != Reservation.Status.EXPIRED) continue;
                String text = (r.getRequestId() + " " + r.getUserName() + " " + r.getResourceTitle()).toLowerCase();
                if (!q.isEmpty() && !text.contains(q)) continue;
                recordsModel.addRow(new Object[]{
                        r.getRequestId(), "Reservation", r.getUserName() + " (" + r.getUserId() + ")",
                        r.getResourceTitle() + " (" + r.getResourceId() + ")",
                        "Created: " + r.getFormattedCreatedAt(), r.getStatus().getLabel()
                });
            }
        } else if ("Fine Records".equals(filter)) {
            for (Fine f : controller.getAllFines()) {
                String text = (f.getFineId() + " " + f.getUserName() + " " + f.getResourceTitle()).toLowerCase();
                if (!q.isEmpty() && !text.contains(q)) continue;
                recordsModel.addRow(new Object[]{
                        f.getFineId(), "Fine", f.getUserName() + " (" + f.getUserId() + ")",
                        f.getResourceTitle(),
                        String.format("%d days x $%.2f = $%.2f", f.getOverdueDays(), f.getRatePerDay(), f.getAmount()),
                        f.isPaid() ? "Paid" : "Unpaid"
                });
            }
        } else {
            for (Transaction tx : controller.getAllTransactions()) {
                if ("Issued Only".equals(filter) && tx.getStatus() != Transaction.Status.ISSUED) continue;
                if ("Returned Only".equals(filter) && tx.getStatus() != Transaction.Status.RETURNED) continue;
                if ("Overdue Resources".equals(filter) && (tx.getStatus() != Transaction.Status.ISSUED || !tx.isOverdue(now))) continue;
                String text = (tx.getTransactionId() + " " + tx.getUserName() + " " + tx.getResourceTitle()).toLowerCase();
                if (!q.isEmpty() && !text.contains(q)) continue;
                recordsModel.addRow(new Object[]{
                        tx.getTransactionId(), "Transaction", tx.getUserName() + " (" + tx.getUserId() + ")",
                        tx.getResourceTitle() + " (" + tx.getResourceId() + ")",
                        "Issued: " + tx.getFormattedIssueDate() + " | Due: " + tx.getFormattedDueDate() + " | Returned: " + tx.getFormattedReturnDate(),
                        tx.isOverdue(now) && tx.getStatus() == Transaction.Status.ISSUED ? "OVERDUE" : tx.getStatus().getLabel()
                });
            }
        }
    }

    // --- DIALOGS ---

    private void showAddOrEditResourceDialog(LibraryResource existing) {
        JComboBox<ResourceType> typeBox = new JComboBox<>(ResourceType.values());
        if (existing != null) {
            typeBox.setSelectedItem(existing.getResourceType());
            typeBox.setEnabled(false);
        }
        JTextField titleField = new JTextField(existing != null ? existing.getTitle() : "");
        JTextField authorField = new JTextField(existing != null ? existing.getAuthor() : "");
        JTextField yearField = new JTextField(existing != null ? String.valueOf(existing.getPublicationYear()) : "2026");
        JTextField categoryField = new JTextField(existing != null ? existing.getCategory() : "Computer Science");

        JTextField extra1 = new JTextField();
        JTextField extra2 = new JTextField();
        JTextField extra3 = new JTextField();
        JTextField extra4 = new JTextField();

        if (existing instanceof Book b) {
            extra1.setText(b.getIsbn());
            extra2.setText(b.getPublisher());
            extra3.setText(String.valueOf(b.getPageCount()));
        } else if (existing instanceof Journal j) {
            extra1.setText(j.getIssn());
            extra2.setText(String.valueOf(j.getVolume()));
            extra3.setText(String.valueOf(j.getIssueNumber()));
            extra4.setText(j.getFieldOfStudy());
        } else if (existing instanceof Magazine m) {
            extra1.setText(m.getIssueMonth());
            extra2.setText(m.getFrequency());
            extra3.setText(m.getEditor());
        }

        Object[] form = {
                "Resource Type:", typeBox,
                "Title:", titleField,
                "Author / Publisher:", authorField,
                "Publication Year:", yearField,
                "Category:", categoryField,
                "Book ISBN / Journal ISSN / Magazine Month:", extra1,
                "Book Publisher / Journal Volume / Mag Frequency:", extra2,
                "Book Pages / Journal Issue # / Mag Editor:", extra3,
                "Journal Field of Study (Journals only):", extra4
        };

        int opt = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Resource" : "Edit Resource", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            ResourceType type = (ResourceType) typeBox.getSelectedItem();
            String id = existing != null ? existing.getResourceId() : controller.generateNextResourceId(type);
            ResourceStatus status = existing != null ? existing.getStatus() : ResourceStatus.AVAILABLE;
            int year = Integer.parseInt(yearField.getText().trim());

            LibraryResource saved = switch (type) {
                case BOOK -> new Book(id, titleField.getText().trim(), authorField.getText().trim(), year,
                        categoryField.getText().trim(), status, extra1.getText().trim(), extra2.getText().trim(),
                        parseIntOr(extra3.getText(), 250));
                case JOURNAL -> new Journal(id, titleField.getText().trim(), authorField.getText().trim(), year,
                        categoryField.getText().trim(), status, extra1.getText().trim(),
                        parseIntOr(extra2.getText(), 1), parseIntOr(extra3.getText(), 1), extra4.getText().trim());
                case MAGAZINE -> new Magazine(id, titleField.getText().trim(), authorField.getText().trim(), year,
                        categoryField.getText().trim(), status, extra1.getText().trim(), extra2.getText().trim(),
                        extra3.getText().trim());
            };
            controller.saveResource(saved);
        }
    }

    private void showMemberDetailsDialog(String memberId) {
        LibraryMember m = controller.getAllMembers().stream().filter(x -> x.getMemberId().equals(memberId)).findFirst().orElse(null);
        if (m == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("Member ID : ").append(m.getMemberId()).append("\n");
        sb.append("Name      : ").append(m.getName()).append("\n");
        sb.append("Role      : ").append(m.getRole()).append("\n");
        sb.append("Shift     : ").append(m.getShift()).append("\n");
        sb.append("Issued    : ").append(m.getItemsIssued()).append("\n");
        sb.append("Returned  : ").append(m.getItemsReturned()).append("\n\n");
        sb.append("--- Shift Circulation History ---\n");
        for (Transaction tx : controller.getAllTransactions()) {
            if (tx.getMemberId().equals(memberId)) {
                sb.append(String.format("%s | %s (%s) -> %s | Issued: %s | Return: %s | %s%n",
                        tx.getTransactionId(), tx.getResourceTitle(), tx.getResourceId(),
                        tx.getUserName(), tx.getFormattedIssueDate(), tx.getFormattedReturnDate(), tx.getStatus().getLabel()));
            }
        }
        JTextArea area = new JTextArea(sb.toString(), 16, 62);
        area.setEditable(false);
        area.setFont(ThemeConstants.MONO_FONT);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Library Member Info: " + m.getName(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void showUserDetailsDialog(String userId) {
        User u = controller.getAllUsers().stream().filter(x -> x.getUserId().equals(userId)).findFirst().orElse(null);
        if (u == null) return;
        long now = System.currentTimeMillis();
        StringBuilder sb = new StringBuilder();
        sb.append("User ID : ").append(u.getUserId()).append("\n");
        sb.append("Name    : ").append(u.getName()).append("\n");
        sb.append("Contact : ").append(u.getContactInfo()).append("\n\n");
        sb.append("--- Currently Locked Resources ---\n");
        for (Reservation r : controller.getActiveReservations()) {
            if (r.getUserId().equals(userId)) {
                sb.append(String.format("%s | %s (%s) | Remaining: %s%n",
                        r.getRequestId(), r.getResourceTitle(), r.getResourceId(), r.getFormattedRemainingTime(now)));
            }
        }
        sb.append("\n--- Borrowing History ---\n");
        for (Transaction tx : controller.getAllTransactions()) {
            if (tx.getUserId().equals(userId)) {
                sb.append(String.format("%s | %s | Issued: %s | Due: %s | Returned: %s | %s%n",
                        tx.getTransactionId(), tx.getResourceTitle(), tx.getFormattedIssueDate(),
                        tx.getFormattedDueDate(), tx.getFormattedReturnDate(), tx.getStatus().getLabel()));
            }
        }
        JTextArea area = new JTextArea(sb.toString(), 16, 62);
        area.setEditable(false);
        area.setFont(ThemeConstants.MONO_FONT);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "User Info: " + u.getName(), JOptionPane.INFORMATION_MESSAGE);
    }

    // --- HELPERS ---

    private void attachDocListener(JTextField field, Runnable callback) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { callback.run(); }
            public void removeUpdate(DocumentEvent e) { callback.run(); }
            public void changedUpdate(DocumentEvent e) { callback.run(); }
        });
    }

    private String getSelectedId(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        return row >= 0 ? (String) model.getValueAt(row, 0) : null;
    }

    private void restoreSelection(JTable table, DefaultTableModel model, String id) {
        if (id == null) return;
        for (int i = 0; i < model.getRowCount(); i++) {
            if (id.equals(model.getValueAt(i, 0))) {
                table.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private int parseIntOr(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
