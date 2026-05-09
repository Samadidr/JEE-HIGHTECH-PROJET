package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import metier.EmpruntService;
import metier.Emprunt;
import util.ValidationUtil;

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
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            request.setAttribute("error", "User ID non défini en session. Impossible de lister les emprunts.");
            request.getRequestDispatcher("mesEmprunts.jsp").forward(request, response);
            return;
        }

        if ("/mesEmprunts".equals(servletPath) || "mes".equals(request.getParameter("action"))) {
            request.setAttribute("emprunts", service.getEmpruntsByUser(userId));
            request.getRequestDispatcher("mesEmprunts.jsp").forward(request, response);
            return;
        }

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

        // Pour emprunter, attendre les paramètres 'livreId' et 'userId' en session
        if ("emprunter".equals(action)) {
            Integer userId = (Integer) session.getAttribute("userId");
            if (userId == null) {
                request.setAttribute("error", "User ID non défini en session.");
                request.getRequestDispatcher("login.jsp").forward(request, response);
                return;
            }

            String livreIdStr = request.getParameter("livreId");
            if (!ValidationUtil.isValidId(livreIdStr)) {
                request.setAttribute("error", "ID du livre invalide.");
                response.sendRedirect(request.getContextPath() + "/livres");
                return;
            }

            int livreId = Integer.parseInt(livreIdStr);
            int id = service.emprunter(userId, livreId);
            if (id > 0) {
                System.out.println("[EmpruntServlet] ✅ Emprunt créé: userId=" + userId + ", livreId=" + livreId);
            } else {
                request.setAttribute("error", "Impossible d'emprunter (peut-être indisponible)");
            }
            response.sendRedirect(request.getContextPath() + "/mesEmprunts");
            return;
        }

        if ("retourner".equals(action)) {
            String empruntIdStr = request.getParameter("empruntId");
            if (!ValidationUtil.isValidId(empruntIdStr)) {
                request.setAttribute("error", "ID d'emprunt invalide.");
                response.sendRedirect(request.getContextPath() + "/mesEmprunts");
                return;
            }

            int empruntId = Integer.parseInt(empruntIdStr);
            service.retourner(empruntId);
            System.out.println("[EmpruntServlet] ✅ Emprunt retourné: id=" + empruntId);
            response.sendRedirect(request.getContextPath() + "/mesEmprunts");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/mesEmprunts");
    }
}
