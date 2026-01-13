📄 Brief – Plugin Minecraft (Concept YouTube “Survie à relais”)
🎯 Objectif du projet

Créer un plugin Java pour serveur PaperMC permettant à 20 youtubeurs de jouer à tour de rôle dans une seule partie de survie Minecraft, où le joueur change toutes les 3 minutes, en conservant exactement le même personnage (position, inventaire, état).

Le tournage doit pouvoir s’étaler sur plusieurs jours, avec pauses complètes du serveur et backups/rollbacks fiables.

🖥️ Environnement technique

Serveur : PaperMC

Version : 1.21+

Langage : Java

API : Paper API

⚙️ Fonctionnalités obligatoires
1️⃣ Gestion des sessions

Une session = 3 minutes de jeu

Une seule personne peut jouer à la fois

Commandes :

/session start <player>

/session pause

/session resume

/session next

/session status

2️⃣ Freeze total du serveur entre les sessions

Le monde doit être totalement figé hors session

Solutions acceptées :

/tick freeze

Ou gestion interne (gamerules, IA, random ticks, etc.)

Aucun événement ne doit se produire hors session

3️⃣ Transfert complet de l’état du joueur

À la fin d’une session, sauvegarder :

Position

Inventaire

Ender chest

XP

Vie / faim

Effets

Orientation

Au début de la session suivante :

Appliquer exactement le même état au joueur suivant

4️⃣ Timer strict (3 minutes pile)

Timer serveur basé sur les ticks

Compte à rebours visible (BossBar ou ActionBar)

À 3:00 exactement :

Freeze immédiat

Sauvegarde

Kick ou passage en spectateur

5️⃣ Tournage multi-jours

Le serveur peut être :

Redémarré

Éteint plusieurs jours

À la reprise :

Le plugin doit restaurer l’état exact de la dernière session

6️⃣ Backups & Rollback

Backup automatique du monde à chaque fin de session

Format ZIP ou tar

Nomination claire (numéro session / joueur / date)

Commande admin :

/session rollback <session_id>

7️⃣ Sécurité & contrôle

Whitelist automatique

Empêcher tout autre joueur d’interagir

Logs clairs des sessions

8 Logs pour des stats

Sauvegarder en plus les données inventaire et position dans des fichiers json pour faire une datavisualisation plus tard.

🧱 Architecture suggérée

SessionManager

PlayerStateManager

TimerManager

FreezeManager

BackupManager

CommandHandler

🏁 Résultat attendu

Un plugin stable, reproductible, fiable pour un tournage YouTube, permettant de créer une série en plusieurs épisodes sans risque de désynchronisation ou de perte de données.