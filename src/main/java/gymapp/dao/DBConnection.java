package gymapp.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Singleton : une seule connexion MySQL, rouverte si elle a été perdue. */
public final class DBConnection {

    // À adapter selon votre installation MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/gym_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static DBConnection instance;
    private Connection connection;

    private DBConnection() {
    }

    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public synchronized Connection getConnection() {
        try {
            if (connection == null || !connection.isValid(2)) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
            return connection;
        } catch (SQLException e) {
            throw new DAOException("Connexion à MySQL impossible (vérifiez DBConnection) : " + e.getMessage(), e);
        }
    }
}
