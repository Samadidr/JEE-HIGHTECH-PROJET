package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import at.favre.lib.crypto.bcrypt.BCrypt;
import util.DBConnection;
import util.ValidationUtil;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String passwordConfirm = request.getParameter("password_confirm");

        // Valider les entrées
        if (!ValidationUtil.isValidUsername(username)) {
            request.setAttribute("error", "Nom d'utilisateur invalide. Doit contenir 3-50 caractères alphanumériques ou underscore.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isValidPassword(password)) {
            request.setAttribute("error", ValidationUtil.getPasswordRequirements());
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (!password.equals(passwordConfirm)) {
            request.setAttribute("error", "Les mots de passe ne correspondent pas.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        System.out.println("[RegisterServlet] Tentative d'inscription: user='" + username + "'");

        try (Connection conn = DBConnection.getConnection()) {
            // Vérifier si l'utilisateur existe déjà
            try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM utilisateurs WHERE username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        request.setAttribute("error", "Nom d'utilisateur déjà pris.");
                        request.getRequestDispatcher("register.jsp").forward(request, response);
                        return;
                    }
                }
            }

            // Hasher le mot de passe avec BCrypt
            String hashedPassword = BCrypt.withDefaults().hashToString(12, password.toCharArray());

            // Insérer le nouvel utilisateur
            boolean created = false;
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO utilisateurs (username, password, role) VALUES (?, ?, ?)")) {
                ps.setString(1, username);
                ps.setString(2, hashedPassword);
                ps.setString(3, "user");
                ps.executeUpdate();
                created = true;
            } catch (SQLException ex) {
                // Fallback sans colonne role
                try (PreparedStatement ps2 = conn.prepareStatement("INSERT INTO utilisateurs (username, password) VALUES (?, ?)")) {
                    ps2.setString(1, username);
                    ps2.setString(2, hashedPassword);
                    ps2.executeUpdate();
                    created = true;
                } catch (SQLException ex2) {
                    System.err.println("[RegisterServlet] ❌ Erreur lors de l'insertion: " + ex2.getMessage());
                    request.setAttribute("error", "Erreur lors de la création du compte.");
                    request.getRequestDispatcher("register.jsp").forward(request, response);
                    return;
                }
            }

            if (created) {
                System.out.println("[RegisterServlet] ✅ Nouvel utilisateur créé: " + username);
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

        } catch (Exception e) {
            System.err.println("[RegisterServlet] ❌ Erreur serveur: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Erreur serveur.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        request.setAttribute("error", "Impossible de créer le compte.");
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }
}
