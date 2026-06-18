package com.checkin.ui;

import com.checkin.domain.User;
import com.checkin.domain.UserRole;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;

public class RoleHomeFrame extends JFrame {
    public RoleHomeFrame(User user) {
        UserRole role = user.getUserRole();
        setTitle("课程可视化签到系统 - " + role.getDisplayName() + "首页");
        setSize(560, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JLabel title = new JLabel("欢迎进入" + role.getDisplayName() + "端", JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        panel.add(title, BorderLayout.NORTH);
        panel.add(new JLabel(buildMessage(user), JLabel.CENTER), BorderLayout.CENTER);
        setContentPane(panel);
    }

    private String buildMessage(User user) {
        return switch (user.getUserRole()) {
            case STUDENT -> "<html><h3>" + user.getName() + "同学</h3><p>下一步将接入按座位可视化签到功能。</p></html>";
            case TEACHER -> "<html><h3>" + user.getName() + "</h3><p>下一步将接入课程管理和签到记录管理功能。</p></html>";
            case ADMIN -> "<html><h3>" + user.getName() + "</h3><p>下一步将接入系统用户、课程和数据统计管理功能。</p></html>";
        };
    }
}