# French Chic – Application « Ventes & stock »

Projet de génie logiciel (MAM5 IMAFA, Polytech Nice Sophia). Application de vente en ligne pour l'entreprise French Chic, développée en trois sprints.

## Périmètre

Cas d'utilisation : « Passer commande en ligne ».

- **Sprint 1** : le client voit le produit du jour, choisit une quantité, et le système affiche la quantité restante en stock.
- **Sprint 2** : le client consulte la liste des produits, les ajoute à un panier, consulte son panier, puis valide sa commande en renseignant ses coordonnées (achat en tant qu'invité, paiement à la livraison). Le système vérifie le stock, enregistre la commande avec un numéro de transaction unique, et met à jour les stocks.
- **Sprint 3** : le client filtre le catalogue par catégorie (Tous, Pulls, Robes, Accessoires) ou recherche un produit par mot-clé. Il peut ajouter un produit au panier en 3 clics maximum depuis l'accueil (par exemple « Robes » puis « Ajouter au panier », la quantité étant à 1 par défaut). Le système contrôle le format des coordonnées de l'acheteur : champs obligatoires, téléphone à 10 chiffres, adresse mail de la forme nom@domaine.ext. Dette technique du sprint 2 réglée : la persistance utilise JPA (Hibernate) à la place des requêtes JDBC écrites à la main. Le produit le plus populaire est mis en avant sur l'accueil (« Coup de cœur »).

## Technologies

- Java
- Java Swing
- SQLite, accès via JPA (Hibernate 7.1, dialecte 'hibernate-community-dialects')
- NetBeans

Au sprint 2, l'application tourne en local sur un seul PC. Les données (produits, stocks, commandes, coordonnées des acheteurs, numéros de transaction) sont enregistrées dans une base SQLite, stockée dans un fichier `frenchchic.db`. Le panier reste en mémoire le temps de la session.

Au sprint 3, la base enregistre aussi les catégories de produits, et l'accès à la base passe par JPA : la configuration se trouve dans `src/META-INF/persistence.xml` (unité de persistance `frenchchicPU`). Hibernate crée et met à jour les tables (`product`, `category`, `customer_order`, `order_line`) à partir des entités JPA.

## Lancer l'application

Il faut un JDK Java 11 ou plus récent et NetBeans.

1. Cloner le dépôt et se placer sur la branche voulue.
2. Ouvrir le projet dans NetBeans.
3. Les bibliothèques sont fournies dans `lib/` et déjà déclarées dans le projet : driver SQLite (`sqlite-jdbc`), JPA (`jakarta.persistence-api`) et Hibernate avec ses dépendances. Rien à installer.
4. **Sprint 3 :** si un ancien fichier `frenchchic.db` (créé avant le passage à JPA) existe, supprimez-le avant le premier lancement. Hibernate recrée la base et les produits de départ automatiquement.
5. Lancer l'application : clic droit sur `src/frenchchic/Main.java` > **Run File** (ou Run Project).

L'écran d'accueil s'ouvre avec la liste des produits.

### Base de données

- Au premier lancement, le fichier `frenchchic.db` est créé à la racine du projet, avec trois produits de départ : Pull en lin (29,99 €, stock 12), Robe en lin (45,00 €, stock 5) et Écharpe en laine (15,00 €, stock 0).
- **Sprint 3 :** la base est aussi créée avec trois catégories : Pull en lin → Pulls, Robe en lin → Robes, Écharpe en laine → Accessoires.
- Les commandes et les stocks sont conservés d'un lancement à l'autre.
- Pour repartir des produits de départ : fermer l'application, supprimer `frenchchic.db`, puis relancer.
- Le fichier `frenchchic.db` n'est pas versionné (il est dans le `.gitignore`).

## Lancer les tests unitaires

Clic droit sur le projet > **Test** (ou Alt+F6). Les tests JUnit 4 (`test/frenchchic/model`) vérifient `Product`, `Cart` et `Order`, dont la confirmation de commande en deux temps.

**Sprint 3 :** de nouveaux tests sont ajoutés :

- `test/frenchchic/model` : `BuyerInfoValidator` (champs obligatoires, téléphone, adresse mail) ;
- `test/frenchchic/controller` : `PurchaseController`, qui rejoue les tests de qualification à partir des saisies de la vue (ce qui ne se voit qu'à l'écran est vérifié à la main) ;
- `test/frenchchic/persistence` : conservation des données après relance (T6, T12 et T23 avec JPA).

Les tests qui utilisent la base mettent de côté le vrai fichier `frenchchic.db` et travaillent sur une base neuve, remise aux données de départ avant chaque test (`TestDatabase`). Le vrai fichier est remis en place à la fin.

## Structure du code

Le code suit une architecture en couches Vue - Contrôleur - Métier, complétée au sprint 2 par une couche Persistance. Une couche ne dépend jamais d'une couche qui lui est supérieure : la vue ne connaît que le contrôleur, et seule la persistance accède à la base de données.

| Package | Rôle | Découpage |
|---|---|---|
| `view` | Présenter les informations et capter les actions du client | Une classe par écran : `HomeView`, `CartView`, `DeliveryInfoView`, `ConfirmationView` (et `SwingTheme` pour la charte graphique commune) |
| `controller` | Traiter les requêtes et gérer la navigation entre les écrans | Une classe par cas d'utilisation : `PurchaseController` |
| `model` | Gérer les informations métier et les règles de gestion | Une classe par concept métier : `Product`, `Cart`, `CartLine`, `Order`, `OrderLine` |
| `persistence` | Enregistrer et relire les données dans la base | `ProductRepository`, `OrderRepository` (et `Database` pour la connexion) |
x
Ordre des couches, de haut en bas : `view`, `controller`, `persistence`, `model`.

**Sprint 3 :** l'architecture ne change pas. Ajout de `Category` et `BuyerInfoValidator` dans `model`, et de `CategoryRepository` dans `persistence`.

## Méthode de travail

### Branches

- `main` : version validée, celle qui est présentée en revue de sprint. On n'y pousse jamais directement.
- `dev` : branche d'intégration du sprint en cours. On n'y pousse jamais directement.
- Branches de tâche : créées à partir de `dev`, une par tâche, supprimées après fusion.

### Nommage des branches

`type/description-courte`, en minuscules, avec des tirets.

- `feature/` : nouvelle fonctionnalité (ex. `feature/metier-produit`)
- `fix/` : correction de bug
- `docs/` : documentation

### Déroulement d'une tâche

1. Se placer sur `dev` et récupérer la dernière version : `git checkout dev` puis `git pull`.
2. Créer sa branche : `git checkout -b feature/ma-tache`.
3. Faire des commits petits et fréquents.
4. Pousser la branche et ouvrir une pull request vers `dev`.
5. Faire relire la pull request par un autre membre de l'équipe, qui la valide lui-même sur GitHub (bouton « Approve »). L'auteur ne peut pas valider sa propre pull request.
6. Fusionner, puis supprimer la branche.

En fin de sprint, quand `dev` est validée, on ouvre une pull request de `dev` vers `main`.

### Messages de commit

Courts, à l'impératif, décrivant ce que fait le commit. Exemple : `Ajoute la méthode retirerDuStock à Produit`.

### Avant d'ouvrir une pull request

- Le projet compile et se lance.
- Le code respecte les couches (pas de logique métier dans la vue).
- Chaque classe et chaque méthode a son commentaire JavaDoc.

## Conventions de code

- Commentaires en JavaDoc, en en-tête de chaque classe et de chaque méthode.
- Langue des noms (classes, méthodes, variables) : [à décider après avis de Mme Occello].

## Équipe

### Sprint 3

| Membre | Rôle |
|---|---|
| Elsa Catteau | Product Owner |
| Charlotte Prouzet | Scrum Master |
| Yseult Canac--Pons | Développement |
| Katell Nio | Développement |
| Safia Zaari | Développement |
| Zineb Ziad | Développement |

### Sprint 2

| Membre | Rôle |
|---|---|
| Yseult Canac--Pons | Product Owner |
| Safia Zaari | Scrum Master |
| Elsa Catteau | Développement |
| Katell Nio | Développement |
| Charlotte Prouzet | Développement |
| Zineb Ziad | Développement |

### Sprint 1

| Membre | Rôle |
|---|---|
| Katell Nio | Scrum Master |
| Zineb Ziad | Product Owner |
| Safia Zaari | Développeuse |
| Elsa Catteau | Développeuse |
| Yseult Canac--Pons | Développeuse |
| Charlotte Prouzet | Développeuse |
