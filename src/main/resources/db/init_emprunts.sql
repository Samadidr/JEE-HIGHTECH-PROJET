-- Table emprunts
CREATE TABLE IF NOT EXISTS emprunts (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  livre_id INT NOT NULL,
  date_emprunt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  date_retour TIMESTAMP NULL,
  FOREIGN KEY (livre_id) REFERENCES livres(id) ON DELETE CASCADE
);

-- Exemple d'insert (adapter user_id selon votre table utilisateurs)
-- INSERT INTO emprunts (user_id, livre_id) VALUES (2, 1);
