package metier;

import java.util.List;
import dao.LivreDAO;
import dao.LivreDAOImpl;

public class LivreService {

    private LivreDAO dao = new LivreDAOImpl();

    public void ajouterLivre(Livre livre) {
        dao.ajouter(livre);
    }

    public List<Livre> getLivres() {
        return dao.getAll();
    }

    public List<Livre> getLivres(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return dao.getAll();
        }
        return dao.search(keyword);
    }

    public Livre getLivreById(int id) {
        return dao.getById(id);
    }

    public void supprimerLivre(int id) {
        dao.supprimer(id);
    }

    public void modifierLivre(Livre livre) {
        dao.modifier(livre);
    }
}