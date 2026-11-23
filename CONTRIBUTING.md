# Guide Git : cloner le repo et travailler dessus

Ce guide explique pas à pas comment récupérer le projet sur ton ordinateur, puis comment envoyer tes modifications. Les commandes sont à taper dans un terminal : **Git Bash** sur Windows.

**Ouvrir Git Bash dans le bon dossier** : les commandes Git s'appliquent au dossier dans lequel se trouve le terminal. Deux façons de s'y placer :

- **Depuis le menu Démarrer** : chercher « Git Bash » dans tes applications, l'ouvrir, puis se déplacer jusqu'au dossier avec `cd`, par exemple `cd ~/Documents/NetBeansProjects/Sprint12026`.
- **Depuis l'explorateur de fichiers** (le plus simple) : ouvrir le dossier voulu, faire un clic droit dans un espace vide, choisir **Afficher d'autres options**, puis **Open Git Bash here**. Le terminal s'ouvre directement au bon endroit.

Le chemin du dossier actuel s'affiche en jaune au-dessus de chaque ligne de commande : vérifie-le avant de lancer une commande.

**Ce qui se fait une seule fois, et ce qui se fait à chaque séance :**

| Quand | Quoi | Section |
| --- | --- | --- |
| Une seule fois | Configurer ton nom et ton adresse | 2 |
| Une seule fois | Cloner le repo | 4 |
| À chaque séance | Ouvrir Git Bash dans le dossier du projet, puis `git pull` | 5 |
| À chaque séance | `git add`, `git commit`, `git push` pour envoyer ton travail | 5 |
| À chaque nouvelle tâche | Créer une branche, puis la supprimer une fois fusionnée | 6 |

## 1. Installer Git

Vérifier que git est bien installé :

```bash
git --version
```

Si un numéro de version s'affiche (par exemple `git version 2.47.0`), c'est bon.

## 2. Configurer ton identité (une seule fois)

Git signe chaque modification avec ton nom et ton adresse. Utilise la même adresse que sur ton compte GitHub.

```bash
git config --global user.name "Prénom Nom"
git config --global user.email "ton.adresse@mail.com"
```

## 3. Accéder au repo

Sur la page du repo, cliquer sur le bouton vert **Code**, onglet **HTTPS**, et copier l'URL. Elle ressemble à :

```text
https://github.com/<propriétaire-du-repo>/Sprint12026.git
```

Remplace `<propriétaire-du-repo>` par le pseudo GitHub de la personne qui a créé le repo. Il est affiché en haut à gauche de la page du repo, juste avant son nom. Le plus sûr reste de copier l'URL directement depuis le bouton **Code**.

## 4. Cloner le repo sur ton ordinateur (une seule fois)

Se placer dans le dossier où tu veux ranger le projet, puis cloner avec l'URL copiée :

```bash
cd ~/Documents
git clone https://github.com/<propriétaire-du-repo>/Sprint12026.git
cd Sprint12026
```

Un dossier `Sprint12026` est créé avec tout le projet et son historique. Tu peux l'ouvrir dans ton IDE (NetBeans…).

Le clonage ne se fait **qu'une seule fois**. Les fois suivantes, il suffit d'ouvrir Git Bash dans le dossier `Sprint12026` et de faire `git pull` pour récupérer les nouveautés. Recloner créerait une deuxième copie du projet, séparée de la première.

**Connexion à GitHub** : la première fois que Git communique avec GitHub, il demande de te connecter. Sur Windows, une fenêtre de connexion s'ouvre en général dans le navigateur : il suffit de valider.

## 5. Travailler au quotidien

À chaque séance de travail, toujours dans le dossier du projet :

```bash
# 1. Récupérer les dernières modifications des autres
git pull

# 2. ... modifier les fichiers ...

# 3. Voir ce qui a changé
git status

# 4. Enregistrer les nouveaux fichiers et ceux qui ont été modifiés
git add .

# 5. Les enregistrer avec un message clair
git commit -m "Ajout de la page panier"

# 6. Les envoyer sur GitHub
git push
```

**Règle d'or** : toujours faire `git pull` avant de commencer. Ça évite la plupart des conflits.

Conseils pour les commits :

