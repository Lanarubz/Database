import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    // Reads config.properties and opens a connection to MySQL
    public static Connection getConnection() throws SQLException, IOException {
        Properties config = new Properties();

        try (FileInputStream file = new FileInputStream("config.properties")) {
            config.load(file);
        }

        String host = config.getProperty("db.host");
        String port = config.getProperty("db.port");
        String name = config.getProperty("db.name");
        String user = config.getProperty("db.user");
        String password = config.getProperty("db.password");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + name;

        return DriverManager.getConnection(url, user, password);
    }

    // Only for testing the connection
    public static void main(String[] args) {
        try (Connection connection = getConnection()) {
            System.out.println("Connected to " + connection.getCatalog());
        } catch (IOException e) {
            System.out.println("Could not read config.properties: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Could not connect to MySQL: " + e.getMessage());
        }
    }
}