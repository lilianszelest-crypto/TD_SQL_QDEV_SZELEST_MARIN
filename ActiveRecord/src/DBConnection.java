package activeRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    // paramètres de connexion encapsulés
    private static String userName = "root";
    private static String password = "";
    private static String serverName = "127.0.0.1";
    private static String portNumber = "8889"; // 3306 avec XAMPP
    private static String dbName = "testpersonne";

    // l'unique connexion (null tant qu'elle n'a pas été demandée)
    private static Connection connection = null;

    // constructeur privé : personne ne peut faire new DBConnection()
    private DBConnection() {
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null) {
            Properties connectionProps = new Properties();
            connectionProps.put("user", userName);
            connectionProps.put("password", password);

            String urlDB = "jdbc:mysql://" + serverName + ":" + portNumber + "/" + dbName;
            connection = DriverManager.getConnection(urlDB, connectionProps);
        }
        return connection;
    }
}