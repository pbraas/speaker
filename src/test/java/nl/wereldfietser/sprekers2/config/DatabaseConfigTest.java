package nl.wereldfietser.sprekers2.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseConfigTest {

    @Test
    void loadUsesSystemPropertiesWhenAvailable() {
        String originalUrl = System.getProperty("sprekers.db.url");
        String originalUsername = System.getProperty("sprekers.db.username");
        String originalPassword = System.getProperty("sprekers.db.password");

        try {
            System.setProperty("sprekers.db.url", "jdbc:mysql://localhost:3306/testdb");
            System.setProperty("sprekers.db.username", "tester");
            System.setProperty("sprekers.db.password", "secret");

            DatabaseConfig config = DatabaseConfig.load();

            assertEquals("jdbc:mysql://localhost:3306/testdb", config.getUrl());
            assertEquals("tester", config.getUsername());
            assertEquals("secret", config.getPassword());
        } finally {
            restore("sprekers.db.url", originalUrl);
            restore("sprekers.db.username", originalUsername);
            restore("sprekers.db.password", originalPassword);
        }
    }

    private static void restore(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }
}
