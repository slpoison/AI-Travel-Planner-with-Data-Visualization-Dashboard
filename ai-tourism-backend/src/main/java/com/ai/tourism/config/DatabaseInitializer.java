package com.ai.tourism.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        System.out.println("开始检查和初始化数据库表...");
        initializeDatabase();
        resetAdminPassword();
        System.out.println("数据库表检查和初始化完成！");
    }

    private void resetAdminPassword() {
        try {
            String newPassword = "123456";
            String hashedPassword = passwordEncoder.encode(newPassword);
            String sql = "UPDATE sys_user SET password = ? WHERE username = 'admin'";
            int updated = jdbcTemplate.update(sql, hashedPassword);
            if (updated > 0) {
                System.out.println("管理员密码已重置为: " + newPassword);
            }
        } catch (Exception e) {
            System.out.println("重置密码时出错: " + e.getMessage());
        }
    }

    private void initializeDatabase() {
        try {
            List<String> sqlStatements = loadSqlFile("init.sql");

            for (String sql : sqlStatements) {
                if (sql.trim().isEmpty() || sql.trim().startsWith("--")) {
                    continue;
                }
                try {
                    jdbcTemplate.execute(sql);
                } catch (Exception e) {
                    if (sql.contains("CREATE TABLE IF NOT EXISTS") ||
                        sql.contains("INSERT IGNORE") ||
                        sql.contains("INSERT INTO")) {
                        System.out.println("表已存在或数据已插入，跳过: " + e.getMessage());
                    } else {
                        System.out.println("执行SQL时出错: " + e.getMessage());
                    }
                }
            }

            List<String> addMissingStatements = loadSqlFile("add_missing_tables.sql");
            for (String sql : addMissingStatements) {
                if (sql.trim().isEmpty() || sql.trim().startsWith("--")) {
                    continue;
                }
                try {
                    jdbcTemplate.execute(sql);
                } catch (Exception e) {
                    if (sql.contains("CREATE TABLE IF NOT EXISTS") ||
                        sql.contains("INSERT IGNORE") ||
                        sql.contains("INSERT INTO")) {
                        System.out.println("补充表已存在或数据已插入，跳过: " + e.getMessage());
                    } else {
                        System.out.println("执行补充SQL时出错: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("数据库初始化过程中出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private List<String> loadSqlFile(String fileName) throws Exception {
        List<String> statements = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(fileName);
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder currentStatement = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                
                currentStatement.append(line).append(" ");
                
                if (line.endsWith(";")) {
                    statements.add(currentStatement.toString());
                    currentStatement = new StringBuilder();
                }
            }
            
            if (currentStatement.length() > 0) {
                statements.add(currentStatement.toString());
            }
        }
        
        return statements;
    }
}
