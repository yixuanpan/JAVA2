package com.checkin.ui;

import com.checkin.domain.User;
import com.checkin.domain.UserRole;
import com.checkin.service.AppService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 角色主界面。
 *
 * <p>该窗口是登录成功后的业务入口。它根据 UserRole 动态创建不同的选项卡：
 * 学生端提供选课、签到记录、座位签到和个人统计；教师端提供课程/排课/签到管理；
 * 管理员端提供用户、教室和系统统计管理。</p>
 */
public class DashboardFrame extends JFrame {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final User user;
    private final AppService service;

    public DashboardFrame(User user, AppService service) {
        this.user = user;
        this.service = service;
        setTitle("课程可视化签到系统 - " + user.getUserRole().getDisplayName() + "端");
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(buildContent());
    }

    /** 根据当前用户角色决定加载哪些功能页签。 */
    private JComponent buildContent() {
        JTabbedPane tabs = new JTabbedPane();
        if (user.getUserRole() == UserRole.STUDENT) buildStudentTabs(tabs);
        if (user.getUserRole() == UserRole.TEACHER) buildTeacherTabs(tabs);
        if (user.getUserRole() == UserRole.ADMIN) buildAdminTabs(tabs);
        return tabs;
    }

    /** 创建学生功能页签：课程查询/选课、签到记录、座位签到、个人统计。 */
    private void buildStudentTabs(JTabbedPane tabs) {
        String sno = user.getRefId() == null ? user.getUsername() : user.getRefId();
        tabs.addTab("课程查询/选课", tablePanel(() -> service.studentCourses(sno), table -> {
            JButton enroll = new JButton("选择当前课程");
            enroll.addActionListener(e -> selected(table, row -> {
                service.enroll(sno, String.valueOf(row.get("课程号")));
                info("选课成功");
            }));
            return List.of(enroll);
        }));
        tabs.addTab("课程签到记录", tablePanel(() -> service.studentRecords(sno), null));
        tabs.addTab("座位签到", studentSeatPanel(sno));
        tabs.addTab("个人签到统计", tablePanel(() -> service.studentStats(sno), null));
    }

    /** 创建教师功能页签：课程管理、排课管理、签到管理、座位可视化、成绩统计。 */
    private void buildTeacherTabs(JTabbedPane tabs) {
        tabs.addTab("课程管理", tablePanel(service::courses, table -> List.of(
                button("新增", e -> courseDialog(null)),
                button("修改", e -> selected(table, this::courseDialog)),
                button("删除", e -> selected(table, row -> { service.deleteCourse(String.valueOf(row.get("课程号"))); info("已删除课程"); }))
        )));
        tabs.addTab("排课管理", tablePanel(service::sessions, table -> List.of(
                button("新增", e -> sessionDialog(null)),
                button("修改", e -> selected(table, this::sessionDialog)),
                button("删除", e -> selected(table, row -> { service.deleteSession(toInt(row.get("排课ID"))); info("已删除排课"); }))
        )));
        tabs.addTab("学生签到管理", tablePanel(service::sessions, table -> List.of(
                button("查看/修改签到", e -> selected(table, row -> recordsDialog(toInt(row.get("排课ID")))))
        )));
        tabs.addTab("座位可视化", tablePanel(service::sessions, table -> List.of(
                button("查看座位图", e -> selected(table, row -> seatDialog(toInt(row.get("排课ID")), null)))
        )));
        tabs.addTab("签到成绩统计", tablePanel(service::courseCheckinStats, null));
    }

    /** 创建管理员功能页签：用户管理、教室管理、系统统计和签到成绩统计。 */
    private void buildAdminTabs(JTabbedPane tabs) {
        tabs.addTab("用户管理", tablePanel(service::users, table -> List.of(
                button("新增", e -> userDialog(null)),
                button("修改", e -> selected(table, this::userDialog)),
                button("删除", e -> selected(table, row -> { service.deleteUser(toInt(row.get("用户ID"))); info("已删除用户"); }))
        )));
        tabs.addTab("教室管理", tablePanel(service::classrooms, table -> List.of(
                button("新增", e -> classroomDialog(null)),
                button("修改", e -> selected(table, this::classroomDialog)),
                button("删除", e -> selected(table, row -> { service.deleteClassroom(toInt(row.get("教室ID"))); info("已删除教室"); }))
        )));
        tabs.addTab("系统数据统计", tablePanel(service::systemStats, null));
        tabs.addTab("签到成绩统计", tablePanel(service::courseCheckinStats, null));
    }

