package dao;

import java.util.List;
import metier.Emprunt;

public interface EmpruntDAO {
    int emprunter(int userId, int livreId);
    void retourner(int empruntId);
    List<Emprunt> getEmpruntsByUser(int userId);
}
