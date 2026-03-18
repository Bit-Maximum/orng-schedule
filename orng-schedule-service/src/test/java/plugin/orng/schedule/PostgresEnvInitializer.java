package plugin.orng.schedule;

import java.sql.*;

import lombok.extern.slf4j.*;
import org.springframework.context.*;
import org.springframework.core.env.*;
import org.testcontainers.containers.*;

@Slf4j
public class PostgresEnvInitializer
    implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static PostgreSQLContainer<?> postgres;

    private static String dsUrl;

    private static String dsUsername;

    private static String dsPassword;

    public static String url() {
        return dsUrl;
    }

    public static String username() {
        return dsUsername;
    }

    public static String password() {
        return dsPassword;
    }

    private static boolean isDatabaseAvailable(String url, String username, String password) {
        try (Connection c = DriverManager.getConnection(url, username, password)) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        Environment env = context.getEnvironment();

        String url = env.getProperty("spring.datasource.url");
        String username = env.getProperty("spring.datasource.username");
        String password = env.getProperty("spring.datasource.password");

        if (isDatabaseAvailable(url, username, password)) {
            dsUrl = url;
            dsUsername = username;
            dsPassword = password;
            log.info("Found local database: {}", url);
        } else {
            postgres = new PostgreSQLContainer<>("postgres:18-alpine")
                .withDatabaseName("orng")
                .withUsername("orng")
                .withPassword("orng");
            postgres.start();

            dsUrl = postgres.getJdbcUrl();
            dsUsername = postgres.getUsername();
            dsPassword = postgres.getPassword();

            log.warn("Local database not found. Started testcontainer: {}", dsUrl);
        }
    }

}
