package com.java.fashionshop.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Database Initializer
 * Tự động tạo database nếu chưa tồn tại
 * Sử dụng BeanFactoryPostProcessor để chạy trước khi Hibernate khởi tạo
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
@Configuration
@Slf4j
public class DatabaseInitializer implements BeanFactoryPostProcessor, PriorityOrdered {

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${fashionshop.database.name:FashionShopDB1}")
    private String databaseName;

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        initializeDatabase();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private void initializeDatabase() {
        // Connection string to master database
        String masterUrl = "jdbc:sqlserver://localhost:1433;encrypt=true;trustServerCertificate=true";
        
        try (Connection conn = DriverManager.getConnection(masterUrl, username, password)) {
            log.info("🔌 Connected to SQL Server master database successfully");
            
            Statement stmt = conn.createStatement();
            
            // Check if database exists
            String checkDbQuery = String.format(
                "SELECT database_id FROM sys.databases WHERE name = '%s'", 
                databaseName
            );
            
            ResultSet rs = stmt.executeQuery(checkDbQuery);
            
            if (!rs.next()) {
                // Database doesn't exist, create it
                log.info("📦 Database '{}' not found. Creating...", databaseName);
                
                String createDbQuery = String.format("CREATE DATABASE [%s]", databaseName);
                stmt.execute(createDbQuery);
                
                log.info("✅ Database '{}' created successfully!", databaseName);
                
                // Wait a moment for database to be fully created
                Thread.sleep(2000);
                
                // Set recovery model to SIMPLE (optional, for development)
                stmt.execute(String.format(
                    "ALTER DATABASE [%s] SET RECOVERY SIMPLE", 
                    databaseName
                ));
                
            } else {
                log.info("✅ Database '{}' already exists", databaseName);
            }
            
            rs.close();
            stmt.close();
            
            log.info("🚀 Database initialization completed. Application will now start with '{}'", databaseName);
            
        } catch (Exception e) {
            log.error("❌ Failed to initialize database: {}", e.getMessage());
            log.warn("⚠️ Continuing with application startup. Database may already exist or user may not have permission to create databases.");
        }
    }
}
