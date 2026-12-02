package view;

import controller.LibraryController;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Simplified User Dashboard with navigation:
 * Resources | Search | My Reservations | My History | My Profile | Log Out
 */
public class UserDashboardFrame extends JFrame {
    private final LibraryController controller;
    private final User currentUser;
    private final Runnable refreshListener;

    private String activeTab = "RESOURCES";
    private JPanel navPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Resources & Search tables
    private DefaultTableModel resourcesModel;
    private JTable resourcesTable;
    private JTextField searchBar;
    private JComboBox<String> categoryFilter;

    // My Reservations table
    private DefaultTableModel reservationsModel;
    private JTable reservationsTable;

    // My History table
    private DefaultTableModel historyModel;

    // Profile panel
    private JTextArea profileSummaryArea;

    public UserDashboardFrame(LibraryController controller, User currentUser) {
        this.controller = controller;
        this.currentUser = currentUser;

        setTitle("Digital Library Management System - User Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 740);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ThemeConstants.CANVAS_BG);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(ThemeConstants.CANVAS_BG);
        body.setBorder(new EmptyBorder(16, 24, 24, 24));

        navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        navPanel.setBackground(ThemeConstants.CANVAS_BG);
        rebuildNavButtons();

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.BORDER_SUBTLE),
                new EmptyBorder(20, 24, 20, 24)
        ));

        contentPanel.add(createResourcesPanel(), "RESOURCES");
        contentPanel.add(createMyReservationsPanel(), "RESERVATIONS");
        contentPanel.add(createMyHistoryPanel(), "HISTORY");
        contentPanel.add(createMyProfilePanel(), "PROFILE");

        body.add(navPanel, BorderLayout.NORTH);
        body.add(contentPanel, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        refreshListener = () -> SwingUtilities.invokeLater(this::refreshAllViews);
        controller.addRefreshListener(refreshListener);
        refreshAllViews();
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

        JPanel userRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        userRow.setBackground(ThemeConstants.HEADER_BLUE);
        JLabel logged = new JLabel("Logged in as User: " + currentUser.getName() + " (" + currentUser.getUserId() + ")");
        logged.setFont(ThemeConstants.BODY_FONT);
        logged.setForeground(Color.WHITE);

        JButton logoutBtn = ThemeConstants.createActionButton("Log out", ThemeConstants.HEADER_LOGOUT_BG, Color.WHITE);
        logoutBtn.addActionListener(e -> logout());
        userRow.add(logged);
        userRow.add(logoutBtn);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(10));
        header.add(userRow);
        return header;
    }

    private void rebuildNavButtons() {
        navPanel.removeAll();
        long activeCount = controller.getActiveReservations().stream()
                .filter(r -> r.getUserId().equals(currentUser.getUserId()))
                .count();

        addNavBtn("Resources", "RESOURCES", () -> switchTab("RESOURCES", "RESOURCES", false));
        addNavBtn("Search", "SEARCH", () -> switchTab("SEARCH", "RESOURCES", true));
        addNavBtn("My Reservations (" + activeCount + ")", "RESERVATIONS", () -> switchTab("RESERVATIONS", "RESERVATIONS", false));
        addNavBtn("My History", "HISTORY", () -> switchTab("HISTORY", "HISTORY", false));
        addNavBtn("My Profile", "PROFILE", () -> switchTab("PROFILE", "PROFILE", false));

        navPanel.revalidate();
        navPanel.repaint();
    }

    private void addNavBtn(String label, String key, Runnable onClick) {
        JButton btn = ThemeConstants.createNavButton(label, activeTab.equals(key));
        btn.addActionListener(e -> onClick.run());
        navPanel.add(btn);
    }

    private void switchTab(String navKey, String cardName, boolean focusSearch) {
        activeTab = navKey;
        rebuildNavButtons();
        cardLayout.show(contentPanel, cardName);
        if (focusSearch && searchBar != null) {
            searchBar.requestFocusInWindow();
        }
        refreshAllViews();
    }

    private void logout() {
        dispose();
        new LoginFrame(controller).setVisible(true);
    }

    private JPanel createResourcesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setBackground(Color.WHITE);

        JLabel title = new JLabel("Browse & Reserve Resources");
        title.setFont(ThemeConstants.SECTION_FONT);
        JLabel desc = new JLabel("Browse available books, journals, and magazines. Lock an available resource for 60 minutes while you collect it.");
        desc.setFont(ThemeConstants.BODY_FONT);
        desc.setForeground(ThemeConstants.TEXT_MUTED);

        JPanel filterRow = new JPanel(new BorderLayout(10, 0));
        filterRow.setBackground(Color.WHITE);
        searchBar = ThemeConstants.createSearchField("Search by resource ID, title, author, or category");
        searchBar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshResourcesTable(); }
            public void removeUpdate(DocumentEvent e) { refreshResourcesTable(); }
            public void changedUpdate(DocumentEvent e) { refreshResourcesTable(); }
        });

        categoryFilter = new JComboBox<>(new String[]{"All Types", "Book", "Journal", "Magazine"});
        categoryFilter.setFont(ThemeConstants.BODY_FONT);
        categoryFilter.addActionListener(e -> refreshResourcesTable());

        filterRow.add(searchBar, BorderLayout.CENTER);
        filterRow.add(categoryFilter, BorderLayout.EAST);

        JPanel headerBox = new JPanel();
        headerBox.setLayout(new BoxLayout(headerBox, BoxLayout.Y_AXIS));
        headerBox.setBackground(Color.WHITE);
        headerBox.add(title);
        headerBox.add(Box.createVerticalStrut(4));
        headerBox.add(desc);
        headerBox.add(Box.createVerticalStrut(10));
        headerBox.add(filterRow);
        top.add(headerBox, BorderLayout.CENTER);

        resourcesModel = new DefaultTableModel(new String[]{"ID", "Type", "Title", "Author", "Category", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        resourcesTable = new JTable(resourcesModel);
        ThemeConstants.styleTable(resourcesTable);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton viewBtn = ThemeConstants.createActionButton("View Details", ThemeConstants.NAV_BLUE, Color.WHITE);
        JButton lockBtn = ThemeConstants.createActionButton("Lock Resource (1 Hour)", ThemeConstants.ACTIVE_ORANGE, ThemeConstants.TEXT_DARK);

        viewBtn.addActionListener(e -> {
            int row = resourcesTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a resource row first.");
                return;
            }
            String id = (String) resourcesModel.getValueAt(row, 0);
            controller.getAllResources().stream()
                    .filter(r -> r.getResourceId().equals(id))
                    .findFirst()
                    .ifPresent(r -> JOptionPane.showMessageDialog(this, r.displayResourceInfo(), r.getTitle(), JOptionPane.INFORMATION_MESSAGE));
        });

        lockBtn.addActionListener(e -> {
            int row = resourcesTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a resource row to reserve.");
                return;
            }
            String id = (String) resourcesModel.getValueAt(row, 0);
            String err = controller.lockResource(currentUser.getUserId(), id);
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Cannot Lock Resource", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Resource " + id + " locked for 60 minutes! View countdown in My Reservations.");
            }
        });

        actions.add(viewBtn);
        actions.add(lockBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(resourcesTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createMyReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        JLabel title = new JLabel("My Reservations (60-Minute Lock Countdown)");
        title.setFont(ThemeConstants.SECTION_FONT);
        JLabel desc = new JLabel("Active reservations expire automatically after 60 minutes based on real system timestamps.");
        desc.setFont(ThemeConstants.BODY_FONT);
        desc.setForeground(ThemeConstants.TEXT_MUTED);
        top.add(title);
        top.add(Box.createVerticalStrut(4));
        top.add(desc);

        reservationsModel = new DefaultTableModel(
                new String[]{"Request ID", "Resource ID", "Title", "Reserved At", "Time Remaining", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        reservationsTable = new JTable(reservationsModel);
        ThemeConstants.styleTable(reservationsTable);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton cancelBtn = ThemeConstants.createActionButton("Cancel Reservation", ThemeConstants.DANGER_RED, Color.WHITE);
        cancelBtn.addActionListener(e -> {
            int row = reservationsTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an active reservation to cancel.");
                return;
            }
            String reqId = (String) reservationsModel.getValueAt(row, 0);
            String err = controller.cancelReservation(reqId, currentUser.getUserId());
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Action Failed", JOptionPane.WARNING_MESSAGE);
            }
        });
        actions.add(cancelBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(reservationsTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createMyHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("My Borrowing History");
        title.setFont(ThemeConstants.SECTION_FONT);

        historyModel = new DefaultTableModel(
                new String[]{"Tx ID", "Resource ID", "Title", "Issue Date", "Due Date", "Return Date", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(historyModel);
        ThemeConstants.styleTable(table);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMyProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("My Profile");
        title.setFont(ThemeConstants.SECTION_FONT);

        profileSummaryArea = new JTextArea();
        profileSummaryArea.setEditable(false);
        profileSummaryArea.setFont(ThemeConstants.MONO_FONT);
        profileSummaryArea.setBackground(new Color(248, 250, 252));
        profileSummaryArea.setBorder(new EmptyBorder(16, 16, 16, 16));

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(profileSummaryArea), BorderLayout.CENTER);
        return panel;
    }

    private void refreshAllViews() {
        rebuildNavButtons();
        refreshResourcesTable();
        refreshReservationsTable();
        refreshHistoryTable();
        refreshProfileArea();
    }

    private void refreshResourcesTable() {
        if (resourcesModel == null) return;
        int selected = resourcesTable.getSelectedRow();
        String selectedId = selected >= 0 ? (String) resourcesModel.getValueAt(selected, 0) : null;

        String q = searchBar.getText().trim().toLowerCase();
        String typeFilter = (String) categoryFilter.getSelectedItem();

        resourcesModel.setRowCount(0);
        for (LibraryResource r : controller.getAllResources()) {
            boolean matchesType = "All Types".equals(typeFilter) || r.getResourceType().getLabel().equalsIgnoreCase(typeFilter);
            boolean matchesQuery = q.isEmpty()
                    || r.getResourceId().toLowerCase().contains(q)
                    || r.getTitle().toLowerCase().contains(q)
                    || r.getAuthor().toLowerCase().contains(q)
                    || r.getCategory().toLowerCase().contains(q);
            if (matchesType && matchesQuery) {
                resourcesModel.addRow(new Object[]{
                        r.getResourceId(),
                        r.getResourceType().getLabel(),
                        r.getTitle(),
                        r.getAuthor(),
                        r.getCategory(),
                        r.getStatus().getDisplayName()
                });
            }
        }
        restoreSelection(resourcesTable, resourcesModel, selectedId);
    }

    private void refreshReservationsTable() {
        if (reservationsModel == null) return;
        int selected = reservationsTable.getSelectedRow();
        String selectedId = selected >= 0 ? (String) reservationsModel.getValueAt(selected, 0) : null;

        long now = System.currentTimeMillis();
        reservationsModel.setRowCount(0);
        for (Reservation res : controller.getAllReservations()) {
            if (res.getUserId().equals(currentUser.getUserId())) {
                reservationsModel.addRow(new Object[]{
                        res.getRequestId(),
                        res.getResourceId(),
                        res.getResourceTitle(),
                        res.getFormattedCreatedAt(),
                        res.getStatus() == Reservation.Status.ACTIVE ? res.getFormattedRemainingTime(now) : "-",
                        res.getStatus().getLabel()
                });
            }
        }
        restoreSelection(reservationsTable, reservationsModel, selectedId);
    }

    private void refreshHistoryTable() {
        if (historyModel == null) return;
        historyModel.setRowCount(0);
        for (Transaction tx : controller.getAllTransactions()) {
            if (tx.getUserId().equals(currentUser.getUserId())) {
                historyModel.addRow(new Object[]{
                        tx.getTransactionId(),
                        tx.getResourceId(),
                        tx.getResourceTitle(),
                        tx.getFormattedIssueDate(),
                        tx.getFormattedDueDate(),
                        tx.getFormattedReturnDate(),
                        tx.getStatus().getLabel()
                });
            }
        }
    }

    private void refreshProfileArea() {
        if (profileSummaryArea == null) return;
        List<Reservation> activeLocks = controller.getActiveReservations().stream()
                .filter(r -> r.getUserId().equals(currentUser.getUserId())).toList();
        List<Transaction> userTxs = controller.getAllTransactions().stream()
                .filter(t -> t.getUserId().equals(currentUser.getUserId())).toList();
        long issuedCount = userTxs.stream().filter(t -> t.getStatus() == Transaction.Status.ISSUED).count();
        long returnedCount = userTxs.stream().filter(t -> t.getStatus() == Transaction.Status.RETURNED).count();

        StringBuilder sb = new StringBuilder();
        sb.append("User ID   : ").append(currentUser.getUserId()).append("\n");
        sb.append("Full Name : ").append(currentUser.getName()).append("\n");
        sb.append("Email     : ").append(currentUser.getEmail()).append("\n");
        sb.append("Phone     : ").append(currentUser.getPhone()).append("\n\n");
        sb.append("Active Reservations : ").append(activeLocks.size()).append("\n");
        sb.append("Currently Issued    : ").append(issuedCount).append("\n");
        sb.append("Returned Resources  : ").append(returnedCount).append("\n\n");
        if (!activeLocks.isEmpty()) {
            sb.append("Currently Locked Items:\n");
            long now = System.currentTimeMillis();
            for (Reservation r : activeLocks) {
                sb.append("  - ").append(r.getResourceId()).append(" | ").append(r.getResourceTitle())
                        .append(" (Remaining: ").append(r.getFormattedRemainingTime(now)).append(")\n");
            }
        }
        profileSummaryArea.setText(sb.toString());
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
}
