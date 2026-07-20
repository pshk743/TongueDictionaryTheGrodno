package regionaltourism.culture.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class CultureDatabaseInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        Environment environment = context.getEnvironment();
        if (!environment.getProperty("culture.database.auto-create", Boolean.class, true)) {
            return;
        }

        String databaseUrl = environment.getRequiredProperty("spring.datasource.url");
        String username = environment.getRequiredProperty("spring.datasource.username");
        String password = environment.getRequiredProperty("spring.datasource.password");
        URI uri = URI.create(databaseUrl.substring("jdbc:".length()));
        String databaseName = uri.getPath().substring(1);
        if (!databaseUrl.startsWith("jdbc:postgresql://") || !databaseName.matches("[A-Za-z0-9_]+")) {
            throw new IllegalStateException("Automatic database creation requires a PostgreSQL JDBC URL with a database name");
        }

        try (Connection ignored = DriverManager.getConnection(databaseUrl, username, password)) {
            return;
        } catch (SQLException exception) {
            if (!"3D000".equals(exception.getSQLState())) {
                throw new IllegalStateException("Cannot connect to PostgreSQL; start the database server first", exception);
            }
        }

        String host = uri.getHost();
        if (host == null) {
            throw new IllegalStateException("PostgreSQL JDBC URL must contain a host");
        }
        String hostAndPort = host.contains(":") ? "[" + host + "]" : host;
        if (uri.getPort() != -1) {
            hostAndPort += ":" + uri.getPort();
        }
        String adminUrl = "jdbc:postgresql://" + hostAndPort + "/postgres";

        try (Connection connection = DriverManager.getConnection(adminUrl, username, password);
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE \"" + databaseName + "\"");
        } catch (SQLException exception) {
            if (!"42P04".equals(exception.getSQLState())) {
                throw new IllegalStateException("Cannot create database " + databaseName
                        + "; the PostgreSQL user needs CREATEDB permission", exception);
            }
        }
    }
}
