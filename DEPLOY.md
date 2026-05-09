# 🚀 GUIDE DE DÉPLOIEMENT RAPIDE

## Phase 1: Installation Locale (Dev/Test)

### 1️⃣ Prérequis
```bash
# Vérifier Java 17+
java -version

# Vérifier Maven
mvn -version

# MySQL en cours d'exécution
mysql --version
```

### 2️⃣ Créer la base de données
```bash
mysql -u root -p << EOF
CREATE DATABASE bibliotheque CHARACTER SET utf8mb4;
USE bibliotheque;

CREATE TABLE utilisateurs (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) DEFAULT 'user'
);

CREATE TABLE livres (
  id INT AUTO_INCREMENT PRIMARY KEY,
  titre VARCHAR(255) NOT NULL,
  auteur VARCHAR(255),
  disponible BOOLEAN DEFAULT TRUE
);

CREATE TABLE emprunts (
  id INT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id INT NOT NULL,
  livre_id INT NOT NULL,
  date_emprunt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  date_retour TIMESTAMP NULL,
  FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id) ON DELETE CASCADE,
  FOREIGN KEY (livre_id) REFERENCES livres(id) ON DELETE CASCADE
);

-- Créer utilisateur admin (hasher le mot de passe avec BCrypt)
-- Utiliser: https://bcrypt-generator.com/ pour générer le hash
INSERT INTO utilisateurs (username, password, role) 
VALUES ('admin', '\$2a\$12\$...(hash bcrypt)...', 'admin');

EOF
```

### 3️⃣ Configurer les variables d'environnement

**Linux/Mac (bash):**
```bash
export DB_URL="jdbc:mysql://localhost:3306/bibliotheque"
export DB_USERNAME="root"
export DB_PASSWORD="votre_mot_de_passe"
```

**Windows (PowerShell):**
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/bibliotheque"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "votre_mot_de_passe"
```

### 4️⃣ Builder le projet
```bash
cd /path/to/JEE-HIGHTECH-PROJET
mvn clean package -DskipTests

# Vérifier le WAR généré
ls target/bibliotheque-app.war
```

### 5️⃣ Déployer sur Tomcat

**Méthode 1: Copier le WAR**
```bash
# Copier WAR dans répertoire webapps de Tomcat
cp target/bibliotheque-app.war $TOMCAT_HOME/webapps/

# Tomcat décompressera automatiquement
# Accéder à: http://localhost:8080/bibliotheque-app
```

**Méthode 2: Manager Tomcat**
1. Aller sur `http://localhost:8080/manager`
2. Authentifier
3. Upload `target/bibliotheque-app.war`
4. Démarrer l'application

### 6️⃣ Vérifier l'installation
```bash
# Vérifier les logs Tomcat
tail -f $TOMCAT_HOME/logs/catalina.out

# Attendre le message:
# "✅ Pool HikariCP initialisé avec succès!"

# Accéder à l'application
# http://localhost:8080/bibliotheque-app

# Se connecter avec:
# Username: admin
# Password: (le password que vous avez hashé)
```

---

## Phase 2: Tests de Sécurité

### Test 1: BCrypt fonctionnel
```bash
# 1. Aller sur /register
# 2. Créer nouveau compte avec:
#    Username: testuser
#    Password: TestPass123!
# 3. Vérifier BD que password n'est pas en clair:
mysql -u root -p bibliotheque -e "SELECT username, password FROM utilisateurs WHERE username='testuser';"
# Le password doit commencer par: $2a$ (BCrypt signature)
```

### Test 2: Configuration sécurisée
```bash
# 1. Renommer application.properties temporairement:
mv src/main/resources/application.properties src/main/resources/application.properties.bak

# 2. Relancer avec variables d'env uniquement - doit fonctionner

# 3. Remettre le fichier:
mv src/main/resources/application.properties.bak src/main/resources/application.properties
```

### Test 3: Validation d'entrée
```bash
# Test sur /register ou /admin/users:

# ❌ Username trop court (doit rejeter):
# "ab"

# ❌ Password faible (doit rejeter):
# "password"

# ✅ Valides (doivent accepter):
# Username: "valid_user123"
# Password: "MySecure2024!"
```

---

## Phase 3: Déploiement Production (TODO)

### Points de vérification:

- [ ] Certificat SSL/TLS pour HTTPS
- [ ] WAF (Web Application Firewall) configuré
- [ ] Logs centralisés (ELK Stack ou Splunk)
- [ ] Backup automatique BD (cron job)
- [ ] Monitoring (uptime, performance)
- [ ] Rate-limiting API
- [ ] DDoS protection

### Configuration Tomcat production:

```xml
<!-- $TOMCAT_HOME/conf/server.xml -->
<Connector 
    port="8443" 
    protocol="HTTP/1.1"
    SSLEnabled="true"
    keystoreFile="path/to/keystore.jks"
    keystorePass="keystore_password"
/>
```

---

## 🆘 Troubleshooting

### Erreur: "Pool HikariCP initialization failed"
```
Solution:
1. Vérifier les variables d'environnement
2. Vérifier que MySQL est accessible
3. Vérifier les identifiants BD
4. Tester la connexion: mysql -u root -p bibliotheque
```

### Erreur: "BCrypt verifyer() error"
```
Solution:
1. Vérifier le password en BD avec BCrypt signature ($2a$)
2. Créer nouvel utilisateur via RegisterServlet
3. Ne pas utiliser des passwords créés sans BCrypt
```

### Erreur: "Validation failed"
```
Solution:
1. Username: min 3 chars, alphanumériques + underscore
2. Password: min 8 chars + 1 maj + 1 min + 1 chiffre + 1 spécial
3. Titre/Auteur: max 255 chars
```

### Port 8080 déjà utilisé
```bash
# Trouver le processus
lsof -i :8080

# Ou utiliser port différent dans Tomcat
# $TOMCAT_HOME/conf/server.xml: port="9090"
```

---

## 📊 Commandes Utiles

```bash
# Nettoyer et rebuild
mvn clean

# Build uniquement (skip tests)
mvn package -DskipTests

# Exécuter les tests
mvn test

# Générer la documentation Javadoc
mvn javadoc:javadoc

# Vérifier les vulnérabilités des dépendances
mvn dependency-check:check

# Voir les dépendances
mvn dependency:tree
```

---

## 📞 Logs & Debug

### Accéder aux logs Tomcat:
```bash
# Logs principal
tail -f $TOMCAT_HOME/logs/catalina.out

# Logs stderr
tail -f $TOMCAT_HOME/logs/catalina.err

# Logs actions (notre LoggingFilter)
tail -f $TOMCAT_HOME/webapps/bibliotheque-app/WEB-INF/logs/actions.log
```

### Activer debug mode:
```bash
# Ajouter à startup.sh Tomcat:
export JAVA_OPTS="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"

# Connecter debugger sur port 5005
```

---

## ✅ Checklist Final

- [ ] Java 17 installé
- [ ] Maven configuré
- [ ] MySQL accessible
- [ ] Base de données créée
- [ ] Variables d'environnement configurées
- [ ] WAR généré sans erreur
- [ ] Tomcat en cours d'exécution
- [ ] Application accessible (http://localhost:8080/bibliotheque-app)
- [ ] Login fonctionne
- [ ] Admin panel accessible
- [ ] Pool HikariCP initialisé
- [ ] BCrypt fonctionnel
- [ ] Logs générés

**🎉 Déploiement réussi!**
