package metier;

import java.util.List;
import dao.EmpruntDAO;
import dao.EmpruntDAOImpl;

public class EmpruntService {
    private EmpruntDAO dao = new EmpruntDAOImpl();

    public int emprunter(int userId, int livreId) {
        return dao.emprunter(userId, livreId);
    }

    public void retourner(int empruntId) {
        dao.retourner(empruntId);
    }

    public List<Emprunt> getEmpruntsByUser(int userId) {
        return dao.getEmpruntsByUser(userId);
    }
}
