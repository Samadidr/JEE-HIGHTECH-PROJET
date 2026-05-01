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
import util.DBConnection;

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
            if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
                error = "Le nom d'utilisateur et le mot de passe sont obligatoires.";
            } else {
                message = createUser(username.trim(), password.trim());
            }
        } else if ("delete".equals(action)) {
            String sid = request.getParameter("id");
            message = deleteUser(sid);
        } else if ("changePassword".equals(action)) {
            String sid = request.getParameter("id");
            String newPassword = request.getParameter("newPassword");
            message = changePassword(sid, newPassword);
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
            e.printStackTrace();
        }
        request.setAttribute("users", users);
        request.setAttribute("totalUsers", users.size());
    }

    private String createUser(String username, String password) {
        String sql = "INSERT INTO utilisateurs (username, password, role) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, "user");
            ps.executeUpdate();
            return "Utilisateur ajouté avec succès.";
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("duplicate")) {
                return "Ce nom d'utilisateur existe déjà.";
            }
            ex.printStackTrace();
            return "Erreur lors de la création de l'utilisateur.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur interne lors de la création de l'utilisateur.";
        }
    }

    private String deleteUser(String sid) {
        if (sid == null || sid.isEmpty()) {
            return "Identifiant utilisateur manquant.";
        }
        try {
            int id = Integer.parseInt(sid);
            String username = getUsernameById(id);
            if ("admin".equals(username)) {
                return "Le compte admin ne peut pas être supprimé.";
            }
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM utilisateurs WHERE id = ?")) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                return rows > 0 ? "Utilisateur supprimé." : "Utilisateur introuvable.";
            }
        } catch (NumberFormatException e) {
            return "Identifiant utilisateur invalide.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur lors de la suppression de l'utilisateur.";
        }
    }

    private String changePassword(String sid, String newPassword) {
        if (sid == null || sid.isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
            return "L'identifiant et le nouveau mot de passe sont obligatoires.";
        }
        try {
            int id = Integer.parseInt(sid);
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE utilisateurs SET password = ? WHERE id = ?")) {
                ps.setString(1, newPassword.trim());
                ps.setInt(2, id);
                int rows = ps.executeUpdate();
                return rows > 0 ? "Mot de passe mis à jour." : "Utilisateur introuvable.";
            }
        } catch (NumberFormatException e) {
            return "Identifiant utilisateur invalide.";
        } catch (Exception e) {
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
            e.printStackTrace();
        }
        return null;
    }
}
