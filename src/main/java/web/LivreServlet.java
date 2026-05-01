package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import metier.*;

@WebServlet("/livres")
public class LivreServlet extends HttpServlet {

    private LivreService service = new LivreService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String query = request.getParameter("q");

        if ("edit".equals(action)) {
            String sid = request.getParameter("id");
            if (sid != null) {
                int id = Integer.parseInt(sid);
                request.setAttribute("livre", service.getLivreById(id));
                request.getRequestDispatcher("editLivre.jsp").forward(request, response);
                return;
            }
        } else if ("delete".equals(action)) {
            String sid = request.getParameter("id");
            if (sid != null) {
                int id = Integer.parseInt(sid);
                service.supprimerLivre(id);
            }
            response.sendRedirect("livres");
            return;
        }

        request.setAttribute("q", query != null ? query : "");
        request.setAttribute("livres", service.getLivres(query));
        request.getRequestDispatcher("livres.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idStr = request.getParameter("id");
        String titre = request.getParameter("titre");
        String auteur = request.getParameter("auteur");

        if (idStr != null && !idStr.isEmpty()) {
            // update
            int id = Integer.parseInt(idStr);
            Livre l = new Livre(titre, auteur);
            l.setId(id);
            service.modifierLivre(l);
        } else {
            // create
            service.ajouterLivre(new Livre(titre, auteur));
        }

        response.sendRedirect("livres");
    }
}