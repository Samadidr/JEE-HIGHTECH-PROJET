/*package util;

import java.sql.*;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/bibliotheque";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}*/

package util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {
        try {
            // Charger le driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connexion
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/bibliotheque",
                "root",
                "Abdidrahmed99@@"
            );

            System.out.println("✅ Connexion réussie !");
            return conn;

        } catch (Exception e) {
            System.out.println("❌ Erreur connexion !");
            e.printStackTrace();
            return null;
        }
    }
}