- un commit = une modification cohérente, par exemple une nouvelle fonctionnalité (une fois qu'elle est terminée), ou encore une correction de bug ;

## 6. Travailler sur une branche (recommandé en groupe)

Une branche permet de travailler sur ta fonctionnalité sans toucher à `dev` tant qu'elle n'est pas prête.

### Une branche par tâche

Pour chaque fonctionnalité à implémenter ou chaque bug à corriger, on crée une nouvelle branche à partir de `dev`. Une fois que la pull request de cette branche vers `dev` a été acceptée et fusionnée, la branche a terminé son travail : elle peut et doit être supprimée (voir plus bas).

### Nommer ses branches

Le nom commence par un préfixe qui indique le type de travail, suivi d'une description courte, en minuscules et avec des tirets :

| Préfixe | Utilisation | Exemple |
| --- | --- | --- |
| `feature-` | Nouvelle fonctionnalité | `feature-page-panier` |
| `fix-` | Correction de bug | `fix-calcul-total` |
| `refactor-` | Réorganisation du code, sans changer son comportement | `refactor-classe-produit` |
| `docs-` | Documentation (README, commentaires) | `docs-readme` |
| `test-` | Ajout ou modification de tests | `test-panier` |

Pas de panique si un nom ne respecte pas parfaitement la convention : ce n'est pas grave et ça ne casse rien. Le but est surtout de prendre l'habitude, car c'est une pratique courante en entreprise.

### Créer sa branche et l'envoyer

```bash
# Commencer depuis la dernière version de dev
git checkout dev
git pull

# Créer ta branche et t'y placer
git checkout -b feature-page-panier

# ... travailler, puis git add / git commit comme d'habitude ...

# Premier envoi de la branche sur GitHub
git push -u origin feature-page-panier

# Envois suivants
git push
```

Ensuite, sur la page du repo GitHub, cliquer sur **Compare & pull request** pour proposer de fusionner ta branche dans `dev`. Une autre personne du groupe relit, puis clique sur **Merge**.

### Supprimer la branche après la fusion

Une fois la pull request acceptée et fusionnée dans `dev` :

```bash
# 1. Revenir sur dev et récupérer le travail fusionné
git checkout dev
git pull

# 2. Supprimer la branche sur ton ordinateur
git branch -d feature-page-panier

# 3. Supprimer la branche sur GitHub (si ce n'est pas déjà fait)
git push origin --delete feature-page-panier

# 4. Nettoyer la liste des branches supprimées sur GitHub
git fetch --prune
```

Juste après le merge, GitHub affiche aussi un bouton **Delete branch** sur la page de la pull request. Si tu l'utilises, l'étape 3 n'est plus nécessaire.

Si `git branch -d` refuse avec le message `not fully merged`, vérifie d'abord sur GitHub que la pull request a bien été fusionnée. Si c'est le cas, tu peux forcer la suppression avec `git branch -D feature-page-panier` (D majuscule). Attention : cette commande supprime la branche même si son travail n'a pas été fusionné.

## 7. Problèmes fréquents

| Message ou situation | Ce qui se passe | Que faire |
| --- | --- | --- |
| `rejected ... fetch first` au moment du `push` | Quelqu'un a envoyé des modifications avant toi | `git pull`, puis `git push` |
| `CONFLICT (content)` après un `pull` | Deux personnes ont modifié les mêmes lignes | Ouvrir le fichier, garder la bonne version entre les marqueurs `<<<<<<<` et `>>>>>>>`, supprimer les marqueurs, puis `git add .` et `git commit` |
| `Authentication failed` | Mot de passe refusé | Utiliser la connexion via le navigateur ou un Personal Access Token |
| `Repository not found` | Pas d'accès au repo, ou URL fausse | Vérifier l'URL et que l'invitation a bien été acceptée |
| `not a git repository` | Le terminal n'est pas dans le dossier du projet | `cd Sprint12026` |

## Aide-mémoire

| Commande | À quoi elle sert |
| --- | --- |
| `git clone <url>` | Copier le repo sur ton ordinateur (une seule fois) |
| `git pull` | Récupérer les modifications des autres |
| `git status` | Voir ce qui a changé |
| `git add .` | Préparer toutes les modifications |
| `git commit -m "message"` | Enregistrer les modifications |
| `git push` | Envoyer sur GitHub |
| `git checkout -b <nom>` | Créer une branche et s'y placer |
| `git checkout <nom>` | Changer de branche |
| `git branch -d <nom>` | Supprimer une branche sur ton ordinateur (une fois fusionnée) |
| `git push origin --delete <nom>` | Supprimer une branche sur GitHub |
| `git fetch --prune` | Nettoyer la liste des branches supprimées sur GitHub |
| `git log --oneline` | Voir l'historique des commits |
