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

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Map<String, Object>> users = new ArrayList<>();
        String sql = "SELECT id, username, role FROM utilisateurs";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", rs.getInt("id"));
                m.put("username", rs.getString("username"));
                try {
                    m.put("role", rs.getString("role"));
                } catch (Exception ex) {
                    m.put("role", "user");
                }
                users.add(m);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        request.setAttribute("users", users);
        request.setAttribute("totalUsers", users.size()); // total users count
        request.getRequestDispatcher("/adminUsers.jsp").forward(request, response);
    }
}
