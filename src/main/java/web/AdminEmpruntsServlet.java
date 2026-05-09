package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;
import util.DBConnection;

@WebServlet("/admin/emprunts")
public class AdminEmpruntsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Map<String, Object>> emprunts = new ArrayList<>();
        String sql = "SELECT e.id, e.utilisateur_id, u.username, e.livre_id, l.titre, e.date_emprunt, e.date_retour "
                + "FROM emprunts e "
                + "LEFT JOIN utilisateurs u ON e.utilisateur_id = u.id "
                + "LEFT JOIN livres l ON e.livre_id = l.id "
                + "ORDER BY e.date_emprunt DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", rs.getInt("id"));
                m.put("utilisateur_id", rs.getInt("utilisateur_id"));
                m.put("username", rs.getString("username"));
                m.put("livre_id", rs.getInt("livre_id"));
                m.put("titre", rs.getString("titre"));
                m.put("date_emprunt", rs.getDate("date_emprunt"));
                m.put("date_retour", rs.getDate("date_retour"));
                emprunts.add(m);
            }

            System.out.println("[AdminEmpruntsServlet] Chargé " + emprunts.size() + " emprunts");

        } catch (Exception e) {
            System.err.println("[AdminEmpruntsServlet] Erreur lors du chargement des emprunts: " + e.getMessage());
            e.printStackTrace();
        }

        request.setAttribute("emprunts", emprunts);
        request.getRequestDispatcher("/adminEmprunts.jsp").forward(request, response);
    }
}
