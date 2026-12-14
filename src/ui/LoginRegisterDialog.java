package ui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginRegisterDialog extends JDialog {
    private final UserDAO userDAO = new UserDAO();

    public LoginRegisterDialog(Frame owner) {
        super(owner, "Mobile Chat", true);
        setSize(860, 520);
        setResizable(false);
        setLocationRelativeTo(owner);
        initUI();
    }

    private void initUI() {
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.SURFACE);

        JPanel brand = new JPanel();
        brand.setPreferredSize(new Dimension(310, 520));
        brand.setBackground(UITheme.PRIMARY);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(52, 38, 32, 38));

        JLabel logo = new JLabel("MC");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setForeground(UITheme.PRIMARY);
        logo.setOpaque(true);
        logo.setBackground(Color.WHITE);
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setPreferredSize(new Dimension(68, 68));
        logo.setMaximumSize(new Dimension(68, 68));
        logo.setBorder(new EmptyBorder(12, 12, 12, 12));
        brand.add(logo);
        brand.add(Box.createVerticalStrut(24));

        JLabel title = new JLabel("<html><body>Mobile Chat</body></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        brand.add(title);
        brand.add(Box.createVerticalStrut(10));

        JLabel desc = new JLabel("<html><body style='width:220px'>Kết nối mọi cuộc trò chuyện trong một không gian hiện đại.</body></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setForeground(new Color(224, 231, 255));
        brand.add(desc);
        brand.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Chat Online • Secure • Fast");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(new Color(199, 210, 254));
        brand.add(footer);

        JPanel account = new JPanel(new BorderLayout(0, 16));
        account.setBackground(UITheme.SURFACE);
        account.setBorder(new EmptyBorder(30, 38, 28, 38));

        JPanel accountHeader = new JPanel(new BorderLayout());
        accountHeader.setOpaque(false);
        JLabel section = new JLabel("TÀI KHOẢN");
        section.setFont(new Font("Segoe UI", Font.BOLD, 10));
        section.setForeground(UITheme.TEXT_MUTED);
        JButton switchMode = new JButton("Tạo tài khoản");
        switchMode.setFont(UITheme.FONT_BOLD);
        switchMode.setForeground(UITheme.PRIMARY);
        switchMode.setBorderPainted(false);
        switchMode.setContentAreaFilled(false);
        switchMode.setCursor(new Cursor(Cursor.HAND_CURSOR));
        accountHeader.add(section, BorderLayout.WEST);
        accountHeader.add(switchMode, BorderLayout.EAST);

        CardLayout formLayout = new CardLayout();
        JPanel forms = new JPanel(formLayout);
        forms.setBackground(UITheme.SURFACE);
        forms.add(buildLoginPanel(), "login");
        forms.add(buildRegisterPanel(), "register");
        switchMode.addActionListener(e -> {
            boolean showingLogin = "Tạo tài khoản".equals(switchMode.getText());
            if (showingLogin) {
                formLayout.show(forms, "register");
                switchMode.setText("Đăng nhập");
            } else {
                formLayout.show(forms, "login");
                switchMode.setText("Tạo tài khoản");
            }
        });
        account.add(accountHeader, BorderLayout.NORTH);
        account.add(forms, BorderLayout.CENTER);

        add(brand, BorderLayout.WEST);
        add(account, BorderLayout.CENTER);
    }

    private JPanel buildLoginPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(18, 16, 10, 16));
        p.setBackground(UITheme.SURFACE);

        JLabel heading = new JLabel("Chào mừng trở lại");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(UITheme.TEXT_DARK);
        p.add(heading);
        p.add(Box.createVerticalStrut(18));

        p.add(fieldLabel("Tên đăng nhập hoặc email"));
        JTextField txtUser = UITheme.createTextField("Username hoặc Email");
        txtUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(txtUser);
        p.add(Box.createVerticalStrut(12));

        p.add(fieldLabel("Mật khẩu"));
        JPasswordField txtPass = UITheme.createPasswordField("Mật khẩu");
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(txtPass);
        p.add(Box.createVerticalStrut(12));

        p.add(fieldLabel("Kết nối máy chủ"));
        JPanel hostRow = new JPanel(new GridLayout(1, 2, 10, 0));
        hostRow.setBackground(UITheme.SURFACE);
        hostRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JTextField txtHost = UITheme.createTextField("Địa chỉ Host");
        txtHost.setText("localhost");
        JTextField txtPort = UITheme.createTextField("Cổng");
        txtPort.setText("9999");
        hostRow.add(txtHost);
        hostRow.add(txtPort);
        p.add(hostRow);
        p.add(Box.createVerticalStrut(20));

        JButton btnLogin = UITheme.createButton("Đăng nhập & Mở Chat", UITheme.PRIMARY, Color.WHITE);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.add(btnLogin);

        btnLogin.addActionListener(e -> {
            User u = userDAO.login(txtUser.getText(), new String(txtPass.getPassword()));
            if (u == null) {
                JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!");
                return;
            }
            int port = 9999;
            try { port = Integer.parseInt(txtPort.getText().trim()); } catch (Exception ignored) {}
            dispose();
            new ClientChatFrame(u, txtHost.getText().trim(), port).setVisible(true);
        });

        return p;
    }

    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(18, 16, 10, 16));
        p.setBackground(UITheme.SURFACE);

        JLabel heading = new JLabel("Tạo tài khoản mới");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(UITheme.TEXT_DARK);
        p.add(heading);
        p.add(Box.createVerticalStrut(14));

        p.add(fieldLabel("Tên đăng nhập"));
        JTextField txtU = UITheme.createTextField("Username");
        txtU.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(txtU);
        p.add(Box.createVerticalStrut(8));

        p.add(fieldLabel("Họ và tên"));
        JTextField txtF = UITheme.createTextField("Họ tên");
        txtF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(txtF);
        p.add(Box.createVerticalStrut(8));

        p.add(fieldLabel("Email"));
        JTextField txtE = UITheme.createTextField("Email");
        txtE.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(txtE);
        p.add(Box.createVerticalStrut(8));

        p.add(fieldLabel("Mật khẩu"));
        JPasswordField txtP = UITheme.createPasswordField("Mật khẩu");
        txtP.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(txtP);
        p.add(Box.createVerticalStrut(16));

        JButton btnReg = UITheme.createButton("Tạo tài khoản", UITheme.SUCCESS, Color.WHITE);
        btnReg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.add(btnReg);

        btnReg.addActionListener(e -> {
            User u = new User();
            u.setUsername(txtU.getText());
            u.setFullName(txtF.getText());
            u.setEmail(txtE.getText());
            u.setStatus("OFFLINE");
            if (userDAO.insertUser(u, new String(txtP.getPassword()))) {
                JOptionPane.showMessageDialog(this, "Đăng ký thành công! Chọn Đăng nhập để tiếp tục.");
            } else {
                JOptionPane.showMessageDialog(this, "Đăng ký thất bại (kiểm tra trùng thông tin)!");
            }
        });

        return p;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_BOLD);
        label.setForeground(UITheme.TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(0, 0, 5, 0));
        return label;
    }
}