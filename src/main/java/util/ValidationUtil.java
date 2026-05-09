package util;

import java.util.regex.Pattern;

/**
 * Utilitaire pour valider les entrées utilisateur
 */
public class ValidationUtil {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,50}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[a-zA-Z0-9@$!%*?&]{8,}$");
    private static final Pattern TEXT_PATTERN = Pattern.compile("^[a-zA-Z0-9àâäéèêëïîôùûüœæçñ\\s\\-'().,:;\"?!]{1,255}$");

    /**
     * Valide un nom d'utilisateur
     * @param username - le nom d'utilisateur à valider
     * @return true si valide, false sinon
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    /**
     * Valide un mot de passe
     * Critères : min 8 chars, 1 majuscule, 1 minuscule, 1 chiffre, 1 caractère spécial
     * @param password - le mot de passe à valider
     * @return true si valide, false sinon
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    /**
     * Valide un texte (titre, auteur, etc.)
     * @param text - le texte à valider
     * @return true si valide, false sinon
     */
    public static boolean isValidText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        return TEXT_PATTERN.matcher(text.trim()).matches();
    }

    /**
     * Valide un ID numérique
     * @param id - l'ID à valider
     * @return true si valide, false sinon
     */
    public static boolean isValidId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        try {
            int numId = Integer.parseInt(id.trim());
            return numId > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Retourne un message d'erreur pour mot de passe faible
     * @return le message d'erreur
     */
    public static String getPasswordRequirements() {
        return "Le mot de passe doit contenir au moins 8 caractères, " +
               "une majuscule, une minuscule, un chiffre et un caractère spécial (@$!%*?&)";
    }

    /**
     * Nettoie un texte de caractères potentiellement dangereux
     * @param text - le texte à nettoyer
     * @return le texte nettoyé
     */
    public static String sanitize(String text) {
        if (text == null) {
            return "";
        }
        return text.trim()
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#x27;")
                   .replace("/", "&#x2F;");
    }
}
