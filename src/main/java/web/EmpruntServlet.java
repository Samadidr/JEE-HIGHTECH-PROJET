package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import metier.EmpruntService;
import metier.Emprunt;

@WebServlet(urlPatterns = {"/emprunts", "/mesEmprunts"})
public class EmpruntServlet extends HttpServlet {

    private EmpruntService service = new EmpruntService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String servletPath = request.getServletPath();
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String username = (String) session.getAttribute("user");
        // here we don't have user_id mapping; assume username->user_id mapping is handled externally
        // For demo, let's require that user_id is stored in session as 'userId'
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            // fallback: you must set userId in session during login; show message
            request.setAttribute("error", "User ID non défini en session. Impossible de lister les emprunts.");
            request.getRequestDispatcher("mesEmprunts.jsp").forward(request, response);
            return;
        }

        if ("/mesEmprunts".equals(servletPath) || "mes".equals(request.getParameter("action"))) {
            request.setAttribute("emprunts", service.getEmpruntsByUser(userId));
            request.getRequestDispatcher("mesEmprunts.jsp").forward(request, response);
            return;
        }

        // default: forward to mesEmprunts
        response.sendRedirect(request.getContextPath() + "/mesEmprunts");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        // For emprunter, expect parameter 'livreId' and session 'userId'
        if ("emprunter".equals(action)) {
            Integer userId = (Integer) session.getAttribute("userId");
            if (userId == null) {
                request.setAttribute("error", "User ID non défini en session.");
                request.getRequestDispatcher("login.jsp").forward(request, response);
                return;
            }
            String livreIdStr = request.getParameter("livreId");
            if (livreIdStr != null) {
                int livreId = Integer.parseInt(livreIdStr);
                int id = service.emprunter(userId, livreId);
                if (id > 0) {
                    // success
                } else {
                    request.setAttribute("error", "Impossible d'emprunter (peut-être indisponible)");
                }
            }
            response.sendRedirect(request.getContextPath() + "/mesEmprunts");
            return;
        }

        if ("retourner".equals(action)) {
            String empruntIdStr = request.getParameter("empruntId");
            if (empruntIdStr != null) {
                int empruntId = Integer.parseInt(empruntIdStr);
                service.retourner(empruntId);
            }
            response.sendRedirect(request.getContextPath() + "/mesEmprunts");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/mesEmprunts");
    }
}
