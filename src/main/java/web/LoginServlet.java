package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import util.DBConnection;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        System.out.println("[LoginServlet] POST login attempt: user='" + username + "' pwd='" + (password != null ? "***" : "null") + "'");

        // Vérifier dans la base de données table `utilisateurs`
        String sql = "SELECT id, password FROM utilisateurs WHERE username = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                System.out.println("[LoginServlet] DB connection is null");
                request.setAttribute("error", "Erreur serveur: impossible de vérifier les identifiants");
                request.getRequestDispatcher("login.jsp").forward(request, response);
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int uid = rs.getInt("id");
                        String dbPass = rs.getString("password");
                        if (dbPass != null && dbPass.equals(password)) {
                            HttpSession session = request.getSession();
                            session.setAttribute("user", username);
                            session.setAttribute("userId", uid);
                            // set role: admin user has role 'admin', others 'user'
                            String role = "user";
                            if ("admin".equals(username)) role = "admin";
                            session.setAttribute("role", role);
                            System.out.println("[LoginServlet] authentication successful for user='" + username + "' id=" + uid);
                            // Forward to /livres (keeps request and allows servlet to render list)
                            request.getRequestDispatcher("/livres").forward(request, response);
                            return;
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Erreur serveur lors de la connexion à la base");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        System.out.println("[LoginServlet] authentication FAILED for user='" + username + "'");
        request.setAttribute("error", "Identifiants invalides");
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }
}
