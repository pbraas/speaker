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
            applySpeakerMigrations(connection);
        } catch (SQLException exception) {
            throw new IllegalStateException("Kon de sprekersdatabase niet initialiseren.", exception);
        }
    }

    private void applySpeakerMigrations(Connection connection) throws SQLException {
        List<String> migrationStatements = List.of(
                "ALTER TABLE speakers ADD COLUMN country VARCHAR(500) NULL",
                "ALTER TABLE speakers ADD COLUMN presentation_topics TEXT NULL",
                "ALTER TABLE speakers ADD COLUMN cycling_route_year INT NULL",
                "ALTER TABLE speakers ADD COLUMN previous_presentation_count INT NULL",
                "ALTER TABLE speakers ADD COLUMN previous_presentation_occasion TEXT NULL",
                "ALTER TABLE speakers ADD COLUMN info_received BOOLEAN NOT NULL DEFAULT FALSE",
                "ALTER TABLE speakers ADD COLUMN photos_received BOOLEAN NOT NULL DEFAULT FALSE",
                "ALTER TABLE speakers ADD COLUMN photo_data MEDIUMBLOB NULL",
                "ALTER TABLE speakers ADD COLUMN photo_content_type VARCHAR(32) NULL"
        );

        for (String sql : migrationStatements) {
            try (Statement statement = connection.createStatement()) {
                statement.execute(sql);
            } catch (SQLException exception) {
                if (!isDuplicateColumnError(exception)) {
                    throw exception;
                }
            }
        }
    }

    private boolean isDuplicateColumnError(SQLException exception) {
        return exception.getErrorCode() == 1060 || exception.getMessage() != null
                && exception.getMessage().toLowerCase().contains("duplicate column");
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
