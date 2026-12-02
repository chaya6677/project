package view;

import controller.LibraryController;
import model.LibraryMember;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Optional;

/**
 * Welcome screen offering separate login flows for Regular Users and Library Members (Staff),
 * plus account registration and instant sample credential fill buttons.
 */
public class LoginFrame extends JFrame {
    private final LibraryController controller;

    public LoginFrame(LibraryController controller) {
        this.controller = controller;
        setTitle("Digital Library Management System - Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 620);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ThemeConstants.CANVAS_BG);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createLoginBody(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setBackground(ThemeConstants.HEADER_BLUE);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Digital Library Management System");
        title.setFont(ThemeConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Built with OOP and MVC: Model, View, Controller");
        subtitle.setFont(ThemeConstants.SUBTITLE_FONT);
        subtitle.setForeground(new Color(219, 234, 254));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        return header;
    }

    private JPanel createLoginBody() {
        JPanel wrapper = new JPanel(new GridLayout(1, 2, 24, 0));
        wrapper.setBackground(ThemeConstants.CANVAS_BG);
        wrapper.setBorder(new EmptyBorder(32, 36, 32, 36));

        wrapper.add(createUserLoginCard());
        wrapper.add(createMemberLoginCard());
        return wrapper;
    }

    private JPanel createUserLoginCard() {
        JPanel card = createBaseCard("User Login", "Browse resources, inspect details, and reserve items for 60 minutes.");
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = defaultGbc();

        JTextField userField = new JTextField(18);
        JPasswordField passField = new JPasswordField(18);

        addFieldRow(form, gbc, 0, "User ID or Name:", userField);
        addFieldRow(form, gbc, 1, "Password:", passField);

        JButton loginBtn = ThemeConstants.createActionButton("Log In as User", ThemeConstants.NAV_BLUE, Color.WHITE);
        JButton demoBtn = ThemeConstants.createActionButton("Use Demo (U101)", ThemeConstants.MUTED_SLATE, Color.WHITE);
        JButton registerBtn = ThemeConstants.createActionButton("Register New User", ThemeConstants.ACTIVE_ORANGE, ThemeConstants.TEXT_DARK);

        loginBtn.addActionListener(e -> {
            Optional<User> user = controller.loginUser(userField.getText(), new String(passField.getPassword()));
            if (user.isPresent()) {
                dispose();
                new UserDashboardFrame(controller, user.get()).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid user credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        demoBtn.addActionListener(e -> {
            userField.setText("U101");
            passField.setText("user123");
        });

        registerBtn.addActionListener(e -> showRegisterUserDialog(userField, passField));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnRow.setBackground(Color.WHITE);
        btnRow.add(loginBtn);
        btnRow.add(demoBtn);

        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        regRow.setBackground(Color.WHITE);
        regRow.add(registerBtn);

        JLabel hint = new JLabel("Sample: U101 / user123  or  U102 / user123");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setForeground(ThemeConstants.TEXT_MUTED);

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(Color.WHITE);
        footer.add(btnRow);
        footer.add(regRow);
        footer.add(Box.createVerticalStrut(10));
        footer.add(hint);

        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createMemberLoginCard() {
        JPanel card = createBaseCard("Library Member Login", "Manage resources, library members, locked requests, issues, returns, and records.");
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = defaultGbc();

        JTextField memberField = new JTextField(18);
        JPasswordField passField = new JPasswordField(18);

        addFieldRow(form, gbc, 0, "Member ID or Name:", memberField);
        addFieldRow(form, gbc, 1, "Password:", passField);

        JButton loginBtn = ThemeConstants.createActionButton("Log In as Staff", ThemeConstants.NAV_BLUE, Color.WHITE);
        JButton demoBtn = ThemeConstants.createActionButton("Use Demo (S1 chaya)", ThemeConstants.MUTED_SLATE, Color.WHITE);
        JButton registerBtn = ThemeConstants.createActionButton("Register Staff Member", ThemeConstants.ACTIVE_ORANGE, ThemeConstants.TEXT_DARK);

        loginBtn.addActionListener(e -> {
            Optional<LibraryMember> member = controller.loginMember(memberField.getText(), new String(passField.getPassword()));
            if (member.isPresent()) {
                dispose();
                new LibraryMemberDashboardFrame(controller, member.get()).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid library member credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        demoBtn.addActionListener(e -> {
            memberField.setText("S1");
            passField.setText("staff123");
        });

        registerBtn.addActionListener(e -> showRegisterMemberDialog(memberField, passField));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnRow.setBackground(Color.WHITE);
        btnRow.add(loginBtn);
        btnRow.add(demoBtn);

        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        regRow.setBackground(Color.WHITE);
        regRow.add(registerBtn);

        JLabel hint = new JLabel("Sample: S1 (chaya) / staff123  or  S2 (arjun) / staff123");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setForeground(ThemeConstants.TEXT_MUTED);

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(Color.WHITE);
        footer.add(btnRow);
        footer.add(regRow);
        footer.add(Box.createVerticalStrut(10));
        footer.add(hint);

        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createBaseCard(String title, String description) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.BORDER_SUBTLE),
                new EmptyBorder(24, 24, 24, 24)
        ));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);

        JLabel t = new JLabel(title);
        t.setFont(ThemeConstants.SECTION_FONT);
        t.setForeground(ThemeConstants.TEXT_DARK);

        JLabel d = new JLabel("<html><body style='width: 310px'>" + description + "</body></html>");
        d.setFont(ThemeConstants.BODY_FONT);
        d.setForeground(ThemeConstants.TEXT_MUTED);

        top.add(t);
        top.add(Box.createVerticalStrut(6));
        top.add(d);

        card.add(top, BorderLayout.NORTH);
        return card;
    }

    private GridBagConstraints defaultGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void addFieldRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(ThemeConstants.BOLD_BODY_FONT);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        field.setFont(ThemeConstants.BODY_FONT);
        panel.add(field, gbc);
    }

    private void showRegisterUserDialog(JTextField userField, JPasswordField passField) {
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();
        JPasswordField pw = new JPasswordField();

        Object[] fields = {
                "Full Name:", name,
                "Email:", email,
                "Phone:", phone,
                "Password:", pw
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Register New Library User", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            if (name.getText().isBlank() || pw.getPassword().length == 0) {
                JOptionPane.showMessageDialog(this, "Name and password are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            User created = controller.registerUser(name.getText(), email.getText(), phone.getText(), new String(pw.getPassword()));
            userField.setText(created.getUserId());
            passField.setText(created.getPassword());
            JOptionPane.showMessageDialog(this, "Registered! Your User ID is " + created.getUserId());
        }
    }

    private void showRegisterMemberDialog(JTextField memberField, JPasswordField passField) {
        JTextField name = new JTextField();
        JTextField role = new JTextField("Librarian");
        JTextField shift = new JTextField("Morning (08:00 - 16:00)");
        JPasswordField pw = new JPasswordField();

        Object[] fields = {
                "Member Name:", name,
                "Role:", role,
                "Shift:", shift,
                "Password:", pw
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Register New Library Member", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            if (name.getText().isBlank() || pw.getPassword().length == 0) {
                JOptionPane.showMessageDialog(this, "Name and password are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LibraryMember created = controller.registerMember(name.getText(), role.getText(), shift.getText(), new String(pw.getPassword()));
            memberField.setText(created.getMemberId());
            passField.setText(created.getPassword());
            JOptionPane.showMessageDialog(this, "Registered! Your Member ID is " + created.getMemberId());
        }
    }
}
