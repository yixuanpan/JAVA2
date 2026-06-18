package com.checkin.ui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 通用 Map 表格模型。
 *
 * <p>MyBatis 查询很多返回 List&lt;Map&lt;String,Object&gt;&gt;。该模型把 Map 的 key 当成列名，
 * 把 Map 的 value 当成单元格值，从而让不同业务列表都能复用同一个 JTable 模型。</p>
 */
public class MapTableModel extends AbstractTableModel {
    /** 表格行数据，每个 Map 表示一行。 */
    private List<Map<String, Object>> rows = new ArrayList<>();
    /** 表格列名，来自第一行 Map 的 key。 */
    private List<String> columns = new ArrayList<>();

    /** 替换表格数据，并通知 JTable 重新绘制表头和内容。 */
    public void setRows(List<Map<String, Object>> rows) {
        this.rows = rows == null ? new ArrayList<>() : rows;
        this.columns = this.rows.isEmpty() ? new ArrayList<>() : new ArrayList<>(this.rows.get(0).keySet());
        fireTableStructureChanged();
    }

    /** 获取指定行对应的完整 Map，供按钮操作读取主键。 */
    public Map<String, Object> rowAt(int rowIndex) { return rows.get(rowIndex); }
    public Object valueAt(int rowIndex, String column) { return rows.get(rowIndex).get(column); }
    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.size(); }
    @Override public String getColumnName(int column) { return columns.get(column); }
    @Override public Object getValueAt(int rowIndex, int columnIndex) { return rows.get(rowIndex).get(columns.get(columnIndex)); }
}