package com.stardust;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class FixTableTest {

    @Test
    public void createTable() {
        String url = "jdbc:mysql://localhost:3306/stardust_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "123456";

        String sql = "CREATE TABLE IF NOT EXISTS learn_course_group (" +
                "    id VARCHAR(36) NOT NULL PRIMARY KEY," +
                "    course_id VARCHAR(36) NOT NULL COMMENT '课程ID'," +
                "    group_id VARCHAR(36) NOT NULL COMMENT '班级ID'," +
                "    INDEX idx_course_id (course_id)," +
                "    INDEX idx_group_id (group_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程班级关联表';";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Table learn_course_group created successfully or already exists.");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to create table", e);
        }
    }
}
