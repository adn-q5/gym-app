# gym-app : gestion de salle de sport

Application Java Swing (interfaces en **JFrame Form** NetBeans), JDBC et MySQL, d'après le document de conception.

## Lancer le projet dans NetBeans

1. **Base de données** : dans MySQL Workbench (ou en ligne de commande), exécuter dans l'ordre :
   - `sql/schema.sql` (⚠️ supprime puis recrée la base `gym_db`)
   - `sql/data_demo.sql` (données de démonstration)
2. **Connexion** : adapter `URL`, `USER` et `PASSWORD` dans
   `src/main/java/gymapp/dao/DBConnection.java` (par défaut `root` sans mot de passe).
3. **NetBeans** : File > Open Project > choisir le dossier `gym-app` (projet Maven).
   Au premier build, NetBeans télécharge le driver `mysql-connector-j` et JUnit.
4. **Run Project** (F6) : la classe principale est `gymapp.Main`.

Les écrans sont dans `gymapp.ui` : chaque `XxxFrame.java` a son `XxxFrame.form`,
on peut donc les modifier dans l'onglet **Design** (mise en page « Null Layout »).

## Comptes de démonstration

| Login             | Mot de passe | Rôle         |
|-------------------|--------------|--------------|
| `admin`           | `admin123`   | GESTIONNAIRE |
| `yassine@mail.ma` | `adh123`     | ADHERENT     |

Démonstration conseillée : en gestionnaire, inscrire un adhérent et enregistrer un paiement,
créer son compte (écran Adhérents > « Créer un compte »), puis se connecter en tant qu'adhérent :
le paiement apparaît dans « Mes paiements ».

## Architecture (dépendances vers le bas uniquement)

| Package          | Contenu |
|------------------|---------|
| `gymapp.ui`      | 13 JFrame : `LoginFrame`, `MainFrame`, `AdherentFrame`, `FormuleFrame`, `AbonnementFrame`, `PaiementFrame`, `BilanFrame`, `UtilisateurFrame`, `ChangerMotDePasseFrame`, `AdherentHomeFrame`, `MonProfilFrame`, `MonAbonnementFrame`, `MesPaiementsFrame` |
| `gymapp.service` | `AuthService`, `AdherentService`, `FormuleService`, `AbonnementService`, `PaiementService`, `BilanService`, `EspaceAdherentService` |
| `gymapp.dao`     | `CrudDAO<T>`, `DBConnection` (singleton), un DAO par table + `BilanDAO`, uniquement des `PreparedStatement` |
| `gymapp.model`   | `Utilisateur`, `Adherent`, `Formule`, `Abonnement`, `Paiement`, `BilanMensuel`, enums `Role` et `StatutAbonnement` |
| `gymapp.util`    | `PasswordUtil` (SHA-256), `Session` |

## Points ouverts : décisions prises

| # | Décision | Choix retenu |
|---|----------|--------------|
| 1 | 2 ou 3 rôles | **2 rôles** (GESTIONNAIRE, ADHERENT), comme l'UML et le schéma SQL |
| 2 | Classe Seance | **Non ajoutée** (absente de l'UML et du SQL) |
| 3 | `renouveler(Abonnement)` ou `renouveler(Adherent)` | **`renouveler(Adherent, Formule)`** : toujours depuis le dernier abonnement ; formule `null` = garder la formule actuelle |
| 4 | Définition d'une « inscription » dans le bilan | **Premier abonnement d'un adhérent** (les renouvellements ne comptent pas) |
| 5 | Hachage | SHA-256 sans sel (limite à signaler dans la partie sécurité du rapport) |
| 6 | Mot de passe temporaire | Généré aléatoirement à la création du compte adhérent et affiché une seule fois ; `doit_changer_mdp` non implémenté |

Autres règles appliquées : statut d'abonnement calculé (jamais stocké), dateFin = début + durée − 1 jour,
renouvellement = nouvel abonnement, paiement partiel autorisé mais jamais au-delà du reste à payer,
suppression refusée si des données liées existent, l'espace adhérent lit l'identifiant de l'adhérent
dans la `Session` (jamais depuis l'interface).

## Tests

`src/test/java/gymapp/model/ReglesMetierTest.java` (JUnit 5) : date de fin, statut calculé,
invariant rôle/adhérent, hash identique à `SHA2(..., 256)` de MySQL. Clic droit sur le projet > **Test**.
