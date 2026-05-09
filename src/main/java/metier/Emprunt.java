package metier;

import java.sql.Date;

public class Emprunt {
    private int id;
    private int userId;
    private int livreId;
    private Date dateEmprunt;
    private Date dateRetour;
    private String titreLivre;
    private String auteurLivre;

    public Emprunt() {}

    public Emprunt(int userId, int livreId) {
        this.userId = userId;
        this.livreId = livreId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getLivreId() { return livreId; }
    public void setLivreId(int livreId) { this.livreId = livreId; }

    public Date getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(Date dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public Date getDateRetour() { return dateRetour; }
    public void setDateRetour(Date dateRetour) { this.dateRetour = dateRetour; }

    public String getTitreLivre() { return titreLivre; }
    public void setTitreLivre(String titreLivre) { this.titreLivre = titreLivre; }

    public String getAuteurLivre() { return auteurLivre; }
    public void setAuteurLivre(String auteurLivre) { this.auteurLivre = auteurLivre; }
}
