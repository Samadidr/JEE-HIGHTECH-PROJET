package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import at.favre.lib.crypto.bcrypt.BCrypt;
import util.DBConnection;
import util.ValidationUtil;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/livres");
            return;
        }
        request.removeAttribute("error");
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (!ValidationUtil.isValidUsername(username)) {
            request.setAttribute("error", "Nom d'utilisateur invalide");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        if (password == null || password.isEmpty()) {
            request.setAttribute("error", "Le mot de passe est requis");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        System.out.println("[LoginServlet] Tentative de connexion: user='" + username + "'");

        String sql = "SELECT id, password, role FROM utilisateurs WHERE username = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int uid = rs.getInt("id");
                        String hashedPassword = rs.getString("password");
                        String role = rs.getString("role");
                        if (role == null || role.isEmpty()) {
                            role = "user";
                        }

                        if (hashedPassword != null && BCrypt.verifyer().verify(password.toCharArray(), hashedPassword).verified) {
                            HttpSession session = request.getSession();
                            session.setAttribute("user", username);
                            session.setAttribute("userId", uid);
                            session.setAttribute("role", role);
                            System.out.println("[LoginServlet] ✅ Connexion réussie pour user='" + username + "' (id=" + uid + ", role=" + role + ")");
                            response.sendRedirect(request.getContextPath() + "/livres");
                            return;
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("[LoginServlet] ❌ Erreur serveur: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Erreur serveur lors de la connexion à la base");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        request.setAttribute("error", "Identifiants invalides");
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }
}