    /**
     * 创建通用表格页。
     *
     * @param loader 查询数据的方法引用。
     * @param toolbarFactory 可选工具栏按钮工厂，不同模块用它添加新增、修改、删除等按钮。
     */
    private JPanel tablePanel(Supplier<List<Map<String, Object>>> loader, ToolbarFactory toolbarFactory) {
        MapTableModel model = new MapTableModel();
        JTable table = new JTable(model);
        Runnable refresh = () -> model.setRows(loader.get());
        refresh.run();
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(button("刷新", e -> refresh.run()));
        if (toolbarFactory != null) toolbarFactory.buttons(table).forEach(top::add);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    /** 创建学生座位签到页，学生先选择排课，再打开座位图签到。 */
    private JPanel studentSeatPanel(String sno) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        MapTableModel model = new MapTableModel();
        JTable table = new JTable(model);
        Runnable refresh = () -> model.setRows(service.sessionsForStudent(sno));
        refresh.run();
        JButton checkin = button("选择排课并座位签到", e -> selected(table, row -> seatDialog(toInt(row.get("排课ID")), sno)));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(button("刷新", e -> refresh.run()));
        top.add(checkin);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    /**
     * 打开座位可视化窗口。
     *
     * <p>旧版座位图直接在 DashboardFrame 中手工创建按钮。现在改为使用 SeatGridPanel，
     * 让座位颜色、图例、点击签到、定时刷新等逻辑集中在独立组件中，便于后续扩展。</p>
     *
     * @param sessionId 排课 ID，用于读取教室布局和签到记录。
     * @param sno 学号；为 null 时表示教师只查看座位图，不执行签到。
     */
    private void seatDialog(int sessionId, String sno) {
        JDialog dialog = new JDialog(this, "座位可视化 - 排课 " + sessionId, true);
        SeatGridPanel seatGridPanel = new SeatGridPanel(service, sessionId, sno);
        dialog.add(seatGridPanel, BorderLayout.CENTER);
        dialog.setSize(900, 650);
        dialog.setLocationRelativeTo(this);

        // 关闭窗口时停止座位图自动刷新，避免后台 Timer 继续运行。
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent event) {
                seatGridPanel.stopAutoRefresh();
            }

            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                seatGridPanel.stopAutoRefresh();
            }
        });
        dialog.setVisible(true);
    }

    /** 打开某次排课的签到记录窗口，教师可在这里修改签到状态。 */
    private void recordsDialog(int sessionId) {
        JDialog dialog = new JDialog(this, "签到记录管理 - 排课 " + sessionId, true);
        MapTableModel model = new MapTableModel();
        JTable table = new JTable(model);
        Runnable refresh = () -> model.setRows(service.recordsBySession(sessionId));
        refresh.run();
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(button("刷新", e -> refresh.run()));
        top.add(button("修改状态", e -> selected(table, row -> {
            String value = JOptionPane.showInputDialog(this, "状态: 0缺勤 1正常 2迟到 3早退 4病假 5事假", row.get("状态"));
            if (value != null) { service.updateStatus(toInt(row.get("记录ID")), Integer.parseInt(value)); refresh.run(); }
        })));
        dialog.add(top, BorderLayout.NORTH);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.setSize(850, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /** 新增或修改课程的表单弹窗。 */
    private void courseDialog(Map<String, Object> row) {
        JTextField cno = field(row, "课程号"); JTextField name = field(row, "课程名"); JTextField cpno = field(row, "先修课"); JTextField credit = field(row, "学分");
        if (confirm(form("课程号", cno, "课程名", name, "先修课", cpno, "学分", credit))) {
            if (row == null) service.addCourse(cno.getText(), name.getText(), cpno.getText(), new BigDecimal(credit.getText()));
            else service.updateCourse(cno.getText(), name.getText(), cpno.getText(), new BigDecimal(credit.getText()));
        }
    }

    /** 新增或修改教室的表单弹窗。 */
    private void classroomDialog(Map<String, Object> row) {
        JTextField building = field(row, "教学楼"); JTextField roomNo = field(row, "教室"); JTextField rows = field(row, "行数"); JTextField cols = field(row, "列数");
        if (confirm(form("教学楼", building, "教室", roomNo, "行数", rows, "列数", cols))) {
            if (row == null) service.addClassroom(building.getText(), roomNo.getText(), Integer.parseInt(rows.getText()), Integer.parseInt(cols.getText()));
            else service.updateClassroom(toInt(row.get("教室ID")), building.getText(), roomNo.getText(), Integer.parseInt(rows.getText()), Integer.parseInt(cols.getText()));
        }
    }

    /**
     * 新增或修改系统用户的表单弹窗。
     *
     * <p>当角色填写 0 时表示学生，关联 ID 会作为 student.Sno 使用；如果关联 ID 留空，
     * 服务层会默认使用用户名作为学号，并同步写入 student 表，保证学生可以选课。</p>
     */
    private void userDialog(Map<String, Object> row) {
        JTextField username = field(row, "用户名"); JTextField role = field(row, "角色"); JTextField name = field(row, "姓名"); JTextField refId = field(row, "关联ID"); JPasswordField pwd = new JPasswordField(15);
        JPanel form = row == null ? form("用户名", username, "初始密码", pwd, "角色(0学生/1教师/2管理员)", role, "姓名", name, "关联ID/学生学号", refId) : form("用户名", username, "角色(0学生/1教师/2管理员)", role, "姓名", name, "关联ID/学生学号", refId);
        if (confirm(form)) {
            if (row == null) service.addUser(username.getText(), new String(pwd.getPassword()), Integer.parseInt(role.getText()), name.getText(), refId.getText());
            else service.updateUser(toInt(row.get("用户ID")), username.getText(), Integer.parseInt(role.getText()), name.getText(), refId.getText());
        }
    }

    /** 新增或修改排课的表单弹窗。 */
    private void sessionDialog(Map<String, Object> row) {
        JTextField cno = field(row, "课程号"); JTextField roomId = field(row, "教室ID"); JTextField teacherId = field(row, "教师ID"); JTextField start = field(row, "开始时间"); JTextField end = field(row, "结束时间");
        if (row == null) { start.setText("2026-06-24 08:00:00"); end.setText("2026-06-24 10:00:00"); }
        if (confirm(form("课程号", cno, "教室ID", roomId, "教师ID", teacherId, "开始时间", start, "结束时间", end))) {
            LocalDateTime st = LocalDateTime.parse(start.getText(), DATE_TIME), et = LocalDateTime.parse(end.getText(), DATE_TIME);
            if (row == null) service.addSession(cno.getText(), Integer.parseInt(roomId.getText()), Integer.parseInt(teacherId.getText()), st, et);
            else service.updateSession(toInt(row.get("排课ID")), cno.getText(), Integer.parseInt(roomId.getText()), Integer.parseInt(teacherId.getText()), st, et);
        }
    }

    private JTextField field(Map<String, Object> row, String key) { return new JTextField(row == null || row.get(key) == null ? "" : String.valueOf(row.get(key)), 18); }
    private JPanel form(Object... pairs) { JPanel p = new JPanel(new GridLayout(0, 2, 8, 8)); for (int i=0;i<pairs.length;i+=2) { p.add(new JLabel(String.valueOf(pairs[i]))); p.add((Component) pairs[i+1]); } return p; }
    private boolean confirm(JPanel p) { return JOptionPane.showConfirmDialog(this, p, "编辑", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION; }
    private JButton button(String text, java.awt.event.ActionListener l) { JButton b = new JButton(text); b.addActionListener(l); return b; }
    private void selected(JTable table, RowAction action) { int row = table.getSelectedRow(); if (row < 0) { error("请先选择一行"); return; } action.accept(((MapTableModel) table.getModel()).rowAt(table.convertRowIndexToModel(row))); }
    private int toInt(Object value) { return Integer.parseInt(String.valueOf(value)); }
    private void info(String msg) { JOptionPane.showMessageDialog(this, msg); }
    private void error(String msg) { JOptionPane.showMessageDialog(this, msg, "提示", JOptionPane.WARNING_MESSAGE); }

    private interface ToolbarFactory { List<JButton> buttons(JTable table); }
    private interface RowAction { void accept(Map<String, Object> row); }
}