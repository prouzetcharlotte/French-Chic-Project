\# French Chic – Application « Ventes \& stock »



Projet de génie logiciel (MAM5 IMAFA, Polytech Nice Sophia).

Application de vente en ligne pour l'entreprise French Chic, développée en trois sprints.



\## Périmètre



Cas d'utilisation : « Passer commande en ligne ».



\- \*\*Sprint 1\*\* : le client voit le produit du jour, choisit une quantité, et le système affiche la quantité restante en stock.


\## Technologies



\- Java

\- Java Swing

\- NetBeans



Au sprint 1, l'application tourne en local sur un seul PC, sans base de données.



\## Lancer l'application



1\. Cloner le dépôt.

2\. Ouvrir le projet dans NetBeans.

3\. Exécuter le projet (Run Project).



\## Structure du code



Le code suit une architecture en couches Vue - Contrôleur - Métier.

Une couche ne dépend jamais d'une couche qui lui est supérieure.



| Package      | Rôle                                                          | Découpage                        |

|--------------|---------------------------------------------------------------|----------------------------------|

| `vue`        | Présenter les informations et capter les actions du client    | Une classe par écran             |

| `controleur` | Traiter les requêtes et gérer la navigation entre les écrans  | Une classe par cas d'utilisation |

| `metier`     | Gérer les informations métier et les règles de gestion        | Une classe par concept métier    |



\## Méthode de travail



\### Branches



\- `main` : version validée, celle qui est présentée en revue de sprint. On n'y pousse jamais directement.

\- `dev` : branche d'intégration du sprint en cours. On n'y pousse jamais directement.

\- Branches de tâche : créées à partir de `dev`, une par tâche, supprimées après fusion.



\### Nommage des branches



`type/description-courte`, en minuscules, avec des tirets.



\- `feature/` : nouvelle fonctionnalité (ex. `feature/metier-produit`)

\- `fix/` : correction de bug

\- `docs/` : documentation



\### Déroulement d'une tâche



1\. Se placer sur `dev` et récupérer la dernière version : `git checkout dev` puis `git pull`.

2\. Créer sa branche : `git checkout -b feature/ma-tache`.

3\. Faire des commits petits et fréquents.

4\. Pousser la branche et ouvrir une pull request vers `dev`.
5. Faire relire la pull request par un autre membre de l'équipe, qui la valide lui-même sur GitHub (bouton « Approve »). L'auteur ne peut pas valider sa propre pull request.

6\. Fusionner, puis supprimer la branche.



En fin de sprint, quand `dev` est validée, on ouvre une pull request de `dev` vers `main`.



\### Messages de commit



Courts, à l'impératif, décrivant ce que fait le commit.

Exemple : `Ajoute la méthode retirerDuStock à Produit`.



GitHub peut générer automatiquement un message de commit. Il convient et peut être utilisé tel quel.



\### Avant d'ouvrir une pull request



\- Le projet compile et se lance.

\- Le code respecte les couches (pas de logique métier dans la vue).

\- Chaque classe et chaque méthode a son commentaire JavaDoc.



\## Conventions de code



\- Commentaires en JavaDoc, en en-tête de chaque classe et de chaque méthode.

\- Langue des noms (classes, méthodes, variables) : \[à décider après avis de l'enseignante].



\## Équipe



\### Sprint 1



| Membre               | Rôle           |

|----------------------|----------------|

| Katell Nio           | Scrum Master   |

| Zineb Ziad           | Product Owner  |

| Safia Zaari          | Développeuse   |

| Elsa Cateau          | Développeuse   |

| Yseult Canac--Pons   | Développeuse   |

