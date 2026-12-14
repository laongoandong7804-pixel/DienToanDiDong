package ui;

import dao.MessageDAO;
import dao.UserDAO;
import model.User;
import network.ChatServerSocket;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class HostServerFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();
    private final MessageDAO messageDAO = new MessageDAO();
    private ChatServerSocket serverSocket;

    private JTextField txtPort;
    private JButton btnStart, btnStop, btnOpenClient;
    private JLabel lblStatus, lblStats;
    private JLabel lblUserCount, lblMessageCount, lblSocketCount, lblPageTitle;
    private JTextArea txtLog;
    private CardLayout pageLayout;
    private JPanel pages;
    private JButton btnOverviewNav, btnUsersNav;

    // CRUD Users
    private JTextField txtSearchUser, txtUsername, txtEmail, txtFullName;
    private JPasswordField txtPassword;
    private JComboBox<String> cbStatus;
    private DefaultTableModel userTableModel;
    private JTable tblUsers;
    private int selectedUserId = -1;

    public HostServerFrame() {
        UITheme.applyNimbus();
        setTitle("HOST SERVER CONSOLE - HỆ THỐNG CHAT ONLINE (MySQL + Socket)");
        setSize(1240, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
        refreshUsers("");
        refreshStats();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_LIGHT);

        JPanel app = new JPanel(new BorderLayout());
        app.add(buildNavigation(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(UITheme.BG_LIGHT);
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_GRAY),
                new EmptyBorder(16, 26, 16, 24)
        ));
        lblPageTitle = new JLabel("Tổng quan hệ thống");
        lblPageTitle.setFont(UITheme.FONT_SUBTITLE);
        lblPageTitle.setForeground(UITheme.TEXT_DARK);
        lblStats = new JLabel("MOBILE CHAT  /  ADMIN");
        lblStats.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblStats.setForeground(UITheme.TEXT_MUTED);
        topBar.add(lblPageTitle, BorderLayout.WEST);
        topBar.add(lblStats, BorderLayout.EAST);
        workspace.add(topBar, BorderLayout.NORTH);

        pageLayout = new CardLayout();
        pages = new JPanel(pageLayout);
        pages.setBackground(UITheme.BG_LIGHT);
        pages.add(buildHostTab(), "overview");
        pages.add(buildUsersCrudTab(), "users");
        workspace.add(pages, BorderLayout.CENTER);
        app.add(workspace, BorderLayout.CENTER);
        add(app, BorderLayout.CENTER);
    }

    private JPanel buildNavigation() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setPreferredSize(new Dimension(220, 0));
        nav.setBackground(new Color(23, 31, 51));
        nav.setBorder(new EmptyBorder(22, 14, 16, 14));

        JPanel items = new JPanel();
        items.setLayout(new BoxLayout(items, BoxLayout.Y_AXIS));
        items.setOpaque(false);
        JLabel brand = new JLabel("  MOBILE CHAT");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 15));
        brand.setForeground(Color.WHITE);
        brand.setBorder(new EmptyBorder(4, 4, 30, 4));
        items.add(brand);
        JLabel section = new JLabel("ADMINISTRATION");
        section.setFont(new Font("Segoe UI", Font.BOLD, 10));
        section.setForeground(new Color(148, 163, 184));
        section.setBorder(new EmptyBorder(0, 8, 10, 0));
        items.add(section);

        btnOverviewNav = navigationButton("Tổng quan", true);
        btnUsersNav = navigationButton("Người dùng", false);
        items.add(btnOverviewNav);
        items.add(Box.createVerticalStrut(5));
        items.add(btnUsersNav);
        JLabel footer = new JLabel("<html><b>SERVER CONSOLE</b><br><br>Quản trị hệ thống chat</html>");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(148, 163, 184));
        footer.setBorder(new EmptyBorder(14, 8, 2, 8));

        nav.add(items, BorderLayout.NORTH);
        nav.add(footer, BorderLayout.SOUTH);
        btnOverviewNav.addActionListener(e -> showPage("overview"));
        btnUsersNav.addActionListener(e -> showPage("users"));
        return nav;
    }

    private JButton navigationButton(String text, boolean selected) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(UITheme.FONT_BOLD);
        button.setForeground(selected ? Color.WHITE : new Color(203, 213, 225));
        button.setBackground(selected ? new Color(55, 65, 91) : new Color(23, 31, 51));
        button.setBorder(new EmptyBorder(11, 12, 11, 8));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return button;
    }

    private void showPage(String page) {
        pageLayout.show(pages, page);
        boolean overview = "overview".equals(page);
        btnOverviewNav.setBackground(overview ? new Color(55, 65, 91) : new Color(23, 31, 51));
        btnOverviewNav.setForeground(overview ? Color.WHITE : new Color(203, 213, 225));
        btnUsersNav.setBackground(overview ? new Color(23, 31, 51) : new Color(55, 65, 91));
        btnUsersNav.setForeground(overview ? new Color(203, 213, 225) : Color.WHITE);
        lblPageTitle.setText(overview ? "Tổng quan hệ thống" : "Quản lý người dùng");
    }

    private JPanel buildHostTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel overview = new JPanel(new BorderLayout(0, 14));
        overview.setOpaque(false);
        JPanel intro = new JPanel();
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        intro.setOpaque(false);
        JLabel heading = new JLabel("Hệ thống đang hoạt động");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(UITheme.TEXT_DARK);
        JLabel description = new JLabel("Theo dõi dịch vụ chat và trạng thái kết nối theo thời gian thực.");
        description.setForeground(UITheme.TEXT_MUTED);
        intro.add(heading);
        intro.add(Box.createVerticalStrut(5));
        intro.add(description);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 12, 0));
        metrics.setOpaque(false);
        lblUserCount = new JLabel("0");
        lblMessageCount = new JLabel("0");
        lblSocketCount = new JLabel("0");
        metrics.add(metricCard("TÀI KHOẢN", lblUserCount, new Color(79, 70, 229)));
        metrics.add(metricCard("TIN NHẮN", lblMessageCount, new Color(14, 165, 233)));
        metrics.add(metricCard("KẾT NỐI TRỰC TUYẾN", lblSocketCount, new Color(22, 163, 74)));
        overview.add(intro, BorderLayout.NORTH);
        overview.add(metrics, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        controlPanel.add(new JLabel("Cổng Socket:"));
        txtPort = UITheme.createTextField("Port");
        txtPort.setText("9999");
        txtPort.setPreferredSize(new Dimension(90, 38));
        controlPanel.add(txtPort);

        btnStart = UITheme.createButton("Khởi động Host", UITheme.SUCCESS, Color.WHITE);
        btnStop = UITheme.createButton("Dừng Host", UITheme.DANGER, Color.WHITE);
        btnStop.setEnabled(false);
        btnOpenClient = UITheme.createButton("Mở giao diện Máy Người Dùng", UITheme.PRIMARY, Color.WHITE);

        lblStatus = new JLabel("Trạng thái: ĐANG TẮT");
        lblStatus.setFont(UITheme.FONT_BOLD);
        lblStatus.setForeground(UITheme.DANGER);

        controlPanel.add(btnStart);
        controlPanel.add(btnStop);
        controlPanel.add(btnOpenClient);
        controlPanel.add(lblStatus);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtLog.setBackground(new Color(17, 24, 39));
        txtLog.setForeground(new Color(134, 239, 172));
        txtLog.setBorder(new EmptyBorder(14, 14, 14, 14));

        JScrollPane scrollLog = new JScrollPane(txtLog);
        scrollLog.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_GRAY),
                BorderFactory.createTitledBorder("Nhật ký hoạt động")
        ));

        JPanel serverControls = new JPanel(new BorderLayout());
        serverControls.setBackground(Color.WHITE);
        serverControls.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_GRAY));
        serverControls.add(controlPanel, BorderLayout.CENTER);

        panel.add(overview, BorderLayout.NORTH);
        panel.add(scrollLog, BorderLayout.CENTER);
        panel.add(serverControls, BorderLayout.SOUTH);

        btnStart.addActionListener(e -> startServer());
        btnStop.addActionListener(e -> stopServer());
        btnOpenClient.addActionListener(e -> new LoginRegisterDialog(this).setVisible(true));

        return panel;
    }

    private JPanel metricCard(String title, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, accent),
                new EmptyBorder(14, 16, 14, 16)
        ));
        JLabel caption = new JLabel(title);
        caption.setFont(new Font("Segoe UI", Font.BOLD, 10));
        caption.setForeground(UITheme.TEXT_MUTED);
        value.setFont(new Font("Segoe UI", Font.BOLD, 26));
        value.setForeground(UITheme.TEXT_DARK);
        card.add(caption, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildUsersCrudTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel pageHeader = new JPanel(new BorderLayout(0, 12));
        pageHeader.setOpaque(false);
        JLabel heading = new JLabel("Người dùng");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(UITheme.TEXT_DARK);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(new EmptyBorder(12, 14, 12, 14));
        txtSearchUser = UITheme.createTextField("Nhập tên, username hoặc email...");
        txtSearchUser.setPreferredSize(new Dimension(310, 38));
        JButton btnSearch = UITheme.createButton("Tìm", UITheme.PRIMARY, Color.WHITE);
        JButton btnReset = UITheme.createButton("Xóa lọc", UITheme.SURFACE_ALT, UITheme.TEXT_DARK);
        searchBar.add(txtSearchUser);
        searchBar.add(btnSearch);
        searchBar.add(btnReset);
        pageHeader.add(heading, BorderLayout.NORTH);
        pageHeader.add(searchBar, BorderLayout.CENTER);

        // Table
        userTableModel = new DefaultTableModel(
                new String[]{"ID", "Username", "Họ tên", "Email", "Trạng thái", "Ngày tạo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblUsers = new JTable(userTableModel);
        UITheme.styleTable(tblUsers);

        // Form CRUD
        JPanel formPanel = new JPanel(new GridLayout(2, 5, 12, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(14, 16, 10, 16));

        txtUsername = UITheme.createTextField("Username");
        txtFullName = UITheme.createTextField("Họ và tên");
        txtEmail = UITheme.createTextField("Email");
        txtPassword = UITheme.createPasswordField("Mật khẩu khi thêm");
        cbStatus = new JComboBox<>(new String[]{"OFFLINE", "ONLINE", "BUSY"});
        cbStatus.setFont(UITheme.FONT_BODY);

        formPanel.add(new JLabel("Username:"));
        formPanel.add(new JLabel("Họ và tên:"));
        formPanel.add(new JLabel("Email:"));
        formPanel.add(new JLabel("Mật khẩu (khi thêm):"));
        formPanel.add(new JLabel("Trạng thái:"));

        formPanel.add(txtUsername);
        formPanel.add(txtFullName);
        formPanel.add(txtEmail);
        formPanel.add(txtPassword);
        formPanel.add(cbStatus);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actionPanel.setBackground(Color.WHITE);
        JButton btnAdd = UITheme.createButton("Thêm mới", UITheme.SUCCESS, Color.WHITE);
        JButton btnUpdate = UITheme.createButton("Cập nhật", UITheme.PRIMARY, Color.WHITE);
        JButton btnDelete = UITheme.createButton("Xóa", UITheme.DANGER, Color.WHITE);
        JButton btnClear = UITheme.createButton("Làm mới form", UITheme.BG_LIGHT, UITheme.TEXT_DARK);
        actionPanel.add(btnAdd);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnClear);

        JPanel bottomBox = new JPanel(new BorderLayout(6, 6));
        bottomBox.setBackground(Color.WHITE);
        bottomBox.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_GRAY));
        bottomBox.add(formPanel, BorderLayout.CENTER);
        bottomBox.add(actionPanel, BorderLayout.SOUTH);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_GRAY),
                new EmptyBorder(8, 12, 8, 12)
        ));
        JScrollPane userScroll = new JScrollPane(tblUsers);
        userScroll.setBorder(null);
        tableCard.add(userScroll, BorderLayout.CENTER);

        panel.add(pageHeader, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(bottomBox, BorderLayout.SOUTH);

        tblUsers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblUsers.getSelectedRow() >= 0) {
                int row = tblUsers.getSelectedRow();
                selectedUserId = Integer.parseInt(userTableModel.getValueAt(row, 0).toString());
                txtUsername.setText(userTableModel.getValueAt(row, 1).toString());
                txtFullName.setText(userTableModel.getValueAt(row, 2).toString());
                txtEmail.setText(userTableModel.getValueAt(row, 3).toString());
                cbStatus.setSelectedItem(userTableModel.getValueAt(row, 4).toString());
            }
        });

        btnSearch.addActionListener(e -> refreshUsers(txtSearchUser.getText()));
        btnReset.addActionListener(e -> {
            txtSearchUser.setText("");
            refreshUsers("");
        });
        btnAdd.addActionListener(e -> addUserAction());
        btnUpdate.addActionListener(e -> updateUserAction());
        btnDelete.addActionListener(e -> deleteUserAction());
        btnClear.addActionListener(e -> clearForm());

        return panel;
    }

    private void startServer() {
        int port;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Cổng Socket không hợp lệ!");
            return;
        }
        serverSocket = new ChatServerSocket(port, this::appendLog);
        serverSocket.start();
        btnStart.setEnabled(false);
        btnStop.setEnabled(true);
        txtPort.setEnabled(false);
        lblStatus.setText("Trạng thái: ĐANG CHẠY (" + port + ")");
        lblStatus.setForeground(UITheme.SUCCESS);
        refreshStats();
    }

    private void stopServer() {
        if (serverSocket != null) {
            serverSocket.stop();
        }
        btnStart.setEnabled(true);
        btnStop.setEnabled(false);
        txtPort.setEnabled(true);
        lblStatus.setText("Trạng thái: ĐANG TẮT");
        lblStatus.setForeground(UITheme.DANGER);
        refreshStats();
    }

    private void appendLog(String msg) {
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        SwingUtilities.invokeLater(() -> {
            txtLog.append("[" + time + "] " + msg + "\n");
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
            refreshStats();
        });
    }

    private void refreshUsers(String keyword) {
        userTableModel.setRowCount(0);
        List<User> list = userDAO.searchUsers(keyword);
        for (User u : list) {
            userTableModel.addRow(new Object[]{
                u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getStatus(), u.getCreatedAt()
            });
        }
        refreshStats();
    }

    private void addUserAction() {
        String uname = txtUsername.getText().trim();
        String fname = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        if (uname.isEmpty() || fname.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Username, Họ tên, Email và Mật khẩu!");
            return;
        }
        User u = new User();
        u.setUsername(uname);
        u.setFullName(fname);
        u.setEmail(email);
        u.setStatus(cbStatus.getSelectedItem().toString());
        if (userDAO.insertUser(u, pass)) {
            JOptionPane.showMessageDialog(this, "Thêm người dùng thành công!");
            clearForm();
            refreshUsers(txtSearchUser.getText());
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại (có thể trùng username hoặc email)!");
        }
    }

    private void updateUserAction() {
        if (selectedUserId <= 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng trong bảng để cập nhật!");
            return;
        }
        User u = new User();
        u.setId(selectedUserId);
        u.setUsername(txtUsername.getText().trim());
        u.setFullName(txtFullName.getText().trim());
        u.setEmail(txtEmail.getText().trim());
        u.setStatus(cbStatus.getSelectedItem().toString());
        if (userDAO.updateUser(u)) {
            JOptionPane.showMessageDialog(this, "Cập nhật người dùng thành công!");
            refreshUsers(txtSearchUser.getText());
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
        }
    }

    private void deleteUserAction() {
        if (selectedUserId <= 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn người dùng cần xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Xóa người dùng #" + selectedUserId + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && userDAO.deleteUser(selectedUserId)) {
            JOptionPane.showMessageDialog(this, "Đã xóa người dùng!");
            clearForm();
            refreshUsers(txtSearchUser.getText());
        }
    }

    private void clearForm() {
        selectedUserId = -1;
        txtUsername.setText("");
        txtFullName.setText("");
        txtEmail.setText("");
        txtPassword.setText("");
        cbStatus.setSelectedIndex(0);
        tblUsers.clearSelection();
    }

    private void refreshStats() {
        int sockCount = (serverSocket != null) ? serverSocket.getConnectedCount() : 0;
        lblUserCount.setText(String.valueOf(userDAO.countUsers()));
        lblMessageCount.setText(String.valueOf(messageDAO.countMessages()));
        lblSocketCount.setText(String.valueOf(sockCount));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HostServerFrame().setVisible(true));
    }
}