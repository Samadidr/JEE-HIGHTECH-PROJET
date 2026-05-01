package dao;

import java.sql.*;
import java.util.*;
import metier.Livre;
import util.DBConnection;

public class LivreDAOImpl implements LivreDAO {

    public void ajouter(Livre livre) {
        String sql = "INSERT INTO livres(titre,auteur,categorie,disponible) VALUES (?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("[LivreDAOImpl] connexion null, insertion annulée");
                return;
            }

            ps.setString(1, livre.getTitre());
            ps.setString(2, livre.getAuteur());
            ps.setString(3, "Informatique");
            ps.setBoolean(4, true);

            // Exécuter l'insertion et logger le résultat
            int rows = ps.executeUpdate();
            System.out.println("[LivreDAOImpl] executeUpdate() renvoyé: " + rows + " ligne(s) affectée(s)");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Livre> getAll() {
        List<Livre> liste = new ArrayList<>();
        String sql = "SELECT * FROM livres";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (conn == null) {
                System.out.println("[LivreDAOImpl] connexion null dans getAll()");
                return liste;
            }

            while (rs.next()) {
                Livre l = new Livre();
                l.setId(rs.getInt("id"));
                l.setTitre(rs.getString("titre"));
                l.setAuteur(rs.getString("auteur"));
                try {
                    l.setDisponible(rs.getBoolean("disponible"));
                } catch (SQLException ex) {
                    l.setDisponible(true);
                }
                liste.add(l);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    public List<Livre> search(String keyword) {
        List<Livre> liste = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        String sql = "SELECT * FROM livres WHERE titre LIKE ? OR auteur LIKE ?";
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("[LivreDAOImpl] connexion null dans search()");
                return liste;
            }

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Livre l = new Livre();
                    l.setId(rs.getInt("id"));
                    l.setTitre(rs.getString("titre"));
                    l.setAuteur(rs.getString("auteur"));
                    try {
                        l.setDisponible(rs.getBoolean("disponible"));
                    } catch (SQLException ex) {
                        l.setDisponible(true);
                    }
                    liste.add(l);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    public Livre getById(int id) {
        String sql = "SELECT * FROM livres WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("[LivreDAOImpl] connexion null dans getById()");
                return null;
            }

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Livre l = new Livre();
                    l.setId(rs.getInt("id"));
                    l.setTitre(rs.getString("titre"));
                    l.setAuteur(rs.getString("auteur"));
                    try {
                        l.setDisponible(rs.getBoolean("disponible"));
                    } catch (SQLException ex) {
                        l.setDisponible(true);
                    }
                    return l;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void supprimer(int id) {
        String sql = "DELETE FROM livres WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("[LivreDAOImpl] connexion null, suppression annulée");
                return;
            }

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println("[LivreDAOImpl] suppression, lignes affectees: " + rows);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void modifier(Livre livre) {
        String sql = "UPDATE livres SET titre = ?, auteur = ?, categorie = ?, disponible = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("[LivreDAOImpl] connexion null, modification annulée");
                return;
            }

            ps.setString(1, livre.getTitre());
            ps.setString(2, livre.getAuteur());
            ps.setString(3, "Informatique");
            ps.setBoolean(4, livre.isDisponible());
            ps.setInt(5, livre.getId());

            int rows = ps.executeUpdate();
            System.out.println("[LivreDAOImpl] modification, lignes affectees: " + rows);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}