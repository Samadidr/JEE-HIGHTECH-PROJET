package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import metier.*;
import util.ValidationUtil;

@WebServlet("/livres")
public class LivreServlet extends HttpServlet {

    private LivreService service = new LivreService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String query = request.getParameter("q");

        // Valider la query pour éviter les injections
        if (query != null) {
            query = ValidationUtil.sanitize(query);
        }

        if ("edit".equals(action)) {
            String sid = request.getParameter("id");
            if (ValidationUtil.isValidId(sid)) {
                int id = Integer.parseInt(sid);
                request.setAttribute("livre", service.getLivreById(id));
                request.getRequestDispatcher("editLivre.jsp").forward(request, response);
                return;
            }

        } else if ("delete".equals(action)) {
            String sid = request.getParameter("id");
            if (ValidationUtil.isValidId(sid)) {
                int id = Integer.parseInt(sid);
                service.supprimerLivre(id);
                System.out.println("[LivreServlet] ✅ Livre supprimé: id=" + id);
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

        // Valider les entrées
        if (!ValidationUtil.isValidText(titre)) {
            request.setAttribute("error", "Titre invalide");
            request.getRequestDispatcher("livres.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isValidText(auteur)) {
            request.setAttribute("error", "Auteur invalide");
            request.getRequestDispatcher("livres.jsp").forward(request, response);
            return;
        }

        titre = ValidationUtil.sanitize(titre);
        auteur = ValidationUtil.sanitize(auteur);

        if (idStr != null && !idStr.isEmpty() && ValidationUtil.isValidId(idStr)) {
            // Modification
            int id = Integer.parseInt(idStr);
            Livre l = new Livre(titre, auteur);
            l.setId(id);
            service.modifierLivre(l);
            System.out.println("[LivreServlet] ✅ Livre modifié: id=" + id);

        } else {
            // Création
            service.ajouterLivre(new Livre(titre, auteur));
            System.out.println("[LivreServlet] ✅ Livre ajouté");
        }

        response.sendRedirect("livres");
    }
}