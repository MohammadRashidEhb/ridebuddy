package be.ehb.ridebuddy.core.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Connectie met de database
public final class Database {

    private static final String URL =
            "jdbc:h2:~/ridebuddy-data/ridebuddy;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void init() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        } catch (SQLException e) {
            throw new IllegalStateException("Could not initialise database", e);
        }
    }
}
