package com.checkin.ui;

import com.checkin.domain.CheckinStatus;
import com.checkin.service.AppService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 教室座位可视化面板。
 *
 * <p>该组件负责把教室行列布局渲染成一组“桌子按钮”：不同签到状态使用不同颜色，
 * 学生端可以点击空座进行签到，教师端传入空学号时只查看座位占用与签到状态。
 * 组件内部使用 Swing Timer 定时刷新记录，实现接近即时的状态显示。</p>
 */
public class SeatGridPanel extends JPanel {
    /** 业务服务，用于读取教室布局、签到记录和提交学生签到。 */
    private final AppService service;
    /** 当前查看或签到的排课 ID。 */
    private final int sessionId;
    /** 学生学号；为 null 时表示教师查看模式，座位按钮不可签到。 */
    private final String sno;
    /** 展示所有座位按钮的网格容器。 */
    private final JPanel gridPanel = new JPanel();
    /** 提示当前刷新状态和操作模式。 */
    private final JLabel statusLabel = new JLabel();
    /** 定时刷新器，每隔数秒重新读取签到记录。 */
    private final Timer refreshTimer;

    public SeatGridPanel(AppService service, int sessionId, String sno) {
        this.service = service;
        this.sessionId = sessionId;
        this.sno = sno;
        setLayout(new BorderLayout(8, 8));
        add(buildToolbar(), BorderLayout.NORTH);
        add(new JScrollPane(gridPanel), BorderLayout.CENTER);
        add(buildLegend(), BorderLayout.SOUTH);

        // 每 3 秒刷新一次座位状态，教师端查看时可以看到学生签到后的最新颜色。
        refreshTimer = new Timer(3000, event -> refreshSeats());
        refreshTimer.start();
        refreshSeats();
    }

    /**
     * 创建顶部工具栏，提供手动刷新和模式提示。
     */
    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("立即刷新");
        refreshButton.addActionListener(event -> refreshSeats());
        statusLabel.setText(sno == null ? "教师查看模式：不同颜色表示学生签到状态" : "学生签到模式：点击空座完成签到");
        toolbar.add(refreshButton);
        toolbar.add(statusLabel);
        return toolbar;
    }

    /**
     * 创建颜色图例，让用户知道每种颜色代表什么签到状态。
     */
    private JPanel buildLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (CheckinStatus status : CheckinStatus.values()) {
            JLabel item = new JLabel("  " + status.getDisplayName() + "  ");
            item.setOpaque(true);
            item.setBackground(status.getColor());
            item.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            legend.add(item);
        }
        return legend;
    }

    /**
     * 从数据库重新读取教室布局和签到记录，并重绘座位按钮。
     */
    public final void refreshSeats() {
        int rows = service.layoutRows(sessionId);
        int cols = service.layoutCols(sessionId);
        List<Map<String, Object>> records = service.recordsBySession(sessionId);

        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(rows, cols, 8, 8));
        for (int row = 1; row <= rows; row++) {
            for (int col = 1; col <= cols; col++) {
                gridPanel.add(createSeatButton(row, col, records));
            }
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    /**
     * 创建单个座位按钮。
     *
     * @param row 座位行号。
     * @param col 座位列号。
     * @param records 当前排课的签到记录列表。
     * @return 已设置颜色、文字和点击事件的座位按钮。
     */
    private JButton createSeatButton(int row, int col, List<Map<String, Object>> records) {
        Map<String, Object> record = findRecord(row, col, records);
        CheckinStatus status = record == null ? CheckinStatus.EMPTY : CheckinStatus.fromCode(toInt(record.get("状态")));
        JButton button = new JButton(buildSeatText(row, col, record, status));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setVerticalAlignment(SwingConstants.CENTER);
        button.setOpaque(true);
        button.setBackground(status.getColor());
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        button.setToolTipText(status.getDisplayName());

        // 只有学生端、且座位为空时，点击按钮才会提交签到。
        button.setEnabled(sno != null && record == null);
        button.addActionListener(event -> signIn(row, col));
        return button;
    }

    /**
     * 查找指定行列是否已有签到记录。
     */
    private Map<String, Object> findRecord(int row, int col, List<Map<String, Object>> records) {
        return records.stream()
                .filter(record -> toInt(record.get("座位行")) == row && toInt(record.get("座位列")) == col)
                .findFirst()
                .orElse(null);
    }

    /**
     * 根据座位状态拼接按钮文本，使用 HTML 换行显示座位号、学生姓名和状态。
     */
    private String buildSeatText(int row, int col, Map<String, Object> record, CheckinStatus status) {
        if (record == null) {
            return "<html><center>桌 " + row + "-" + col + "<br>空座</center></html>";
        }
        Object name = Objects.toString(record.get("姓名"), "未知");
        return "<html><center>桌 " + row + "-" + col + "<br>" + name + "<br>" + status.getDisplayName() + "</center></html>";
    }

    /**
     * 学生点击座位后执行签到，并在成功后立即刷新座位颜色和文字。
     */
    private void signIn(int row, int col) {
        try {
            service.checkin(sessionId, sno, row, col);
            JOptionPane.showMessageDialog(this, "签到成功");
            refreshSeats();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "签到失败", JOptionPane.WARNING_MESSAGE);
            refreshSeats();
        }
    }

    /**
     * 停止定时刷新，避免关闭弹窗后 Timer 继续运行造成资源泄漏。
     */
    public void stopAutoRefresh() {
        refreshTimer.stop();
    }

    /**
     * 将数据库返回的数字对象转换为 int。
     */
    private int toInt(Object value) {
        return Integer.parseInt(String.valueOf(value));
    }
}