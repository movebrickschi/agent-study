package io.github.movebrickschi.agent.study.tools;

import dev.langchain4j.agent.tool.Tool;

import java.sql.*;

public class SqlOptimizationTools {

    private Connection getConnection() throws SQLException {
        // 替换为你的数据库连接信息
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/gnomic_ai", "test", "test");
    }

    @Tool("获取指定表的结构信息，包括列名、类型和现有的索引")
    public String getTableSchema(String tableName) {
        StringBuilder schema = new StringBuilder();
        try (Connection conn = getConnection()) {
            // 获取列信息
            ResultSet columns = conn.getMetaData().getColumns(null, null, tableName, null);
            schema.append("表名: ").append(tableName).append("\n列信息:\n");
            while (columns.next()) {
                schema.append("- ").append(columns.getString("COLUMN_NAME"))
                        .append(" (").append(columns.getString("TYPE_NAME")).append(")\n");
            }
            // 获取索引信息
            ResultSet indexes = conn.getMetaData().getIndexInfo(null, null, tableName, false, false);
            schema.append("现有索引:\n");
            while (indexes.next()) {
                schema.append("- ").append(indexes.getString("INDEX_NAME"))
                        .append(" (").append(indexes.getString("COLUMN_NAME")).append(")\n");
            }
        } catch (SQLException e) {
            return "获取架构失败: " + e.getMessage();
        }
        return schema.toString();
    }

    @Tool("获取 SQL 的执行计划 (EXPLAIN 结果)")
    public String getExplainPlan(String sql) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("EXPLAIN " + sql);
            StringBuilder plan = new StringBuilder("执行计划:\n");
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    plan.append(metaData.getColumnName(i)).append(": ").append(rs.getString(i)).append(" | ");
                }
                plan.append("\n");
            }
            return plan.toString();
        } catch (SQLException e) {
            return "获取执行计划失败: " + e.getMessage();
        }
    }
}