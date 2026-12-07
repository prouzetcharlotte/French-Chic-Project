# French Chic – Application « Ventes & stock »

Projet de génie logiciel (MAM5 IMAFA, Polytech Nice Sophia). Application de vente en ligne pour l'entreprise French Chic, développée en trois sprints.

## Périmètre

Cas d'utilisation : « Passer commande en ligne ».

- **Sprint 1** : le client voit le produit du jour, choisit une quantité, et le système affiche la quantité restante en stock.
- **Sprint 2** : le client consulte la liste des produits, les ajoute à un panier, consulte son panier, puis valide sa commande en renseignant ses coordonnées (achat en tant qu'invité, paiement à la livraison). Le système vérifie le stock, enregistre la commande avec un numéro de transaction unique, et met à jour les stocks.

## Technologies

- Java
- Java Swing
- SQLite, accès via JPA (Hibernate 7.1, dialecte 'hibernate-community-dialects')
- NetBeans

Au sprint 2, l'application tourne en local sur un seul PC. Les données (produits, stocks, commandes, coordonnées des acheteurs, numéros de transaction) sont enregistrées dans une base SQLite, stockée dans un fichier `frenchchic.db`. Le panier reste en mémoire le temps de la session.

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
- Les commandes et les stocks sont conservés d'un lancement à l'autre.
- Pour repartir des produits de départ : fermer l'application, supprimer `frenchchic.db`, puis relancer.
- Le fichier `frenchchic.db` n'est pas versionné (il est dans le `.gitignore`).

## Lancer les tests unitaires

Clic droit sur le projet > **Test** (ou Alt+F6). Les tests JUnit 4 (`test/frenchchic/model`) vérifient `Product`, `Cart` et `Order`, dont la confirmation de commande en deux temps.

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
