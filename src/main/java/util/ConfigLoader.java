package util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Charge la configuration depuis application.properties et variables d'environnement
 */
public class ConfigLoader {
    private static Properties properties;

    static {
        properties = new Properties();
        try (InputStream input = ConfigLoader.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de application.properties: " + e.getMessage());
        }
    }

    /**
     * Récupère une valeur de configuration
     * Priorité : variable d'environnement > properties file > valeur par défaut
     * @param key - la clé de configuration
     * @param defaultValue - la valeur par défaut
     * @return la valeur de configuration
     */
    public static String getConfig(String key, String defaultValue) {
        // Essayer variable d'environnement d'abord
        String envVar = System.getenv(key.toUpperCase().replace(".", "_"));
        if (envVar != null && !envVar.isEmpty()) {
            return envVar;
        }

        // Ensuite fichier properties
        String propValue = properties.getProperty(key);
        if (propValue != null && !propValue.isEmpty()) {
            return propValue;
        }

        // Sinon valeur par défaut
        return defaultValue;
    }

    /**
     * Récupère une valeur entière de configuration
     * @param key - la clé de configuration
     * @param defaultValue - la valeur par défaut
     * @return la valeur de configuration
     */
    public static int getConfigInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(getConfig(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
