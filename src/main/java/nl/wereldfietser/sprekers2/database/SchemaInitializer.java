package nl.wereldfietser.sprekers2.database;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class SchemaInitializer {

    private static final String SCHEMA_RESOURCE = "/database/mysql/V1__sprekers_schema.sql";

    private final ConnectionFactory connectionFactory;

    public SchemaInitializer(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void initialize() {
        List<String> statements = loadStatements();
        try (Connection connection = connectionFactory.openConnection();
             Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Kon de sprekersdatabase niet initialiseren.", exception);
        }
    }

    static List<String> parseStatements(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String line : script.split("\\R")) {
            String trimmedLine = line.trim();
            if (trimmedLine.isEmpty() || trimmedLine.startsWith("--")) {
                continue;
            }

            current.append(line).append('\n');
            if (trimmedLine.endsWith(";")) {
                String statement = current.toString().trim();
                statements.add(statement.substring(0, statement.length() - 1));
                current.setLength(0);
            }
        }

        String remainder = current.toString().trim();
        if (!remainder.isEmpty()) {
            statements.add(remainder);
        }

        return statements;
    }

    private List<String> loadStatements() {
        InputStream inputStream = SchemaInitializer.class.getResourceAsStream(SCHEMA_RESOURCE);
        if (inputStream == null) {
            throw new IllegalStateException("Schema resource ontbreekt: " + SCHEMA_RESOURCE);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder script = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                script.append(line).append('\n');
            }
            return parseStatements(script.toString());
        } catch (IOException exception) {
            throw new IllegalStateException("Kon het database script niet lezen.", exception);
        }
    }
}
