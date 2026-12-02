package speed.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens connections to the local SPEED MySQL database. */
public final class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/speed_db";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String username = System.getenv("SPEED_DB_USER");
        String password = System.getenv("SPEED_DB_PASSWORD");
        if (username == null || username.trim().isEmpty() || password == null) {
            throw new SQLException("Set SPEED_DB_USER and SPEED_DB_PASSWORD before connecting.");
        }
        return DriverManager.getConnection(URL, username, password);
    }
}
