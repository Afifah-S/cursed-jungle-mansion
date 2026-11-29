package dao;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

// Singleton that provides a single shared JDBC connection to MySQL.
public class DBConnection
{
    private static final Properties config = new Properties();

    // Load database credentials from .env
    static
    {
        try (BufferedReader reader = new BufferedReader(new FileReader(".env")))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                line = line.trim();
                // Ignore empty lines and comments
                if (line.isEmpty() || line.startsWith("#"))
                    continue;
                String[] parts = line.split("=", 2);
                if (parts.length == 2)
                {
                    config.setProperty(
                            parts[0].trim(),
                            parts[1].trim()
                    );
                }
            }
        }
        catch (IOException e)
        {
            throw new ExceptionInInitializerError(".env file not found. Create it in the project root.");
        }
    }

    private static final String URL = config.getProperty("DB_URL");
    private static final String USER = config.getProperty("DB_USERNAME");
    private static final String PASS = config.getProperty("DB_PASSWORD");

    // Single shared connection instance
    private static Connection connection = null;

    // Private constructor
    private DBConnection() {}
    public static Connection getConnection() throws SQLException
    {
        if (URL == null || USER == null || PASS == null)
        {
            throw new SQLException("Database credentials missing. Check your .env file.");
        }

        if (connection == null || connection.isClosed())
        {
            try
            {
                // Load MySQL JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");

                // Open connection
                connection = DriverManager.getConnection(URL, USER, PASS);

                System.out.println("[DB] Connected to MySQL successfully.");
            }
            catch (ClassNotFoundException e)
            {
                throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j.jar to your project.");
            }
        }
        return connection;
    }

    // Close connection when application exits
    public static void closeConnection()
    {
        try
        {
            if (connection != null && !connection.isClosed())
            {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        }
        catch (SQLException e)
        {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}