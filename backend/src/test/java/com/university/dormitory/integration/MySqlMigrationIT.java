package com.university.dormitory.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

class MySqlMigrationIT {
    @Test void migratesSchemaAndCreatesConcurrencyConstraints() throws Exception {
        String url = System.getenv("DMS_TEST_DB_URL");
        String username = System.getenv("DMS_TEST_DB_USERNAME");
        String password = System.getenv("DMS_TEST_DB_PASSWORD");
        assumeTrue(notBlank(url) && notBlank(username) && password != null,
                "需要 DMS_TEST_DB_URL / DMS_TEST_DB_USERNAME / DMS_TEST_DB_PASSWORD 才运行真实 MySQL 集成测试");
        Flyway flyway = Flyway.configure().dataSource(url, username, password).locations("classpath:db/migration").load();
        assertThat(flyway.migrate().success).isTrue();
        try (Connection connection = DriverManager.getConnection(url, username, password);
             Statement statement = connection.createStatement()) {
            assertThat(indexExists(statement, "accommodation_record", "uk_accommodation_student_active")).isTrue();
            assertThat(indexExists(statement, "accommodation_record", "uk_accommodation_bed_active")).isTrue();
            assertThat(tableExists(statement, "utility_reading")).isTrue();
            assertThat(tableExists(statement, "utility_alert")).isTrue();
        }
    }

    private boolean tableExists(Statement statement, String table) throws Exception {
        try (ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='" + table + "'")) {
            result.next();
            return result.getInt(1) == 1;
        }
    }
    private boolean indexExists(Statement statement, String table, String index) throws Exception {
        try (ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='" + table + "' AND index_name='" + index + "'")) {
            result.next();
            return result.getInt(1) > 0;
        }
    }
    private boolean notBlank(String value) { return value != null && !value.isBlank(); }
}
