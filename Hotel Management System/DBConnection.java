import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place that knows how to open a connection to the
 * "hotel_management" MySQL database.
 *
 * Update URL / USER / PASSWORD below to match your MySQL setup,
 * or override them with the JDBC_URL / JDBC_USER / JDBC_PASSWORD
 * environment variables.
 */
class DBConnection {
    private static final String URL = System.getenv().getOrDefault("JDBC_URL",
            "jdbc:mysql://localhost:3306/hotel_management_system");
    private static final String USER = "root";
    private static final String PASSWORD = "Anurag@2005";

    static {
        try {
            // MariaDB Connector/J driver -- also understands jdbc:mysql:// URLs
            // and works against a real MySQL server.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC driver not found on classpath. " +
                    "Make sure mariadb-java-client.jar (or mysql-connector-j) is on the classpath.", e);
        }
    }

    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
