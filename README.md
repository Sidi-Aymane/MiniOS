# MiniOS

MiniOS est un simulateur de système d’exploitation écrit en Java. Son bureau graphique permet de lancer des applications et d’observer comment leurs processus se partagent 300 Mo de mémoire simulée.

## Fonctionnalités

- Suivre les processus actifs et la mémoire disponible, arrêter un processus et consulter l’historique des événements.
- Créer, modifier et renommer des documents texte, puis les restaurer ou les supprimer depuis la corbeille.
- Effectuer des calculs avec la calculatrice intégrée.

Les documents, la corbeille et l’historique sont conservés localement dans `donnees/`. MiniOS crée les fichiers nécessaires au fil de l’utilisation.

## Documentation du projet

- [Cahier des charges](docs/Cahier_des_charges_MiniOS_POO.pdf)
- [Rapport de projet](docs/Rapport_final_MiniOS.pdf)
- [Diagramme de classes UML](docs/diagramme_classes.mmd)

## Technologies et prérequis

L’application utilise Java et Swing, avec une architecture modèle-vue-contrôleur. Elle dépend uniquement de la bibliothèque standard Java.

Pour utiliser les scripts fournis, prévoir Windows avec PowerShell et un JDK (version testée : 21). Les commandes `javac` et `java` doivent être accessibles dans le `PATH`. Le bureau MiniOS et les tests Swing nécessitent une session graphique.

## Compilation et exécution

Après le clonage, ouvrir PowerShell à la racine du projet. Pour compiler les sources et copier le logo dans `bin/` :

```powershell
.\compiler.ps1
```

Pour ouvrir MiniOS, lancer la commande suivante. Elle recompile automatiquement le projet et peut donc être utilisée dès le premier lancement.

```powershell
.\lancer.ps1
```

Si Windows bloque les scripts locaux, exécuter `Set-ExecutionPolicy -Scope Process RemoteSigned` dans cette fenêtre PowerShell, puis relancer la commande. Ce réglage expire à la fermeture de la session.

## Tests

```powershell
.\tester.ps1                 # Modèle et persistance après redémarrage
.\tester.ps1 -AvecInterface  # Inclut aussi les tests du bureau Swing
```
