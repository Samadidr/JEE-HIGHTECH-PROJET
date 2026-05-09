package util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Gestion de la connexion à la base de données avec HikariCP (pool de connexions)
 * Configuration sécurisée : les identifiants viennent de variables d'environnement ou application.properties
 */
public class DBConnection {

    private static HikariDataSource dataSource;

    static {
        try {
            // Charger le driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Charger la configuration
            String dbUrl = ConfigLoader.getConfig("db.url", "jdbc:mysql://localhost:3306/bibliotheque");
            String dbUsername = ConfigLoader.getConfig("db.username", "root");
            String dbPassword = ConfigLoader.getConfig("db.password", "");
            int minIdle = ConfigLoader.getConfigInt("db.pool.minimum-idle", 5);
            int maxPoolSize = ConfigLoader.getConfigInt("db.pool.maximum-pool-size", 20);
            int connectionTimeout = ConfigLoader.getConfigInt("db.pool.connection-timeout", 30000);

            // Configurer HikariCP
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(dbUrl);
            config.setUsername(dbUsername);
            config.setPassword(dbPassword);
            config.setMinimumIdle(minIdle);
            config.setMaximumPoolSize(maxPoolSize);
            config.setConnectionTimeout(connectionTimeout);
            config.setAutoCommit(true);
            config.setPoolName("BibliothequePool");

            dataSource = new HikariDataSource(config);
            System.out.println("✅ Pool HikariCP initialisé avec succès!");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'initialisation du pool de connexions!");
            e.printStackTrace();
        }
    }

    /**
     * Récupère une connexion du pool
     * @return une connexion à la base de données
     * @throws SQLException si aucune connexion disponible
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        }
        throw new SQLException("DataSource not initialized");
    }

    /**
     * Ferme le pool de connexions (à appeler à l'arrêt de l'application)
     */
    public static void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("Pool de connexions fermé");
        }
    }
}