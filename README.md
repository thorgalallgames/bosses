# Bosses' Rise Expeditions (NeoForge 1.21.1)

Addon pour **Bosses'Rise / Block Factory's Bosses 2.1.2**, équivalent de *Cataclysm Expeditions* pour Cataclysm.

## Fonctionnement
1. La génération naturelle des 5 structures de BFB est désactivée (datapack avec `neoforge:false`).
2. L'**Ancre du hub** (obsidienne ×7 + diamant + perle d'Ender) téléporte au **hub** (dimension `bosses_expeditions:expedition_world`).
3. Dans le hub : un **portail par boss** (Skor, Sirok, Ashlord, Helvar, Nerakyss). Entrer dedans ouvre un **lobby** : la structure se génère immédiatement (barre de boss = progression), les autres joueurs ont 30 s pour rejoindre, puis tout le monde est téléporté.
4. Dans l'expédition : une **Ancre d'expédition** permet de quitter (écran de confirmation). Mourir ou toucher la barrière invisible ramène au hub (sans perte d'inventaire).
5. Cooldown par expédition, configurable. L'**Ancre de retour** (au centre du hub) ramène au point d'origine.

Commandes : `/bossexp leave`, et pour les OP `/bossexp start <id>` (ignore le cooldown) et `/bossexp hub`.

## Compiler
Prérequis : JDK 21 + Gradle (ou le wrapper d'un MDK NeoForge copié ici).
```
gradle build        # le jar sort dans build/libs/
```
Installe-le dans `mods/` avec Bosses'Rise 2.1.2 et GeckoLib 4.8.2.
Pour `gradle runClient`, dépose le jar de Bosses'Rise dans `libs/`.

## Points à calibrer en jeu
Ce code n'a PAS pu être compilé ni testé par son auteur (pas de Minecraft/NeoForge dans l'environnement d'écriture).
- Point d'arrivée : mode `auto` (sol sûr près du bord de la structure). Pour un réglage exact, utilise `/bossexp start <id>` puis la config `teleportOffsets.<id>` = `dx dy dz yaw` depuis le coin minimal de la structure.
- Les structures tour du dragon / arène des Enfers sont multi-pièces : leur entrée réelle n'est pas connue à l'avance.
- Kraken : dimension océan (eau jusqu'à y≈15) ; Helvar : dimension type Nether.

## Obtenir le jar sans rien installer (GitHub)
1. Crée un dépôt GitHub vide et envoie-y le contenu de ce dossier (glisser-déposer sur la page web du dépôt suffit).
2. Onglet **Actions** : le workflow « Build mod » se lance tout seul (sinon « Run workflow »).
3. Une fois terminé (vert), ouvre l'exécution et télécharge l'artefact **bosses_expeditions-jar**.
Si le build échoue, copie le log d'erreur et je corrige.
