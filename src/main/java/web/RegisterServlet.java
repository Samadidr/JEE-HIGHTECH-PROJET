package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import util.DBConnection;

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

        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "Veuillez fournir un nom d'utilisateur et un mot de passe.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                request.setAttribute("error", "Erreur serveur: impossible de se connecter à la base.");
                request.getRequestDispatcher("register.jsp").forward(request, response);
                return;
            }

            // check if username exists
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

            // try insert with role column, fallback if column doesn't exist
            boolean created = false;
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO utilisateurs (username, password, role) VALUES (?, ?, ?)") ) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, "user");
                ps.executeUpdate();
                created = true;
            } catch (SQLException ex) {
                // fallback to insert without role
                try (PreparedStatement ps2 = conn.prepareStatement("INSERT INTO utilisateurs (username, password) VALUES (?, ?)") ) {
                    ps2.setString(1, username);
                    ps2.setString(2, password);
                    ps2.executeUpdate();
                    created = true;
                } catch (SQLException ex2) {
                    ex2.printStackTrace();
                    request.setAttribute("error", "Erreur lors de la création du compte.");
                    request.getRequestDispatcher("register.jsp").forward(request, response);
                    return;
                }
            }

            if (created) {
                // redirect to login
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Erreur serveur.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        request.setAttribute("error", "Impossible de créer le compte.");
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }
}
