# Bibliotheque-App — Documentation complète

Dernière mise à jour: 2026-05-09
Dernière révision sécurité: 2026-05-09 (BCrypt, Validation, HikariCP)

## 1. Présentation

Bibliotheque-App est une application web Java EE (JEE) de gestion d'une bibliothèque. Elle implémente un petit système CRUD pour les livres, la gestion des utilisateurs, un module d'emprunts, et une authentification basée sur les sessions HTTP. Le projet suit le pattern MVC (Servlets + JSP + DAO) et utilise Maven pour la construction.

Objectifs pédagogiques couverts:
- Architecture MVC
- Persistences via JDBC (MySQL)
- Gestion des sessions et filtres (authentification / autorisations)
- Journalisation via Filter (logger)
- Suivi des sessions actives via HttpSessionListener
- JSP + JSTL pour les vues
- Intégration d'un framework CSS (Bootstrap)

## 2. Arborescence importante

- `pom.xml` — configuration Maven
- `src/main/java/` — code Java
  - `web/` — Servlets (contrôleurs) : `LoginServlet`, `RegisterServlet`, `LivreServlet`, `EmpruntServlet`, `AdminUsersServlet`, `AdminEmpruntsServlet`, etc.
  - `dao/` — Implémentations DAO pour `Livre`, `Emprunt`, etc.
  - `metier/` — modèles métier : `Livre`, `Emprunt`, `Utilisateur` (selon implémentation)
  - `filter/` — filtres : `SecurityFilter` qui protège les routes et restreint `/admin/*`
  - `listener/` — listeners (ex: compteur d'utilisateurs actifs)
  - `util/` — utilitaires : `DBConnection` (gestion de la connexion JDBC)
- `src/main/webapp/` — JSP et ressources publiques
  - `livres.jsp`, `mesEmprunts.jsp`, `login.jsp`, `register.jsp`, `adminUsers.jsp`, `adminEmprunts.jsp`
  - `header.jspf`, `footer.jspf`, `css/styles.css`

Note: certaines pages JSP d'administration ont été ajoutées pour l'interface admin.

## 3. Stack technique

- Java 17
- Jakarta Servlet API (Servlets + JSP)
- JSTL (JSP Standard Tag Library)
- MySQL (via `mysql-connector-j`)
- **BCrypt** (hashage sécurisé des mots de passe)
- **HikariCP** (pool de connexions performant)
- Maven
- Bootstrap 5 pour le CSS

## 4. Installation et exécution

Prérequis:
- Java 17 JDK
- Maven
- Serveur d'applications compatible Servlet (ex: Apache Tomcat 10+)
- Base de données MySQL accessible

Étapes rapides:

1. **Configurer la base MySQL:**
```bash
CREATE DATABASE bibliotheque;
USE bibliotheque;
# Importer les tables (voir schéma ci-dessous)
```

2. **Configurer les variables d'environnement** (IMPORTANT pour sécurité):

   **Linux/Mac:**
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/bibliotheque"
   export DB_USERNAME="root"
   export DB_PASSWORD="votre_mot_de_passe_secure"
   ```

   **Windows (PowerShell):**
   ```powershell
   $env:DB_URL = "jdbc:mysql://localhost:3306/bibliotheque"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "votre_mot_de_passe_secure"
   ```

3. **Builder et déployer:**
```bash
mvn clean package
# Déployer le WAR généré (target/bibliotheque-app.war) dans Tomcat
```

4. **Accéder à l'application:**
```
http://localhost:8080/bibliotheque-app
```

**Note:** Voir `SECURITY.md` pour les détails complets de configuration sécurisée.

## 5. Base de données — schéma recommandé

Exemples simplifiés (MySQL):

```sql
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
  date_emprunt DATE NOT NULL,
  date_retour DATE,
  FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id),
  FOREIGN KEY (livre_id) REFERENCES livres(id)
);
```

Adaptez les noms/types si votre base est différente.

## 6. Fonctionnalités et mapping aux exigences pédagogiques

1) Respect du pattern MVC
- Contrôleurs: Servlets dans `src/main/java/web/`.
- Modèles: classes dans `src/main/java/metier/` (ex: `Livre`, `Emprunt`).
- DAO: interfaces/implémentations dans `src/main/java/dao/`.

2) Connexion BD et CRUD
- `src/main/java/util/DBConnection.java` gère la connexion JDBC.
- `LivreDAO` / `LivreDAOImpl` : opérations CRUD sur `livres`.
- `EmpruntDAO` / `EmpruntDAOImpl` : gestion des emprunts (création / retour).

3) Recherche par mot-clé
- La vue `livres.jsp` expose un champ de recherche et le `LivreServlet` peut accepter un paramètre `q` (implémentation à vérifier/adapter si besoin).

4) Authentification par session
- `LoginServlet` vérifie les identifiants contre la table `utilisateurs` et stocke `user`, `userId`, `role` dans la `HttpSession`.
- `SecurityFilter` protège les routes et redirige les non-authentifiés vers la page de login.

5) Logger via Filter
- Un Filter (ex: `SecurityFilter` ou un Filter dédié) peut être étendu pour journaliser les actions (date/heure, utilisateur, URL demandée, action). Vérifier l'existence d'un Filter dédié au logging; sinon, il est simple d'en ajouter un (écrire dans un fichier via `java.util.logging` ou `Log4J`).

6) Compteur d'utilisateurs actifs (HttpSessionListener)
- Le projet contient un listener dans `listener/` (ex: `ActiveUsersListener`) qui incrémente/décrémente un compteur lors de la création/destruction de sessions. Cette valeur peut être affichée dans l'admin.

7) Module gestion utilisateurs
- `RegisterServlet` permet l'enregistrement des utilisateurs. `AdminUsersServlet` affiche la liste des utilisateurs; suppression/modification du mot de passe peuvent être ajoutées via des actions admin (si non présentes).

8) Utilisation d'un framework CSS
- Bootstrap 5 est inclus via `header.jspf` et les pages JSP utilisent les classes Bootstrap.

## 7. Fichiers clés (où chercher chaque logique)

- Auth: `src/main/java/web/LoginServlet.java`, `src/main/java/web/RegisterServlet.java`, `src/main/java/web/LogoutServlet.java`
- Sécurité/Filters: `src/main/java/filter/SecurityFilter.java`, `LoggingFilter.java`
- Validation: `src/main/java/util/ValidationUtil.java` (nouveau)
- Configuration: `src/main/java/util/ConfigLoader.java` (nouveau)
- BD: `src/main/java/util/DBConnection.java` (avec HikariCP)
- Livres: `src/main/java/dao/LivreDAO.java`, `LivreDAOImpl.java`, `src/main/java/web/LivreServlet.java`, `src/main/webapp/livres.jsp`
- Emprunts: `src/main/java/dao/EmpruntDAO.java`, `EmpruntDAOImpl.java`, `src/main/java/web/EmpruntServlet.java`, `src/main/webapp/mesEmprunts.jsp`
- Admin: `src/main/java/web/AdminUsersServlet.java`, `AdminEmpruntsServlet.java`, JSPs `adminUsers.jsp`, `adminEmprunts.jsp`
- Configuration: `src/main/resources/application.properties`
- Sécurité: `SECURITY.md`, `.gitignore`

## 8. Sécurité ✅ AMÉLIORÉE

### ✅ Hashage des mots de passe (BCrypt)
- **NOUVEAU:** Tous les mots de passe sont hachés avec BCrypt (12 rounds)
- Les mots de passe en base ne sont jamais en clair
- Critères forts: min 8 chars, majuscule, minuscule, chiffre, caractère spécial

### ✅ Configuration sécurisée (Variables d'environnement)
- **NOUVEAU:** Identifiants BD chargés depuis variables d'environnement (priorité)
- Fallback sur `application.properties` si env vars non définis
- `application.properties` dans `.gitignore` (ne pas commiter!)

### ✅ Pool de connexions (HikariCP)
- **NOUVEAU:** HikariCP remplace `DriverManager.getConnection()`
- Meilleure performance et gestion des ressources
- Configuration optimisée: 5-20 connexions, timeout 30s

### ✅ Validation d'entrées (ValidationUtil)
- **NOUVEAU:** Classe utilitaire `ValidationUtil` pour validation centralisée
- Usernames: 3-50 chars, alphanumériques + underscore
- Textes: 1-255 chars, caractères HTML échappés
- IDs: nombres entiers positifs
- Tous les Servlets valident les entrées avant traitement

### ✅ Protection contre injection SQL
- PreparedStatements utilisés partout (pas de concaténation)

### ✅ Protection contre XSS (Cross-Site Scripting)
- `ValidationUtil.sanitize()` échappe caractères HTML
- JSP utilise `${fn:escapeXml()}` pour l'affichage

### Améliorations recommandées pour Production
- Ajouter rate-limiting (limitation de tentatives de connexion)
- Configurer HTTPS/TLS
- Ajouter un WAF (Web Application Firewall)
- Logs de sécurité centralisés

Voir `SECURITY.md` pour guide complet de sécurité.

## 9. Tests et vérifications rapides

1. Vérifier la connexion DB via `TestConnection` (classe utilitaire fournie) ou lancer `mvn -Dexec.mainClass=TestConnection -Dexec.classpathScope=runtime exec:java`.
2. Créer un compte admin (ou insérer directement dans `utilisateurs` un compte `role='admin'`).
3. Se connecter et vérifier l'accès à `/admin/users` et `/admin/emprunts`.
4. Tester un emprunt: emprunter un livre puis vérifier que `livres.disponible` passe à `false` et que l'entrée apparaît dans `emprunts`.

## 10. Fonctions manquantes / améliorations possibles (liste ouverte)

- Gestion complète des utilisateurs (édition du mot de passe depuis l'UI, suppression sécurisée).
- Page d'administration avec actions (forcer retour d'emprunt, supprimer utilisateur) et confirmation.
- Logger centralisé et rotation de fichiers.
- Tests unitaires / d'intégration (JUnit + Mocking pour DAO).
- Hachage des mots de passe (priorité sécurité).

## 11. Contact / démo

Pour la démonstration: exécuter `mvn clean package`, déployer le WAR sur Tomcat, créer un compte admin puis naviguer vers `http://localhost:8080/<context>/admin/users`.

---

Si vous voulez, je peux:
- Générer un `README.md` avec instructions d'installation simplifiées.
- Ajouter un endpoint / bouton dans `adminUsers.jsp` pour afficher la répartition `admin` vs `user` (statistiques).
- Implémenter le logging Filter qui écrit les lignes de log dans `logs/actions.log`.

Dites-moi quelle(s) action(s) je dois faire ensuite.
