package com.checkin.ui;

import com.checkin.domain.User;
import com.checkin.service.AuthenticationException;
import com.checkin.service.AuthenticationService;
import com.checkin.service.AppService;
import org.springframework.stereotype.Component;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;

/**
 * 登录窗口。
 *
 * <p>该窗口负责收集用户名和密码，调用 AuthenticationService 完成认证，
 * 登录成功后再打开 DashboardFrame，进入学生/教师/管理员对应功能模块。</p>
 */
@Component
public class LoginFrame extends JFrame {
    /** 登录认证服务，用于校验用户名和密码。 */
    private final AuthenticationService authenticationService;
    /** 业务服务，登录成功后传给 DashboardFrame 使用。 */
    private final AppService appService;
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public LoginFrame(AuthenticationService authenticationService, AppService appService) {
        this.authenticationService = authenticationService;
        this.appService = appService;
        setTitle("课程可视化签到系统 - 用户登录");
        setSize(420, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(buildContentPane());
        getRootPane().setDefaultButton(findLoginButton());
    }

    /** 构建登录表单，包括用户名、密码、登录和重置按钮。 */
    private JPanel buildContentPane() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("用户名:"), gbc);
        gbc.gridx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("密码:"), gbc);
        gbc.gridx = 1;
        form.add(passwordField, gbc);

        JButton loginButton = new JButton("登录");
        loginButton.setName("loginButton");
        loginButton.addActionListener(event -> doLogin());
        JButton resetButton = new JButton("重置");
        resetButton.addActionListener(event -> {
            usernameField.setText("");
            passwordField.setText("");
            usernameField.requestFocusInWindow();
        });

        JPanel buttons = new JPanel();
        buttons.add(loginButton);
        buttons.add(resetButton);
        panel.add(new JLabel("  支持学生、教师、管理员三种身份登录"), BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JButton findLoginButton() {
        return (JButton) ((JPanel) ((JPanel) getContentPane()).getComponent(2)).getComponent(0);
    }

    /** 执行登录按钮动作：读取密码、调用认证服务、成功后进入主界面。 */
    private void doLogin() {
        char[] password = passwordField.getPassword();
        try {
            User user = authenticationService.login(usernameField.getText(), password);
            JOptionPane.showMessageDialog(this, "欢迎，" + user.getName() + "（" + user.getUserRole().getDisplayName() + "）");
            openRoleHome(user);
        } catch (AuthenticationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "登录失败", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    /** 根据登录用户打开新的角色仪表盘窗口。 */
    private void openRoleHome(User user) {
        dispose();
        SwingUtilities.invokeLater(() -> new DashboardFrame(user, appService).setVisible(true));
    }
}