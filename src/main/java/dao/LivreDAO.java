package dao;

import java.util.List;
import metier.Livre;

public interface LivreDAO {
    void ajouter(Livre livre);
    List<Livre> getAll();
    Livre getById(int id);
    void supprimer(int id);
    void modifier(Livre livre);
}