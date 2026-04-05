📄 Brief – Plugin Minecraft (Concept YouTube "Survie à relais")
🎯 Objectif du projet

Créer un plugin Java pour serveur PaperMC permettant à des youtubeurs de jouer à tour de rôle dans une seule partie de survie Minecraft, où le joueur change toutes les 3 minutes, en conservant exactement le même personnage (position, inventaire, état).

Le nombre de participants est variable. Le tournage peut s'étaler sur plusieurs jours, avec pauses complètes du serveur et backups/rollbacks fiables.

🖥️ Environnement technique

Serveur : PaperMC
Version : 1.21+
Langage : Java
API : Paper API

🔄 Flow principal de la partie

1. Le monde est gelé, aucun joueur en ligne
2. Un joueur rejoint le serveur → sa session démarre automatiquement (3 min)
3. Les autres joueurs qui rejoignent sont en mode spectateur
4. À la fin du timer (3:00) :
   - L'état du joueur est sauvegardé (position, inventaire, etc.)
   - Un backup est créé
   - Le joueur est banni (empêche de rejouer)
   - Tous les joueurs (actif + spectateurs) sont kickés
   - Le monde est gelé
5. Le prochain joueur rejoint → retour à l'étape 2
6. Si le joueur actif se déconnecte en cours de session → la session est mise en pause automatiquement → un admin peut `/session skip` pour terminer la session

⚙️ Fonctionnalités

1️⃣ Gestion des sessions

Une session = 3 minutes de jeu (configurable dans config.yml)

Une seule personne peut jouer à la fois

Auto-start : le premier joueur qui rejoint quand aucune session n'est active lance automatiquement la session

Commandes admin :

/session start <player> - Démarre manuellement une session
/session pause - Met la session en pause
/session resume - Reprend la session en pause
/session next <player> - Force le passage au joueur suivant
/session skip - Termine la session en cours (utile quand le joueur actif s'est déconnecté)
/session status - Affiche l'état actuel (session, joueur, timer, monde)
/session backups - Liste les backups disponibles
/session rollback <backup> - Restaure un backup
/session reload - Recharge la configuration
/session reset [confirm] - Reset complet (données + backups, instructions pour régénérer le monde)

2️⃣ Freeze total du serveur entre les sessions

Le monde est totalement figé hors session (gamerules, IA, random ticks désactivés)

Aucun événement ne se produit hors session

Dégel automatique au démarrage d'une session

3️⃣ Transfert complet de l'état du joueur

À la fin d'une session, sauvegarde complète :
- Position + orientation
- Inventaire + Ender chest
- XP
- Vie / faim
- Effets de potion

Au début de la session suivante :
- Application exacte du même état au joueur suivant

4️⃣ Timer strict (3 minutes pile)

Timer serveur basé sur les ticks

Compte à rebours visible via BossBar

À 3:00 exactement : freeze immédiat, sauvegarde, ban, kick all

5️⃣ Tournage multi-jours

Le serveur peut être redémarré ou éteint plusieurs jours

À la reprise : le plugin restaure l'état exact de la dernière session

6️⃣ Backups & Rollback

Backup automatique (ZIP) à chaque fin de session

Nommage : numéro de session / joueur / date

Commande : /session rollback <backup> (restaure les données plugin + instructions pour le monde)

7️⃣ Ban automatique après session

Le joueur qui vient de jouer est automatiquement banni pour empêcher qu'il rejoue (configurable via `ban-on-end` dans config.yml)

8️⃣ Sécurité & contrôle

Whitelist gérée manuellement via la config du serveur Minecraft

Les joueurs non-actifs sont forcés en mode spectateur

Logs clairs des sessions dans la console

Permission requise : `relaiscraft.admin` pour toutes les commandes

9️⃣ Logs pour stats / datavisualisation

Sauvegarde des données inventaire et position en JSON après chaque session pour exploitation ultérieure (datavisualisation)

🔟 Pause auto sur déconnexion

Si le joueur actif se déconnecte, la session est mise en pause automatiquement. Un admin peut alors :
- Attendre que le joueur revienne (reprise auto)
- `/session skip` pour terminer et passer au suivant
- `/session next <player>` pour forcer un autre joueur

🧱 Architecture

SessionManager - Gestion du cycle de vie des sessions
PlayerStateManager - Capture et restauration de l'état joueur
TimerManager - Timer basé sur les ticks + BossBar
FreezeManager - Gel/dégel du monde
BackupManager - Backups ZIP + rollback
ConfigManager - Configuration (config.yml)
DataManager - Persistance des données (JSON)
SessionCommand - Handler de la commande /session
PlayerListener - Events joueur (join, quit, bed)

🏁 Résultat attendu

Un plugin stable, reproductible, fiable pour un tournage YouTube, permettant de créer une série en plusieurs épisodes sans risque de désynchronisation ou de perte de données.
