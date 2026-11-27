package activeRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    // paramètres de connexion
    private static String userName = "root";
    private static String password = "";
    private static String serverName = "127.0.0.1";
    private static String portNumber = "3306"; //
    private static String dbName = "testpersonne";


    private static Connection connection = null;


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

    public static synchronized void setNomDB(String nomDB) throws SQLException {
        if (connection != null) {
            connection.close();
            connection = null;
        }
        dbName = nomDB;
    }
}