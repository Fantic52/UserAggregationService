package com.test.task.useraggregatingservice;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.DriverManager;
import java.sql.SQLException;

@Testcontainers
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class AbstractIntegrationTest {

    @Container
    protected static final PostgreSQLContainer<?> POSTGRES_ONE =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("userdb1")
                    .withUsername("testuser")
                    .withPassword("testpass");

    @Container
    protected static final PostgreSQLContainer<?> POSTGRES_TWO =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("userdb2")
                    .withUsername("testuser")
                    .withPassword("testpass");

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        POSTGRES_ONE.start();
        POSTGRES_TWO.start();

        registry.add("application.db.data-sources[0].url", POSTGRES_ONE::getJdbcUrl);
        registry.add("application.db.data-sources[0].user", POSTGRES_ONE::getUsername);
        registry.add("application.db.data-sources[0].password", POSTGRES_ONE::getPassword);
        registry.add("application.db.data-sources[0].name", () -> "data-base-1");
        registry.add("application.db.data-sources[0].table", () -> "users");
        registry.add("application.db.data-sources[0].mapping.id", () -> "user_id");
        registry.add("application.db.data-sources[0].mapping.username", () -> "login");
        registry.add("application.db.data-sources[0].mapping.name", () -> "first_name");
        registry.add("application.db.data-sources[0].mapping.surname", () -> "last_name");

        registry.add("application.db.data-sources[1].url", POSTGRES_TWO::getJdbcUrl);
        registry.add("application.db.data-sources[1].user", POSTGRES_TWO::getUsername);
        registry.add("application.db.data-sources[1].password", POSTGRES_TWO::getPassword);
        registry.add("application.db.data-sources[1].name", () -> "data-base-2");
        registry.add("application.db.data-sources[1].table", () -> "user_table");
        registry.add("application.db.data-sources[1].mapping.id", () -> "ldap_login");
        registry.add("application.db.data-sources[1].mapping.username", () -> "ldap_login");
        registry.add("application.db.data-sources[1].mapping.name", () -> "name");
        registry.add("application.db.data-sources[1].mapping.surname", () -> "surname");
    }

    @BeforeAll
    void setupDatabases() throws Exception {
        initDatabase(POSTGRES_ONE.getJdbcUrl(), POSTGRES_ONE.getUsername(), POSTGRES_ONE.getPassword(),
                """
                        CREATE TABLE users (
                            user_id SERIAL PRIMARY KEY,
                            login VARCHAR(100) NOT NULL UNIQUE,
                            first_name VARCHAR(100),
                            last_name VARCHAR(100),
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                        );
                        INSERT INTO users (login, first_name, last_name)
                        VALUES ('jsmith', 'John', 'Smith'),
                               ('adoe', 'Alice', 'Doe'),
                               ('mjones', 'Mary', 'Jones');
                        """
        );

        initDatabase(POSTGRES_TWO.getJdbcUrl(), POSTGRES_TWO.getUsername(), POSTGRES_TWO.getPassword(),
                """
                        CREATE TABLE user_table (
                            ldap_login VARCHAR(100) PRIMARY KEY,
                            name VARCHAR(100),
                            surname VARCHAR(100)
                        );
                        INSERT INTO user_table (ldap_login, name, surname)
                        VALUES ('bwhite', 'Bob', 'White'),
                               ('kgreen', 'Kate', 'Green'),
                               ('rblack', 'Robert', 'Black');
                        """
        );
    }

    private void initDatabase(String url, String username, String password, String sql) throws SQLException {
        try (var conn = DriverManager.getConnection(url, username, password);
             var stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }
}
