package com.gym.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
@Order(1)
public class SchemaMigrationRunner implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    public SchemaMigrationRunner(JdbcTemplate jdbcTemplate, DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS membership_plan (id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(50) NOT NULL, membership_type VARCHAR(20) NOT NULL, duration_days INT NOT NULL, price DECIMAL(10,2) NOT NULL, enabled TINYINT(1) NOT NULL DEFAULT 1, description VARCHAR(255), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        addColumnIfMissing("membership_upgrade_request", "plan_id", "ALTER TABLE membership_upgrade_request ADD COLUMN plan_id BIGINT NULL");
        addColumnIfMissing("course", "charge_type", "ALTER TABLE course ADD COLUMN charge_type VARCHAR(20) NOT NULL DEFAULT 'FREE'");
        addColumnIfMissing("course", "price", "ALTER TABLE course ADD COLUMN price DECIMAL(10,2) NOT NULL DEFAULT 0");
        addColumnIfMissing("coach", "user_id", "ALTER TABLE coach ADD COLUMN user_id BIGINT NULL");
        addColumnIfMissing("course", "creator_user_id", "ALTER TABLE course ADD COLUMN creator_user_id BIGINT NULL");
        addColumnIfMissing("course", "approval_status", "ALTER TABLE course ADD COLUMN approval_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED'");
        addColumnIfMissing("course", "review_by", "ALTER TABLE course ADD COLUMN review_by BIGINT NULL");
        addColumnIfMissing("course", "review_time", "ALTER TABLE course ADD COLUMN review_time TIMESTAMP NULL");
        addColumnIfMissing("course", "review_remark", "ALTER TABLE course ADD COLUMN review_remark VARCHAR(255) NULL");
    }

    private void addColumnIfMissing(String tableName, String columnName, String ddl) throws SQLException {
        if (columnExists(tableName, columnName)) {
            return;
        }
        jdbcTemplate.execute(ddl);
    }

    private boolean columnExists(String tableName, String columnName) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            if (hasColumn(metaData, connection.getCatalog(), tableName, columnName)) {
                return true;
            }
            return hasColumn(metaData, connection.getCatalog(), tableName.toUpperCase(), columnName.toUpperCase())
                    || hasColumn(metaData, connection.getCatalog(), tableName.toLowerCase(), columnName.toLowerCase());
        }
    }

    private boolean hasColumn(DatabaseMetaData metaData, String catalog, String tableName, String columnName) throws SQLException {
        try (ResultSet resultSet = metaData.getColumns(catalog, null, tableName, columnName)) {
            return resultSet.next();
        }
    }
}
