package com.ruoyi.salary.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 薪酬标准表结构修复工具
 * 提供简单的Web接口，用户可以通过访问URL来执行表结构修复
 */
@RestController
@RequestMapping("/salary/fix")
public class SalaryTableFixer {

    @Autowired
    private DataSource dataSource;

    /**
     * 修复薪酬标准表结构
     * 访问URL: /salary/fix/table
     */
    @GetMapping("/table")
    public String fixSalaryTable() {
        Connection conn = null;
        Statement stmt = null;
        StringBuilder result = new StringBuilder();

        try {
            // 获取数据库连接
            conn = dataSource.getConnection();
            stmt = conn.createStatement();
            conn.setAutoCommit(false);

            // 检查并添加version列
            if (!columnExists(conn, "salary_standard", "version")) {
                stmt.executeUpdate("ALTER TABLE salary_standard ADD COLUMN version VARCHAR(50) COMMENT '版本号'");
                result.append("成功添加version列\n");
            } else {
                result.append("version列已存在\n");
            }

            // 检查并添加create_by列
            if (!columnExists(conn, "salary_standard", "create_by")) {
                stmt.executeUpdate("ALTER TABLE salary_standard ADD COLUMN create_by VARCHAR(64) DEFAULT '' COMMENT '创建者'");
                result.append("成功添加create_by列\n");
            } else {
                result.append("create_by列已存在\n");
            }

            // 检查并添加create_time列
            if (!columnExists(conn, "salary_standard", "create_time")) {
                stmt.executeUpdate("ALTER TABLE salary_standard ADD COLUMN create_time DATETIME COMMENT '创建时间'");
                result.append("成功添加create_time列\n");
            } else {
                result.append("create_time列已存在\n");
            }

            // 检查并添加update_by列
            if (!columnExists(conn, "salary_standard", "update_by")) {
                stmt.executeUpdate("ALTER TABLE salary_standard ADD COLUMN update_by VARCHAR(64) DEFAULT '' COMMENT '更新者'");
                result.append("成功添加update_by列\n");
            } else {
                result.append("update_by列已存在\n");
            }

            // 检查并添加update_time列
            if (!columnExists(conn, "salary_standard", "update_time")) {
                stmt.executeUpdate("ALTER TABLE salary_standard ADD COLUMN update_time DATETIME COMMENT '更新时间'");
                result.append("成功添加update_time列\n");
            } else {
                result.append("update_time列已存在\n");
            }

            // 提交事务
            conn.commit();
            result.append("数据库表结构修复成功！");

        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException se) {
                se.printStackTrace();
            }
            result.append("数据库表结构修复失败：" + e.getMessage());
            e.printStackTrace();
        } finally {
            // 关闭资源
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException se) {
                se.printStackTrace();
            }
        }

        return result.toString();
    }

    /**
     * 检查表中是否存在指定列
     */
    private boolean columnExists(Connection conn, String tableName, String columnName) throws SQLException {
        ResultSet rs = null;
        try {
            rs = conn.getMetaData().getColumns(null, null, tableName, columnName);
            return rs.next();
        } finally {
            if (rs != null) {
                rs.close();
            }
        }
    }
}