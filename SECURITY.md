# 🔒 Guide de Sécurité et Configuration

## Configuration de la Base de Données

### ⚙️ Méthode 1: Variables d'Environnement (RECOMMANDÉE pour Production)

Les variables d'environnement ont la priorité sur le fichier `application.properties`.

**Variables disponibles:**
```bash
DB_URL=jdbc:mysql://localhost:3306/bibliotheque
DB_USERNAME=root
DB_PASSWORD=votre_mot_de_passe_secure

# Pool de connexions
DB_POOL_MINIMUM_IDLE=5
DB_POOL_MAXIMUM_POOL_SIZE=20
DB_POOL_CONNECTION_TIMEOUT=30000
```

**Sur Linux/Mac:**
```bash
export DB_URL="jdbc:mysql://localhost:3306/bibliotheque"
export DB_USERNAME="root"
export DB_PASSWORD="Abdidrahmed99@@"

# Puis lancer l'application
mvn clean package
```

**Sur Windows (PowerShell):**
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/bibliotheque"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "Abdidrahmed99@@"

# Puis lancer l'application
mvn clean package
```

**Sur Windows (CMD):**
```cmd
set DB_URL=jdbc:mysql://localhost:3306/bibliotheque
set DB_USERNAME=root
set DB_PASSWORD=Abdidrahmed99@@

rem Puis lancer l'application
mvn clean package
```

---

### ⚙️ Méthode 2: Fichier application.properties

Si les variables d'environnement ne sont pas définies, le fichier `src/main/resources/application.properties` sera utilisé.

**NE PAS commiter ce fichier en Git!** (il est dans `.gitignore`)

```properties
# Configuration par défaut
db.url=jdbc:mysql://localhost:3306/bibliotheque
db.username=root
db.password=

# Pool HikariCP
db.pool.minimum-idle=5
db.pool.maximum-pool-size=20
db.pool.connection-timeout=30000
```

---

## 🔐 Sécurité des Mots de Passe

### Hashage avec BCrypt

À partir de cette version, **tous les mots de passe sont hachés avec BCrypt** avant d'être stockés en base de données.

**Critères de mot de passe fort:**
- Minimum 8 caractères
- Au moins 1 majuscule
- Au moins 1 minuscule
- Au moins 1 chiffre
- Au moins 1 caractère spécial (@$!%*?&)

**Exemples valides:**
- `SecurePass123!`
- `MyP@ss2024`
- `Bibliotheque_2024!`

**Exemples invalides:**
- `password` (pas de majuscule, chiffre, caractère spécial)
- `Pass123` (pas de caractère spécial)
- `P@ss1` (moins de 8 caractères)

### Créer un utilisateur admin en BD directement

Si vous devez créer un compte admin en base de données, vous devez d'abord hasher le mot de passe.

**Utiliser BCrypt Online Generator:**
Allez sur: https://bcrypt-generator.com/

1. Entrez votre mot de passe fort
2. Copiez le hash généré
3. Insérez en BD:

```sql
INSERT INTO utilisateurs (username, password, role) 
VALUES ('admin', 'HASH_BCRYPT_ICI', 'admin');
```

**OU via script Python:**
```python
import bcrypt

password = "YourSecurePassword123!"
hashed = bcrypt.hashpw(password.encode(), bcrypt.gensalt(12))
print(hashed.decode())
```

---

## ✅ Validation des Entrées

Toutes les entrées utilisateur sont validées:

### Noms d'utilisateur
- 3-50 caractères
- Caractères autorisés: a-z, A-Z, 0-9, underscore (_)
- Excessivement validé (pas de caractères spéciaux)

### Mots de passe
- Critères forts (voir ci-dessus)

### Textes (titres, auteurs)
- 1-255 caractères
- Caractères spéciaux échappés pour éviter XSS
- Support des accents français

### IDs (entiers)
- Doit être un nombre entier positif

---

## 🚨 Atténuation des Risques de Sécurité

### ✅ Protection contre l'injection SQL
- **PreparedStatements** utilisés dans tous les DAO
- Les paramètres sont paramétrés, pas concaténés

### ✅ Protection contre XSS (Cross-Site Scripting)
- `ValidationUtil.sanitize()` échappe les caractères HTML dangereux
- Les entrées affichées dans JSP sont échappées avec `${fn:escapeXml()}`

### ✅ Protection contre Brute Force
- Pas de limitation de tentatives (À AJOUTER en production!)
- Suggestion: utiliser une stratégie de rate-limiting

### ✅ Pool de Connexions
- **HikariCP** gère un pool de connexions sécurisé
- Évite les fuites de connexions
- Améliore les performances

---

## 📋 Checklist de Déploiement

- [ ] Configurer les variables d'environnement avec des identifiants sécurisés
- [ ] Générer un mot de passe admin fort avec BCrypt
- [ ] Créer la base de données et les tables
- [ ] Tester la connexion: `mvn clean package` puis déployer
- [ ] Vérifier les logs pour erreurs de connexion
- [ ] Tester l'authentification avec des credentials forts
- [ ] Ajouter HTTPS en production (TLS/SSL)
- [ ] Configurer un WAF (Web Application Firewall)

---

## 🔄 Migration depuis l'ancienne version

Si vous veniez de l'ancienne version sans BCrypt:

1. **Exporter les anciens utilisateurs:**
```sql
SELECT id, username, password FROM utilisateurs;
```

2. **Hasher tous les mots de passe** avec BCrypt (utiliser script Python ou générateur online)

3. **Réinsérer les utilisateurs** avec les mots de passe hachés

4. **Supprimer les anciens enregistrements**

---

## 📞 Support

Pour toute question de sécurité, consultez:
- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [BCrypt Documentation](https://en.wikipedia.org/wiki/Bcrypt)
- [HikariCP Guide](https://github.com/brettwooldridge/HikariCP/wiki/Configuration)
