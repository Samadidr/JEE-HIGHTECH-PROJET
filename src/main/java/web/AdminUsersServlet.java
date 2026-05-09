package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import at.favre.lib.crypto.bcrypt.BCrypt;
import util.DBConnection;
import util.ValidationUtil;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        loadUsers(request);
        request.getRequestDispatcher("/adminUsers.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String message = null;
        String error = null;

        if ("create".equals(action)) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");

            // Valider les entrées
            if (!ValidationUtil.isValidUsername(username)) {
                error = "Nom d'utilisateur invalide. Doit contenir 3-50 caractères alphanumériques ou underscore.";
            } else if (!ValidationUtil.isValidPassword(password)) {
                error = ValidationUtil.getPasswordRequirements();
            } else {
                message = createUser(username.trim(), password);
            }

        } else if ("delete".equals(action)) {
            String sid = request.getParameter("id");
            if (!ValidationUtil.isValidId(sid)) {
                error = "Identifiant utilisateur invalide.";
            } else {
                message = deleteUser(sid);
            }

        } else if ("changePassword".equals(action)) {
            String sid = request.getParameter("id");
            String newPassword = request.getParameter("newPassword");

            if (!ValidationUtil.isValidId(sid)) {
                error = "Identifiant utilisateur invalide.";
            } else if (!ValidationUtil.isValidPassword(newPassword)) {
                error = ValidationUtil.getPasswordRequirements();
            } else {
                message = changePassword(sid, newPassword);
            }
        }

        if (error != null) {
            request.setAttribute("error", error);
        } else if (message != null) {
            request.setAttribute("message", message);
        }

        loadUsers(request);
        request.getRequestDispatcher("/adminUsers.jsp").forward(request, response);
    }

    private void loadUsers(HttpServletRequest request) {
        List<Map<String, Object>> users = new ArrayList<>();
        String sql = "SELECT id, username, role FROM utilisateurs";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", rs.getInt("id"));
                m.put("username", rs.getString("username"));
                String role = null;
                try {
                    role = rs.getString("role");
                } catch (SQLException ex) {
                    // ignore
                }
                m.put("role", role != null ? role : "user");
                users.add(m);
            }

        } catch (Exception e) {
            System.err.println("[AdminUsersServlet] Erreur lors du chargement des utilisateurs: " + e.getMessage());
            e.printStackTrace();
        }
        request.setAttribute("users", users);
        request.setAttribute("totalUsers", users.size());
    }

    private String createUser(String username, String password) {
        // Hasher le mot de passe
        String hashedPassword = BCrypt.withDefaults().hashToString(12, password.toCharArray());

        String sql = "INSERT INTO utilisateurs (username, password, role) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hashedPassword);
            ps.setString(3, "user");
            ps.executeUpdate();
            System.out.println("[AdminUsersServlet] ✅ Utilisateur créé: " + username);
            return "Utilisateur ajouté avec succès.";

        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("duplicate")) {
                System.out.println("[AdminUsersServlet] Tentative de création avec username existant: " + username);
                return "Ce nom d'utilisateur existe déjà.";
            }
            System.err.println("[AdminUsersServlet] Erreur SQL lors de la création: " + ex.getMessage());
            ex.printStackTrace();
            return "Erreur lors de la création de l'utilisateur.";

        } catch (Exception e) {
            System.err.println("[AdminUsersServlet] Erreur lors de la création: " + e.getMessage());
            e.printStackTrace();
            return "Erreur interne lors de la création de l'utilisateur.";
        }
    }

    private String deleteUser(String sid) {
        try {
            int id = Integer.parseInt(sid);
            String username = getUsernameById(id);

            if (username == null) {
                return "Utilisateur introuvable.";
            }

            if ("admin".equals(username)) {
                return "Le compte admin ne peut pas être supprimé.";
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM utilisateurs WHERE id = ?")) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                System.out.println("[AdminUsersServlet] ✅ Utilisateur supprimé: " + username);
                return rows > 0 ? "Utilisateur supprimé." : "Utilisateur introuvable.";
            }

        } catch (NumberFormatException e) {
            return "Identifiant utilisateur invalide.";
        } catch (Exception e) {
            System.err.println("[AdminUsersServlet] Erreur lors de la suppression: " + e.getMessage());
            e.printStackTrace();
            return "Erreur lors de la suppression de l'utilisateur.";
        }
    }

    private String changePassword(String sid, String newPassword) {
        try {
            int id = Integer.parseInt(sid);

            // Hasher le nouveau mot de passe
            String hashedPassword = BCrypt.withDefaults().hashToString(12, newPassword.toCharArray());

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE utilisateurs SET password = ? WHERE id = ?")) {
                ps.setString(1, hashedPassword);
                ps.setInt(2, id);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("[AdminUsersServlet] ✅ Mot de passe changé pour l'utilisateur id=" + id);
                    return "Mot de passe mis à jour.";
                } else {
                    return "Utilisateur introuvable.";
                }
            }

        } catch (NumberFormatException e) {
            return "Identifiant utilisateur invalide.";
        } catch (Exception e) {
            System.err.println("[AdminUsersServlet] Erreur lors du changement de password: " + e.getMessage());
            e.printStackTrace();
            return "Erreur lors de la mise à jour du mot de passe.";
        }
    }

    private String getUsernameById(int id) {
        String sql = "SELECT username FROM utilisateurs WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("username");
                }
            }
        } catch (Exception e) {
            System.err.println("[AdminUsersServlet] Erreur lors de la récupération du username: " + e.getMessage());
        }
        return null;
    }
}
