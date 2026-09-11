package nl.wereldfietser.sprekers2.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public final class ConnectionFactory {

    private final DataSource dataSource;

    public ConnectionFactory(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Connection openConnection() throws SQLException {
        return dataSource.getConnection();
    }
}