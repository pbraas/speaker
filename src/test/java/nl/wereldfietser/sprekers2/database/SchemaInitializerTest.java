package nl.wereldfietser.sprekers2.database;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SchemaInitializerTest {

    @Test
    void parseStatementsSkipsCommentsAndSplitsBySemicolon() {
        String script = "-- comment\n"
                + "CREATE TABLE speakers (id BIGINT);\n"
                + "\n"
                + "INSERT INTO speakers (id) VALUES (1);\n";

        List<String> statements = SchemaInitializer.parseStatements(script);

        assertEquals(2, statements.size());
        assertEquals("CREATE TABLE speakers (id BIGINT)", statements.get(0));
        assertEquals("INSERT INTO speakers (id) VALUES (1)", statements.get(1));
    }
}
