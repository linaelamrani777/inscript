# TP 2 — Inscript'ENSA (JDBC, DAO, JSP et Administration)

## 1. Environnement
- JDK 21, Apache Tomcat 11, MySQL 8 (`inscript_ensa`)
- Connexion JDBC via `BaseDeDonnees` et `ModuleDaoJdbc`

## 2. Fonctionnalités implémentées
- **DAO JDBC** : `ModuleDao` et `ModuleDaoJdbc` (requêtes paramétrées avec `PreparedStatement`).
- **Servlets & JSP** : `InscritsServlet`, `InscriptionServlet`, `NouveauModuleServlet`, `SupprimerModuleServlet`, `formulaire-module.jsp`, etc.
- **Administration** : ajout et suppression de modules depuis l'interface d'administration.

## 3. Tests effectués et validés
- **Persistance MySQL** : création du module `M299` (*Cloud Computing*, GI, S4, 30 places). Après arrêt et redémarrage complet de Tomcat, `M299` est toujours présent dans `/modules`.
- **Sécurité (Injection SQL)** : test dans la barre de recherche `/recherche` avec le payload `' OR '1'='1`. Résultat : **0 module trouvé** (`Aucun module ne correspond à « ' OR '1'='1 »`), ce qui confirme la protection par `PreparedStatement`.