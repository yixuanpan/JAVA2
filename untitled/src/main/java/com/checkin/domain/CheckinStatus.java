package com.checkin.domain;

import java.awt.Color;

/**
 * 签到状态枚举。
 *
 * <p>数据库 checkin_record.Status 字段使用数字保存签到状态。该枚举把数字状态、
 * 中文显示名称和座位图颜色集中管理，避免 UI 代码中散落大量 magic number 和颜色常量。</p>
 */
public enum CheckinStatus {
    ABSENT(0, "缺勤", new Color(220, 220, 220)),
    NORMAL(1, "正常", new Color(91, 192, 124)),
    LATE(2, "迟到", new Color(255, 193, 7)),
    LEAVE_EARLY(3, "早退", new Color(255, 152, 0)),
    SICK_LEAVE(4, "病假", new Color(91, 192, 222)),
    PERSONAL_LEAVE(5, "事假", new Color(156, 136, 255)),
    EMPTY(-1, "空座", new Color(245, 245, 245));

    /** 数据库中保存的状态编码；EMPTY 是界面虚拟状态，不写入数据库。 */
    private final int code;
    /** 展示在按钮和图例中的中文名称。 */
    private final String displayName;
    /** 座位按钮背景色，用不同颜色直观区分签到状态。 */
    private final Color color;

    CheckinStatus(int code, String displayName, Color color) {
        this.code = code;
        this.displayName = displayName;
        this.color = color;
    }

    public int getCode() { return code; }
    public String getDisplayName() { return displayName; }
    public Color getColor() { return color; }

    /**
     * 将数据库中的数字状态转换为枚举。
     *
     * @param code checkin_record.Status 字段值。
     * @return 对应签到状态；未知值默认按缺勤展示，避免界面崩溃。
     */
    public static CheckinStatus fromCode(int code) {
        for (CheckinStatus status : values()) {
            if (status.code == code) return status;
        }
        return ABSENT;
    }
}