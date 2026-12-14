package ui;

import dao.ConversationDAO;
import dao.FriendshipDAO;
import dao.MessageDAO;
import dao.UserDAO;
import model.Conversation;
import model.Message;
import model.User;
import network.ChatClientSocket;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class ClientChatFrame extends JFrame {
    private final User currentUser;
    private final UserDAO userDAO = new UserDAO();
    private final FriendshipDAO friendshipDAO = new FriendshipDAO();
    private final ConversationDAO conversationDAO = new ConversationDAO();
    private final MessageDAO messageDAO = new MessageDAO();
    private final ChatClientSocket clientSocket;

    // Conversations list
    private DefaultListModel<Conversation> convListModel;
    private JList<Conversation> lstConversations;
    private JTextField txtSearchConv;
    private Conversation activeConversation;
    private CardLayout contentLayout;
    private JPanel contentCards;
    private JButton btnMessagesNav;
    private JButton btnFriendsNav;

    // Chat area
    private JLabel lblActiveTitle;
    private JLabel lblActiveAvatar;
    private JLabel lblPageCrumb;
    private JTextField txtSearchMsg;
    private JPanel chatBubbleContainer;
    private JScrollPane chatScroll;
    private JTextField txtMessageInput;
    private Message selectedMyMessage;

    // Friends CRUD table
    private DefaultTableModel friendTableModel;
    private JTable tblFriends;
    private JTextField txtSearchFriend;
    private JComboBox<User> cbAllUsers;

    public ClientChatFrame(User user, String host, int port) {
        this.currentUser = user;
        UITheme.applyNimbus();
        setTitle("CHAT ONLINE - " + user.getFullName() + " (@" + user.getUsername() + ")");
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        initUI();
        loadConversations("");
        loadFriendCombo();
        loadFriends("");

        this.clientSocket = new ChatClientSocket(host, port, this::onSocketEvent);
        boolean ok = this.clientSocket.connect();
        if (ok) {
            this.clientSocket.sendEvent("PRESENCE|" + currentUser.getId() + "|ONLINE");
        } else {
            JOptionPane.showMessageDialog(this, "Chưa kết nối được Host Socket (vẫn hoạt động chế độ CSDL trực tiếp).");
        }

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                userDAO.updateStatus(currentUser.getId(), "OFFLINE");
                if (clientSocket != null) clientSocket.disconnect();
                dispose();
            }
        });
    }

    private void initUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_LIGHT);

        JPanel app = new JPanel(new BorderLayout());
        app.setBackground(UITheme.BG_LIGHT);
        app.add(buildNavigation(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(UITheme.BG_LIGHT);
        workspace.add(buildTopBar(), BorderLayout.NORTH);

        contentLayout = new CardLayout();
        contentCards = new JPanel(contentLayout);
        contentCards.setBackground(UITheme.BG_LIGHT);
        contentCards.add(buildChatTab(), "messages");
        contentCards.add(buildFriendsTab(), "friends");
        workspace.add(contentCards, BorderLayout.CENTER);

        app.add(workspace, BorderLayout.CENTER);
        add(app, BorderLayout.CENTER);
    }

    private JPanel buildNavigation() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setPreferredSize(new Dimension(218, 0));
        nav.setBackground(new Color(23, 31, 51));
        nav.setBorder(new EmptyBorder(22, 14, 16, 14));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JLabel brand = new JLabel("  MESSENGER");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brand.setForeground(Color.WHITE);
        brand.setBorder(new EmptyBorder(4, 4, 28, 4));
        top.add(brand);

        JLabel section = new JLabel("WORKSPACE");
        section.setFont(new Font("Segoe UI", Font.BOLD, 10));
        section.setForeground(new Color(148, 163, 184));
        section.setBorder(new EmptyBorder(0, 8, 9, 0));
        top.add(section);

        btnMessagesNav = navigationButton("Tin nhắn", true);
        btnFriendsNav = navigationButton("Danh bạ", false);
        top.add(btnMessagesNav);
        top.add(Box.createVerticalStrut(5));
        top.add(btnFriendsNav);

        JButton btnNewConversation = navigationButton("+  Cuộc trò chuyện mới", false);
        btnNewConversation.setBorder(new EmptyBorder(11, 12, 11, 8));
        top.add(Box.createVerticalStrut(18));
        top.add(btnNewConversation);
        btnNewConversation.addActionListener(e -> {
            showSection("messages");
            createConversationDialog();
        });

        JPanel profile = new JPanel(new BorderLayout(10, 0));
        profile.setOpaque(false);
        profile.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(55, 65, 81)));
        profile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(55, 65, 81)),
                new EmptyBorder(14, 4, 2, 4)
        ));
        JLabel avatar = avatarLabel(currentUser.getFullName(), 38);
        JPanel identity = new JPanel();
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        identity.setOpaque(false);
        JLabel name = new JLabel(currentUser.getFullName());
        name.setForeground(Color.WHITE);
        name.setFont(UITheme.FONT_BOLD);
        JLabel username = new JLabel("@" + currentUser.getUsername());
        username.setForeground(new Color(148, 163, 184));
        username.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        identity.add(name);
        identity.add(Box.createVerticalStrut(3));
        identity.add(username);
        profile.add(avatar, BorderLayout.WEST);
        profile.add(identity, BorderLayout.CENTER);

        nav.add(top, BorderLayout.NORTH);
        nav.add(profile, BorderLayout.SOUTH);

        btnMessagesNav.addActionListener(e -> showSection("messages"));
        btnFriendsNav.addActionListener(e -> showSection("friends"));
        return nav;
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_GRAY),
                new EmptyBorder(12, 24, 12, 22)
        ));

        lblPageCrumb = new JLabel("WORKSPACE   /   MESSAGES");
        lblPageCrumb.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblPageCrumb.setForeground(UITheme.TEXT_MUTED);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tools.setOpaque(false);
        JComboBox<String> cbMyStatus = new JComboBox<>(new String[]{"ONLINE", "BUSY", "OFFLINE"});
        cbMyStatus.setSelectedItem(currentUser.getStatus());
        cbMyStatus.setPreferredSize(new Dimension(112, 34));
        cbMyStatus.addActionListener(e -> {
            String st = cbMyStatus.getSelectedItem().toString();
            userDAO.updateStatus(currentUser.getId(), st);
            if (clientSocket != null && clientSocket.isConnected()) {
                clientSocket.sendEvent("PRESENCE|" + currentUser.getId() + "|" + st);
            }
        });
        JButton btnNewClient = UITheme.createButton("Mở tài khoản khác", UITheme.SURFACE_ALT, UITheme.TEXT_DARK);
        btnNewClient.addActionListener(e -> new LoginRegisterDialog(this).setVisible(true));
        tools.add(cbMyStatus);
        tools.add(btnNewClient);
        bar.add(lblPageCrumb, BorderLayout.WEST);
        bar.add(tools, BorderLayout.EAST);
        return bar;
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

    private void showSection(String section) {
        contentLayout.show(contentCards, section);
        selectNavigation("messages".equals(section));
        lblPageCrumb.setText("WORKSPACE   /   " + ("messages".equals(section) ? "MESSAGES" : "CONTACTS"));
    }

    private void selectNavigation(boolean messagesSelected) {
        btnMessagesNav.setBackground(messagesSelected ? new Color(55, 65, 91) : new Color(23, 31, 51));
        btnMessagesNav.setForeground(messagesSelected ? Color.WHITE : new Color(203, 213, 225));
        btnFriendsNav.setBackground(messagesSelected ? new Color(23, 31, 51) : new Color(55, 65, 91));
        btnFriendsNav.setForeground(messagesSelected ? new Color(203, 213, 225) : Color.WHITE);
    }

    private JLabel avatarLabel(String name, int size) {
        String initials = name == null || name.trim().isEmpty()
                ? "?"
                : name.trim().substring(0, 1).toUpperCase();
        JLabel avatar = new JLabel(initials, SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(size, size));
        avatar.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, size / 3)));
        avatar.setForeground(UITheme.PRIMARY);
        avatar.setBackground(UITheme.PRIMARY_SOFT);
        avatar.setOpaque(true);
        return avatar;
    }

    private JPanel buildChatTab() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(300);
        split.setBorder(null);
        split.setContinuousLayout(true);
        split.setResizeWeight(0.0);

        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBackground(new Color(250, 251, 253));
        leftPanel.setBorder(new EmptyBorder(18, 16, 14, 12));

        JPanel inboxHeading = new JPanel(new BorderLayout());
        inboxHeading.setOpaque(false);
        JLabel inboxTitle = new JLabel("Tin nhắn");
        inboxTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        inboxTitle.setForeground(UITheme.TEXT_DARK);
        JButton btnCreateConv = UITheme.createButton("+", UITheme.PRIMARY, Color.WHITE);
        btnCreateConv.setToolTipText("Tạo cuộc trò chuyện");
        btnCreateConv.setPreferredSize(new Dimension(38, 36));
        inboxHeading.add(inboxTitle, BorderLayout.WEST);
        inboxHeading.add(btnCreateConv, BorderLayout.EAST);

        JPanel searchConvRow = new JPanel(new BorderLayout(6, 0));
        searchConvRow.setOpaque(false);
        txtSearchConv = UITheme.createTextField("Tìm cuộc trò chuyện");
        JButton btnSearchConv = UITheme.createButton("Tìm", UITheme.SURFACE_ALT, UITheme.TEXT_DARK);
        searchConvRow.add(txtSearchConv, BorderLayout.CENTER);
        searchConvRow.add(btnSearchConv, BorderLayout.EAST);

        convListModel = new DefaultListModel<>();
        lstConversations = new JList<>(convListModel);
        lstConversations.setFont(UITheme.FONT_BODY);
        lstConversations.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstConversations.setFixedCellHeight(68);
        lstConversations.setSelectionBackground(UITheme.PRIMARY_SOFT);
        lstConversations.setSelectionForeground(UITheme.TEXT_DARK);
        lstConversations.setBorder(new EmptyBorder(4, 0, 4, 0));
        lstConversations.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Conversation conversation = (Conversation) value;
                JPanel item = new JPanel(new BorderLayout(10, 0));
                item.setOpaque(true);
                item.setBackground(isSelected ? UITheme.PRIMARY_SOFT : new Color(250, 251, 253));
                item.setBorder(new EmptyBorder(9, 8, 9, 8));

                JPanel details = new JPanel();
                details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
                details.setOpaque(false);
                JLabel title = new JLabel(conversation.getDisplayTitle());
                title.setFont(UITheme.FONT_BOLD);
                title.setForeground(UITheme.TEXT_DARK);
                String lastMessage = conversation.getLastMessage();
                JLabel preview = new JLabel(lastMessage == null || lastMessage.trim().isEmpty()
                        ? "Bắt đầu trò chuyện" : lastMessage);
                preview.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                preview.setForeground(UITheme.TEXT_MUTED);
                details.add(title);
                details.add(Box.createVerticalStrut(5));
                details.add(preview);
                item.add(avatarLabel(conversation.getDisplayTitle(), 40), BorderLayout.WEST);
                item.add(details, BorderLayout.CENTER);
                return item;
            }
        });
        lstConversations.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                activeConversation = lstConversations.getSelectedValue();
                openConversation(activeConversation);
            }
        });

        JPanel inboxTop = new JPanel(new BorderLayout(0, 12));
        inboxTop.setOpaque(false);
        inboxTop.add(inboxHeading, BorderLayout.NORTH);
        inboxTop.add(searchConvRow, BorderLayout.CENTER);
        leftPanel.add(inboxTop, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(lstConversations), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(UITheme.SURFACE);
        rightPanel.setBorder(new EmptyBorder(14, 18, 16, 18));

        JPanel topChat = new JPanel(new BorderLayout(8, 0));
        topChat.setBackground(UITheme.SURFACE);
        topChat.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_GRAY),
                new EmptyBorder(0, 0, 12, 0)
        ));
        lblActiveTitle = new JLabel("Chọn cuộc trò chuyện");
        lblActiveTitle.setFont(UITheme.FONT_SUBTITLE);
        lblActiveAvatar = avatarLabel("?", 40);
        JPanel activeIdentity = new JPanel(new BorderLayout(10, 0));
        activeIdentity.setOpaque(false);
        activeIdentity.add(lblActiveAvatar, BorderLayout.WEST);
        activeIdentity.add(lblActiveTitle, BorderLayout.CENTER);

        JPanel findMsgBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        findMsgBox.setBackground(UITheme.SURFACE);
        txtSearchMsg = UITheme.createTextField("Tìm nội dung tin nhắn...");
        txtSearchMsg.setPreferredSize(new Dimension(170, 36));
        JButton btnFindMsg = UITheme.createButton("Tìm", UITheme.SURFACE_ALT, UITheme.TEXT_DARK);
        JButton btnEditMsg = UITheme.createButton("Sửa", UITheme.SURFACE_ALT, UITheme.TEXT_DARK);
        JButton btnDelMsg = UITheme.createButton("Xóa", UITheme.SURFACE_ALT, UITheme.DANGER);
        JButton btnConversationMenu = UITheme.createButton("•••", UITheme.SURFACE_ALT, UITheme.TEXT_DARK);
        btnConversationMenu.setToolTipText("Tùy chọn cuộc trò chuyện");
        JPopupMenu conversationMenu = new JPopupMenu();
        JMenuItem renameItem = new JMenuItem("Đổi tên cuộc trò chuyện");
        JMenuItem deleteItem = new JMenuItem("Xóa cuộc trò chuyện");
        conversationMenu.add(renameItem);
        conversationMenu.add(deleteItem);
        btnConversationMenu.addActionListener(e -> conversationMenu.show(
                btnConversationMenu, 0, btnConversationMenu.getHeight()));
        renameItem.addActionListener(e -> renameConversationAction());
        deleteItem.addActionListener(e -> deleteConversationAction());
        findMsgBox.add(txtSearchMsg);
        findMsgBox.add(btnFindMsg);
        findMsgBox.add(btnEditMsg);
        findMsgBox.add(btnDelMsg);
        findMsgBox.add(btnConversationMenu);

        topChat.add(activeIdentity, BorderLayout.WEST);
        topChat.add(findMsgBox, BorderLayout.EAST);

        chatBubbleContainer = new JPanel();
        chatBubbleContainer.setLayout(new BoxLayout(chatBubbleContainer, BoxLayout.Y_AXIS));
        chatBubbleContainer.setBackground(new Color(250, 251, 253));
        chatBubbleContainer.setBorder(new EmptyBorder(18, 24, 18, 24));

        chatScroll = new JScrollPane(chatBubbleContainer);
        chatScroll.getVerticalScrollBar().setUnitIncrement(16);
        chatScroll.setBorder(null);
        chatScroll.getViewport().setBackground(new Color(250, 251, 253));

        JPanel sendBar = new JPanel(new BorderLayout(8, 0));
        sendBar.setBackground(UITheme.SURFACE);
        sendBar.setBorder(new EmptyBorder(12, 0, 0, 0));
        txtMessageInput = UITheme.createTextField("Viết tin nhắn...");
        JButton btnSend = UITheme.createButton("Gửi tin nhắn", UITheme.PRIMARY, Color.WHITE);
        sendBar.add(txtMessageInput, BorderLayout.CENTER);
        sendBar.add(btnSend, BorderLayout.EAST);

        rightPanel.add(topChat, BorderLayout.NORTH);
        rightPanel.add(chatScroll, BorderLayout.CENTER);
        rightPanel.add(sendBar, BorderLayout.SOUTH);

        split.setLeftComponent(leftPanel);
        split.setRightComponent(rightPanel);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.SURFACE);
        wrapper.add(split, BorderLayout.CENTER);

        btnSearchConv.addActionListener(e -> loadConversations(txtSearchConv.getText()));
        txtSearchConv.addActionListener(e -> loadConversations(txtSearchConv.getText()));
        btnCreateConv.addActionListener(e -> createConversationDialog());
        btnFindMsg.addActionListener(e -> reloadMessages());
        btnEditMsg.addActionListener(e -> editSelectedMessage());
        btnDelMsg.addActionListener(e -> deleteSelectedMessage());
        btnSend.addActionListener(e -> sendMessageAction());
        txtMessageInput.addActionListener(e -> sendMessageAction());

        return wrapper;
    }

    private JPanel buildFriendsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(24, 26, 22, 26));

        JPanel pageHeader = new JPanel();
        pageHeader.setLayout(new BoxLayout(pageHeader, BoxLayout.Y_AXIS));
        pageHeader.setOpaque(false);
        JLabel heading = new JLabel("Danh bạ");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(UITheme.TEXT_DARK);
        JLabel subtitle = new JLabel("Kết nối và quản lý những người bạn trò chuyện cùng.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        pageHeader.add(heading);
        pageHeader.add(Box.createVerticalStrut(5));
        pageHeader.add(subtitle);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_GRAY),
                new EmptyBorder(14, 16, 14, 16)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 8);
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtSearchFriend = UITheme.createTextField("Tìm theo tên hoặc username");
        txtSearchFriend.setPreferredSize(new Dimension(230, 38));
        JButton btnSearchF = UITheme.createButton("Tìm", UITheme.SURFACE_ALT, UITheme.TEXT_DARK);
        cbAllUsers = new JComboBox<>();
        cbAllUsers.setPreferredSize(new Dimension(250, 38));
        JButton btnAddF = UITheme.createButton("Gửi lời mời", UITheme.PRIMARY, Color.WHITE);

        gbc.gridx = 0;
        gbc.weightx = 0.45;
        controls.add(txtSearchFriend, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0;
        controls.add(btnSearchF, gbc);
        JLabel addLabel = new JLabel("Thêm người mới");
        addLabel.setForeground(UITheme.TEXT_MUTED);
        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.insets = new Insets(3, 20, 3, 8);
        controls.add(addLabel, gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.45;
        gbc.insets = new Insets(3, 4, 3, 8);
        controls.add(cbAllUsers, gbc);
        gbc.gridx = 4;
        gbc.weightx = 0;
        gbc.insets = new Insets(3, 4, 3, 0);
        controls.add(btnAddF, gbc);

        friendTableModel = new DefaultTableModel(
                new String[]{"ID", "Họ tên", "Username", "Trạng thái mạng", "Quan hệ"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblFriends = new JTable(friendTableModel);
        UITheme.styleTable(tblFriends);
        tblFriends.getColumnModel().getColumn(0).setMinWidth(0);
        tblFriends.getColumnModel().getColumn(0).setMaxWidth(0);
        tblFriends.getColumnModel().getColumn(0).setPreferredWidth(0);

        JButton btnAcceptF = UITheme.createButton("Chấp nhận lời mời", UITheme.SUCCESS, Color.WHITE);
        JButton btnDelF = UITheme.createButton("Gỡ kết nối", UITheme.SURFACE_ALT, UITheme.DANGER);
        JPanel tableHeading = new JPanel(new BorderLayout());
        tableHeading.setOpaque(false);
        JLabel listTitle = new JLabel("Mọi người");
        listTitle.setFont(UITheme.FONT_SUBTITLE);
        listTitle.setForeground(UITheme.TEXT_DARK);
        JPanel rowActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rowActions.setOpaque(false);
        rowActions.add(btnAcceptF);
        rowActions.add(btnDelF);
        tableHeading.add(listTitle, BorderLayout.WEST);
        tableHeading.add(rowActions, BorderLayout.EAST);

        JPanel tableCard = new JPanel(new BorderLayout(0, 12));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_GRAY),
                new EmptyBorder(16, 16, 16, 16)
        ));
        JScrollPane tableScroll = new JScrollPane(tblFriends);
        tableScroll.setBorder(null);
        tableCard.add(tableHeading, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        JPanel topContent = new JPanel(new BorderLayout(0, 16));
        topContent.setOpaque(false);
        topContent.add(pageHeader, BorderLayout.NORTH);
        topContent.add(controls, BorderLayout.CENTER);
        panel.add(topContent, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);

        btnSearchF.addActionListener(e -> loadFriends(txtSearchFriend.getText()));
        btnAddF.addActionListener(e -> {
            User target = (User) cbAllUsers.getSelectedItem();
            if (target != null && friendshipDAO.addOrUpdateFriend(currentUser.getId(), target.getId(), "PENDING")) {
                loadFriends(txtSearchFriend.getText());
            }
        });
        btnAcceptF.addActionListener(e -> {
            int row = tblFriends.getSelectedRow();
            if (row >= 0) {
                int fid = Integer.parseInt(friendTableModel.getValueAt(row, 0).toString());
                if (friendshipDAO.addOrUpdateFriend(currentUser.getId(), fid, "ACCEPTED")) {
                    loadFriends(txtSearchFriend.getText());
                }
            }
        });
        btnDelF.addActionListener(e -> {
            int row = tblFriends.getSelectedRow();
            if (row >= 0) {
                int fid = Integer.parseInt(friendTableModel.getValueAt(row, 0).toString());
                if (friendshipDAO.removeFriendship(currentUser.getId(), fid)) {
                    loadFriends(txtSearchFriend.getText());
                }
            }
        });

        return panel;
    }

    private void loadFriendCombo() {
        cbAllUsers.removeAllItems();
        for (User u : userDAO.searchUsers("")) {
            if (u.getId() != currentUser.getId()) {
                cbAllUsers.addItem(u);
            }
        }
    }

    private void loadFriends(String kw) {
        friendTableModel.setRowCount(0);
        for (String[] row : friendshipDAO.getFriendsWithStatus(currentUser.getId(), kw)) {
            friendTableModel.addRow(row);
        }
    }

    private void loadConversations(String kw) {
        convListModel.clear();
        for (Conversation c : conversationDAO.getConversationsByUser(currentUser.getId(), kw)) {
            convListModel.addElement(c);
        }
    }

    private void createConversationDialog() {
        List<User> all = userDAO.searchUsers("");
        List<JCheckBox> boxes = new ArrayList<>();
        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
        JTextField txtGroupName = new JTextField();
        p.add(new JLabel("Tên nhóm (để trống nếu là chat 1-1):"));
        p.add(txtGroupName);
        p.add(new JLabel("Chọn thành viên tham gia:"));
        for (User u : all) {
            if (u.getId() != currentUser.getId()) {
                JCheckBox cb = new JCheckBox(u.getFullName() + " (@" + u.getUsername() + ")");
                cb.putClientProperty("uid", u.getId());
                boxes.add(cb);
                p.add(cb);
            }
        }
        int res = JOptionPane.showConfirmDialog(this, p, "Tạo cuộc trò chuyện mới", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            List<Integer> members = new ArrayList<>();
            members.add(currentUser.getId());
            for (JCheckBox cb : boxes) {
                if (cb.isSelected()) members.add((Integer) cb.getClientProperty("uid"));
            }
            if (members.size() < 2) {
                JOptionPane.showMessageDialog(this, "Hãy chọn ít nhất 1 người khác!");
                return;
            }
            String gName = txtGroupName.getText().trim();
            boolean isGroup = members.size() > 2 || !gName.isEmpty();
            int newId = conversationDAO.createConversation(isGroup, isGroup ? (gName.isEmpty() ? "Nhóm chat" : gName) : null, members);
            if (newId > 0) {
                loadConversations(txtSearchConv.getText());
                if (clientSocket != null && clientSocket.isConnected()) {
                    clientSocket.sendEvent("CONV_CREATED|" + newId);
                }
            }
        }
    }

    private void renameConversationAction() {
        if (activeConversation == null) return;
        String newName = JOptionPane.showInputDialog(this, "Tên cuộc trò chuyện mới:", activeConversation.getDisplayTitle());
        if (newName != null && !newName.trim().isEmpty()) {
            if (conversationDAO.renameGroup(activeConversation.getId(), newName)) {
                loadConversations(txtSearchConv.getText());
            }
        }
    }

    private void deleteConversationAction() {
        if (activeConversation == null) return;
        int c = JOptionPane.showConfirmDialog(this, "Xóa cuộc trò chuyện này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION && conversationDAO.deleteConversation(activeConversation.getId())) {
            activeConversation = null;
            lblActiveTitle.setText("Chọn cuộc trò chuyện");
            lblActiveAvatar.setText("?");
            chatBubbleContainer.removeAll();
            chatBubbleContainer.revalidate();
            chatBubbleContainer.repaint();
            loadConversations(txtSearchConv.getText());
        }
    }

    private void openConversation(Conversation conv) {
        if (conv == null) return;
        lblActiveTitle.setText(conv.getDisplayTitle());
        lblActiveAvatar.setText(conv.getDisplayTitle() == null || conv.getDisplayTitle().isEmpty()
                ? "?" : conv.getDisplayTitle().substring(0, 1).toUpperCase());
        selectedMyMessage = null;
        reloadMessages();
    }

    private void reloadMessages() {
        if (activeConversation == null) return;
        chatBubbleContainer.removeAll();
        List<Message> msgs = messageDAO.getMessages(activeConversation.getId(), txtSearchMsg.getText());
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");

        for (Message m : msgs) {
            boolean isMe = (m.getSenderId() == currentUser.getId());
            JPanel row = new JPanel(new FlowLayout(isMe ? FlowLayout.RIGHT : FlowLayout.LEFT, 4, 4));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

            JPanel bubble = new JPanel(new BorderLayout(4, 2));
            bubble.setBackground(isMe ? UITheme.BUBBLE_ME : UITheme.BUBBLE_OTHER);
            bubble.setBorder(new EmptyBorder(10, 14, 10, 14));

            JLabel lblMeta = new JLabel((isMe ? "Bạn" : m.getSenderName()) + " • " + (m.getSentAt() != null ? sdf.format(m.getSentAt()) : ""));
            lblMeta.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblMeta.setForeground(isMe ? new Color(219, 234, 254) : UITheme.TEXT_MUTED);

            JLabel lblContent = new JLabel("<html><body style='max-width:340px;'>" + escapeHtml(m.getContent()) + "</body></html>");
            lblContent.setFont(UITheme.FONT_BODY);
            lblContent.setForeground(isMe ? Color.WHITE : UITheme.TEXT_DARK);

            bubble.add(lblMeta, BorderLayout.NORTH);
            bubble.add(lblContent, BorderLayout.CENTER);

            if (isMe) {
                bubble.setCursor(new Cursor(Cursor.HAND_CURSOR));
                bubble.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        selectedMyMessage = m;
                        JOptionPane.showMessageDialog(ClientChatFrame.this, "Đã chọn tin nhắn của bạn (#" + m.getId() + "). Bạn có thể nhấn 'Sửa tin' hoặc 'Xóa tin'.");
                    }
                });
            }

            row.add(bubble);
            chatBubbleContainer.add(row);
        }

        chatBubbleContainer.revalidate();
        chatBubbleContainer.repaint();
        SwingUtilities.invokeLater(() -> chatScroll.getVerticalScrollBar().setValue(chatScroll.getVerticalScrollBar().getMaximum()));
    }

    private void sendMessageAction() {
        if (activeConversation == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn hoặc tạo một cuộc trò chuyện trước!");
            return;
        }
        String text = txtMessageInput.getText().trim();
        if (text.isEmpty()) return;

        Message m = new Message();
        m.setConversationId(activeConversation.getId());
        m.setSenderId(currentUser.getId());
        m.setMessageType("TEXT");
        m.setContent(text);

        int id = messageDAO.insertMessage(m);
        if (id > 0) {
            txtMessageInput.setText("");
            reloadMessages();
            if (clientSocket != null && clientSocket.isConnected()) {
                clientSocket.sendEvent("NEW_MSG|" + activeConversation.getId() + "|" + currentUser.getId());
            }
        }
    }

    private void editSelectedMessage() {
        if (selectedMyMessage == null) {
            JOptionPane.showMessageDialog(this, "Hãy click vào một tin nhắn của chính bạn để chọn sửa!");
            return;
        }
        String updated = JOptionPane.showInputDialog(this, "Sửa nội dung tin nhắn:", selectedMyMessage.getContent());
        if (updated != null && !updated.trim().isEmpty()) {
            if (messageDAO.updateMessageContent(selectedMyMessage.getId(), currentUser.getId(), updated.trim())) {
                selectedMyMessage = null;
                reloadMessages();
                if (clientSocket != null && clientSocket.isConnected()) {
                    clientSocket.sendEvent("EDIT_MSG|" + activeConversation.getId());
                }
            }
        }
    }

    private void deleteSelectedMessage() {
        if (selectedMyMessage == null) {
            JOptionPane.showMessageDialog(this, "Hãy click vào một tin nhắn của chính bạn để chọn xóa!");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Xóa tin nhắn này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION && messageDAO.deleteMessage(selectedMyMessage.getId(), currentUser.getId())) {
            selectedMyMessage = null;
            reloadMessages();
            if (clientSocket != null && clientSocket.isConnected()) {
                clientSocket.sendEvent("DEL_MSG|" + activeConversation.getId());
            }
        }
    }

    private void onSocketEvent(String payload) {
        SwingUtilities.invokeLater(() -> {
            String[] parts = payload.split("\\|");
            if (parts.length == 0) return;
            String type = parts[0];
            if ("CONV_CREATED".equals(type)) {
                loadConversations(txtSearchConv.getText());
            } else if ("NEW_MSG".equals(type) || "EDIT_MSG".equals(type) || "DEL_MSG".equals(type)) {
                loadConversations(txtSearchConv.getText());
                if (parts.length >= 2 && activeConversation != null) {
                    try {
                        int convId = Integer.parseInt(parts[1]);
                        if (convId == activeConversation.getId()) reloadMessages();
                    } catch (NumberFormatException ignored) {}
                }
            } else if ("PRESENCE".equals(type)) {
                loadFriends(txtSearchFriend.getText());
            }
        });
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}