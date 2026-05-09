package dao;

import java.sql.*;
import java.util.*;
import metier.Emprunt;
import util.DBConnection;

public class EmpruntDAOImpl implements EmpruntDAO {

    public int emprunter(int userId, int livreId) {
        String insertSql = "INSERT INTO emprunts (utilisateur_id, livre_id, date_emprunt) VALUES (?, ?, CURRENT_DATE)";
        String updateLivre = "UPDATE livres SET disponible = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) return -1;
            conn.setAutoCommit(false);

            // vérifier disponibilité
            try (PreparedStatement psCheck = conn.prepareStatement("SELECT disponible FROM livres WHERE id = ?")) {
                psCheck.setInt(1, livreId);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        boolean dispo = rs.getBoolean("disponible");
                        if (!dispo) {
                            conn.rollback();
                            return -1;
                        }
                    } else {
                        conn.rollback();
                        return -1;
                    }
                }
            }

            int generatedId = -1;
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setInt(2, livreId);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) generatedId = keys.getInt(1);
                }
            }

            try (PreparedStatement ps2 = conn.prepareStatement(updateLivre)) {
                ps2.setBoolean(1, false);
                ps2.setInt(2, livreId);
                ps2.executeUpdate();
            }

            conn.commit();
            return generatedId;

        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
            return -1;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
        }
    }

    public void retourner(int empruntId) {
        String updateEmprunt = "UPDATE emprunts SET date_retour = CURRENT_DATE WHERE id = ? AND date_retour IS NULL";
        String livreIdSql = "SELECT livre_id FROM emprunts WHERE id = ?";
        String updateLivre = "UPDATE livres SET disponible = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) return;
            conn.setAutoCommit(false);

            int livreId = -1;
            try (PreparedStatement ps = conn.prepareStatement(livreIdSql)) {
                ps.setInt(1, empruntId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) livreId = rs.getInt("livre_id");
                }
            }

            if (livreId == -1) {
                conn.rollback();
                return;
            }

            try (PreparedStatement ps2 = conn.prepareStatement(updateEmprunt)) {
                ps2.setInt(1, empruntId);
                ps2.executeUpdate();
            }

            try (PreparedStatement ps3 = conn.prepareStatement(updateLivre)) {
                ps3.setBoolean(1, true);
                ps3.setInt(2, livreId);
                ps3.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
        }
    }

   public List<Emprunt> getEmpruntsByUser(int userId) {
    List<Emprunt> list = new ArrayList<>();
    String sql = "SELECT e.*, l.titre, l.auteur FROM emprunts e JOIN livres l ON e.livre_id = l.id WHERE e.utilisateur_id = ? ORDER BY e.date_emprunt DESC";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        if (conn == null) return list;
        ps.setInt(1, userId);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Emprunt e = new Emprunt();
                e.setId(rs.getInt("id"));
                e.setUserId(rs.getInt("utilisateur_id"));
                e.setLivreId(rs.getInt("livre_id"));
                e.setDateEmprunt(rs.getDate("date_emprunt"));
                e.setDateRetour(rs.getDate("date_retour"));
                e.setTitreLivre(rs.getString("titre"));
                e.setAuteurLivre(rs.getString("auteur"));
                list.add(e);
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return list;
}
}
