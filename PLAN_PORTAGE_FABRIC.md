# RelaisCraft Fabric — Cahier des charges / Plan de portage

## 1. Objectif

Porter le plugin PaperMC **RelaisCraft** vers un **mod Fabric server-side** pour Minecraft **1.21.11**, avec intégration native de **ServerReplay** pour l'enregistrement automatique des sessions.

Le mod permet à des YouTubeurs de jouer à tour de rôle dans une seule partie de survie Minecraft. Le joueur change toutes les 3 minutes en conservant exactement le même personnage (position, inventaire, état).

---

## 2. Environnement technique

| Élément           | Choix                                          |
|-------------------|------------------------------------------------|
| Serveur           | Fabric (server-side uniquement)                |
| Version Minecraft | 1.21.11                                        |
| Langage           | Java 17+                                       |
| Build system      | Gradle + Fabric Loom 1.14                      |
| Mappings          | Mojang Mappings (recommandé pour transition 26.1) |
| Config format     | JSON (convention Fabric)                       |
| Permissions       | Niveau OP (pas de dépendance externe)          |
| Dépendances       | Fabric API, ServerReplay                       |

---

## 3. Architecture du mod

### 3.1 Structure du projet

```
relaiscraft-fabric/
├── build.gradle
├── gradle.properties
├── settings.gradle
├── src/
│   └── main/
│       ├── java/
│       │   └── fr/lairhisson/relaiscraft/
│       │       ├── RelaisCraftMod.java          # ModInitializer (entrypoint)
│       │       ├── commands/
│       │       │   └── SessionCommand.java       # Commande /session
│       │       ├── config/
│       │       │   └── ConfigManager.java        # Gestion config JSON
│       │       ├── managers/
│       │       │   ├── SessionManager.java       # Cycle de vie des sessions
│       │       │   ├── PlayerStateManager.java   # Capture/restauration état joueur
│       │       │   ├── TimerManager.java         # Timer ticks + BossBar
│       │       │   ├── FreezeManager.java        # Gel/dégel du monde
│       │       │   ├── BackupManager.java        # Backups ZIP + rollback
│       │       │   ├── ReplayManager.java        # Intégration ServerReplay (API)
│       │       │   └── DataManager.java          # Persistance JSON
│       │       ├── events/
│       │       │   └── PlayerEventHandler.java   # Events joueur (join, quit, bed)
│       │       └── models/
│       │           ├── PlayerState.java          # Modèle état joueur
│       │           └── SessionData.java          # Modèle données session
│       └── resources/
│           └── fabric.mod.json                   # Métadonnées du mod
```

### 3.2 Diagramme des managers

```
RelaisCraftMod (ModInitializer)
├── ConfigManager         ← config.json (lecture/écriture)
├── DataManager           ← data.json (persistance sessions/état)
├── SessionManager        ← orchestre le flow complet
│   ├── PlayerStateManager  ← capture/applique l'état joueur
│   ├── TimerManager        ← countdown ticks + BossBar
│   ├── FreezeManager       ← gel/dégel monde (gamerules + tick freeze)
│   ├── BackupManager       ← backup ZIP à chaque fin de session
│   └── ReplayManager       ← ServerReplay API directe
├── SessionCommand        ← /session (commande Brigadier)
└── PlayerEventHandler    ← events Fabric (ServerPlayConnectionEvents, etc.)
```

---

## 4. Migration API : Paper → Fabric

### 4.1 Équivalences clés

| Fonctionnalité       | Paper/Bukkit                              | Fabric                                                |
|----------------------|-------------------------------------------|-------------------------------------------------------|
| **Entrypoint**       | `JavaPlugin.onEnable()`                   | `ModInitializer.onInitialize()`                       |
| **Commandes**        | `CommandExecutor` + `plugin.yml`          | Brigadier `CommandRegistrationCallback`               |
| **Events joueur**    | `@EventHandler` + `Listener`              | `ServerPlayConnectionEvents.JOIN/DISCONNECT`          |
| **Scheduler**        | `BukkitScheduler.runTaskTimer()`          | `ServerTickEvents.END_SERVER_TICK` ou scheduler custom |
| **BossBar**          | `BossBar.bossBar()` (Adventure)           | `ServerBossEvent` (vanilla NMS)                       |
| **Title**            | `player.showTitle()` (Adventure)          | `ClientboundSetTitleTextPacket` via packets            |
| **Messages chat**    | `Component` (Adventure)                   | `net.minecraft.network.chat.Component` (vanilla)      |
| **GameMode**         | `player.setGameMode()`                    | `player.setGameMode(GameType.SURVIVAL)`               |
| **GameRules**        | `world.setGameRule()`                     | `server.getGameRules().getRule()` + Registry (1.21.11)|
| **Inventaire**       | `player.getInventory()`                   | `player.getInventory()` (ServerPlayer)                |
| **Téléportation**    | `player.teleport(Location)`               | `player.teleportTo(level, x, y, z, yaw, pitch)`      |
| **Ban**              | `BanList.addBan()`                        | `server.getPlayerList().getBans().add()`              |
| **Kick**             | `player.kick(Component)`                  | `player.connection.disconnect(Component)`             |
| **Dispatch cmd**     | `Bukkit.dispatchCommand()`                | `server.getCommands().performPrefixedCommand()`       |
| **Worlds**           | `Bukkit.getWorlds()`                      | `server.getAllLevels()`                               |
| **Config**           | `config.yml` + Bukkit FileConfiguration   | JSON custom (Gson)                                    |
| **Données fichier**  | `plugin.getDataFolder()`                  | `FabricLoader.getInstance().getConfigDir()`           |
| **Sounds**           | `player.playSound()`                      | `player.playNotifySound()` ou packets                 |
| **Potion effects**   | `player.addPotionEffect()`                | `player.addEffect(MobEffectInstance)`                 |

### 4.2 Points d'attention spécifiques à 1.21.11

- **GameRules** : Refactorisées pour utiliser le système de Registry (voir `GameRuleBuilder` de Fabric API)
- **Mappings** : Utiliser Mojang Mappings pour faciliter la transition vers 26.1 (Yarn sera arrêté après 1.21.11)
- **Loom** : Utiliser Fabric Loom 1.14
- **Fabric Loader** : Version 0.18.1+
- **tick freeze** : La commande `/tick freeze` est vanilla depuis 1.20.4, pas besoin d'API spéciale

---

## 5. Fonctionnalités détaillées

### 5.1 Gestion des sessions (SessionManager)

**Flow principal :**
1. Le monde est gelé, aucun joueur en ligne
2. Un joueur rejoint → sa session démarre automatiquement (3 min)
3. Les autres joueurs → mode spectateur
4. Fin du timer (3:00) → freeze + sauvegarde + backup + replay stop + ban + kick all
5. Le prochain joueur rejoint → retour à l'étape 2
6. Déconnexion du joueur actif → pause auto → admin peut `/session skip`

**Actions exposées :**
- `startSession(ServerPlayer)` → démarre une nouvelle session
- `pauseSession()` → met en pause (déconnexion ou admin)
- `resumeSession()` → reprend après pause
- `endCurrentSession()` → fin normale (timer expiré)
- `skipSession()` → termine la session manuellement
- `forceNextPlayer(ServerPlayer)` → passe au joueur suivant

### 5.2 Transfert d'état joueur (PlayerStateManager)

**Données capturées/restaurées :**
- Position (x, y, z) + orientation (yaw, pitch) + monde
- Inventaire complet (36 slots) + armure (4 slots) + offhand
- Ender Chest (27 slots)
- XP (level + progress + total)
- Vie + vie max + faim + saturation + exhaustion
- Effets de potion actifs (type, durée, amplificateur, flags)
- Fire ticks, remaining air, fall distance
- Point de spawn (lit)

**Approche Fabric :**
- Utiliser `ServerPlayer.getInventory()` pour l'inventaire
- Sérialisation via NBT (`CompoundTag`) au lieu de Base64 — plus robuste et natif Minecraft
- `ServerPlayer.saveWithoutId(CompoundTag)` et `ServerPlayer.load(CompoundTag)` pour les données complètes
- Possibilité de sauvegarder le `.dat` natif du joueur comme méthode alternative

### 5.3 Timer strict (TimerManager)

- Timer basé sur les ticks serveur (via `ServerTickEvents.END_SERVER_TICK`)
- Compteur de ticks incrémenté chaque tick → conversion en secondes
- **BossBar** via `ServerBossEvent` (vanilla Minecraft, pas de dépendance Adventure)
  - **Configurable** : possibilité de désactiver la BossBar dans la config
- **Titles** via `ClientboundSetTitleTextPacket` + `ClientboundSetSubtitleTextPacket`
  - **Configurable** : possibilité de désactiver les titles dans la config
- Alertes sonores à 30s et 10s (configurable)

### 5.4 Freeze du monde (FreezeManager)

**Méthodes de freeze :**
1. `/tick freeze` (vanilla 1.20.4+) via `server.getCommands().performPrefixedCommand()`
2. Backup via GameRules :
   - `doDaylightCycle = false`
   - `doWeatherCycle = false`
   - `doMobSpawning = false`
   - `randomTickSpeed = 0`
   - `doFireTick = false`
   - `disableRaids = true`
   - `doInsomnia = false`
   - `doPatrolSpawning = false`
   - `doTraderSpawning = false`
   - `doWardenSpawning = false`

**⚠ Note 1.21.11** : Les GameRules utilisent maintenant le système de Registry. Utiliser `server.getGameRules().getRule(GameRules.RULE_*)` et les méthodes `set()`.

### 5.5 Backups & Rollback (BackupManager)

- Backup ZIP automatique à chaque fin de session
- Nommage : `backup_session{N}_{player}_{date}.zip`
- Contenu : monde complet + données plugin (`data.json`, `shared_playerdata.dat`)
- Nombre maximum configurable (nettoyage des anciens)
- Commande `/session rollback <backup>` → restaure données plugin + instructions pour le monde

### 5.6 Intégration ServerReplay (ReplayManager)

**Intégration directe via l'API Java de ServerReplay** (pas de dispatch de commandes) :

```java
// Dépendance dans build.gradle
dependencies {
    modCompileOnly("maven.modrinth:server-replay:VERSION")
}
```

**Points d'intégration :**

| Moment                | Action ServerReplay                                          |
|-----------------------|--------------------------------------------------------------|
| Début de session      | `startRecording(player)` — enregistrement POV joueur         |
| Début de session      | `startChunkRecording(...)` — enregistrement zone (optionnel) |
| Pause de session      | `stopRecording(player)` — stop car pas de pause native       |
| Reprise de session    | `startRecording(player)` — relance                           |
| Fin de session        | `stopRecording(player)` — arrête avant kick/ban              |
| Skip de session       | `stopRecording(player)` — arrête                             |
| Force next player     | `stopRecording(old)` puis `startRecording(new)`              |
| Shutdown serveur      | `stopAllRecordings()`                                        |

**Gestion de l'absence de ServerReplay :**
- Le mod doit fonctionner même sans ServerReplay installé
- Utiliser `FabricLoader.getInstance().isModLoaded("server-replay")` pour détecter
- Si absent : logs d'avertissement, fonctionnalité désactivée silencieusement

**Configuration replay :**
```json
{
  "replay": {
    "enabled": true,
    "record_player": true,
    "record_chunks": false,
    "chunk_from_x": -5,
    "chunk_from_z": -5,
    "chunk_to_x": 5,
    "chunk_to_z": 5,
    "chunk_dimension": "minecraft:overworld"
  }
}
```

### 5.7 Commande /session (Brigadier)

**Enregistrement** via `CommandRegistrationCallback.EVENT.register()` :

```
/session start <player>     → Démarre manuellement une session
/session pause              → Met la session en pause
/session resume             → Reprend la session en pause
/session next <player>      → Force le passage au joueur suivant
/session skip               → Termine la session en cours
/session status             → Affiche l'état actuel
/session backups            → Liste les backups disponibles
/session rollback <backup>  → Restaure un backup
/session reload             → Recharge la configuration
/session reset [confirm]    → Reset complet
```

**Autocomplétion :** 
- `<player>` → `EntityArgument.player()` ou `GameProfileArgument`
- `<backup>` → `StringArgumentType.string()` avec `SuggestionProvider` custom

**Permissions :** `source.hasPermission(4)` (OP level 4)

### 5.8 Events Fabric

| Event Bukkit             | Équivalent Fabric                                                  |
|--------------------------|--------------------------------------------------------------------|
| `PlayerJoinEvent`        | `ServerPlayConnectionEvents.JOIN`                                  |
| `PlayerQuitEvent`        | `ServerPlayConnectionEvents.DISCONNECT`                            |
| `PlayerBedEnterEvent`    | Callback custom ou mixin `Player.startSleepInBed()`               |
| Server lifecycle         | `ServerLifecycleEvents.SERVER_STARTED`, `SERVER_STOPPING`          |

### 5.9 Nouvelles fonctionnalités (ajouts au portage)

#### 5.9.1 Configuration étendue

```json
{
  "session": {
    "duration_seconds": 180,
    "ban_on_end": true,
    "prevent_consecutive_sessions": true
  },
  "display": {
    "show_bossbar": true,
    "show_titles": true,
    "show_start_effects": true,
    "show_end_effects": true
  },
  "freeze": {
    "use_tick_freeze": true
  },
  "backup": {
    "auto_backup": true,
    "max_backups": 50
  },
  "world": {
    "name": "world"
  },
  "replay": {
    "enabled": false,
    "record_player": true,
    "record_chunks": false,
    "chunk_from_x": -5,
    "chunk_from_z": -5,
    "chunk_to_x": 5,
    "chunk_to_z": 5,
    "chunk_dimension": "minecraft:overworld"
  },
  "messages": {
    "session_start": "{player} commence la session #{session}!",
    "session_end": "{player} a terminé sa session #{session}!",
    "session_pause": "Session mise en pause!",
    "session_resume": "Session reprise!",
    "time_warning_30s": "30 secondes restantes!",
    "time_warning_10s": "10 secondes!"
  }
}
```

#### 5.9.2 Empêcher les sessions consécutives

Si `ban_on_end: false` et `prevent_consecutive_sessions: true` :
- Le joueur peut rester sur le serveur (spectateur) mais ne peut pas être le prochain joueur actif
- Liste des joueurs ayant déjà joué stockée dans `data.json`
- Message explicite si un joueur tente de rejouer

#### 5.9.3 BossBar et Titles configurables

- `show_bossbar: false` → pas de BossBar affichée, mais le timer fonctionne toujours
- `show_titles: false` → pas de titles de début/fin de session
- Les effets sonores restent actifs (configurable séparément si besoin)

---

## 6. Configuration (config.json)

Le fichier de configuration est en JSON, stocké dans `config/relaiscraft/config.json`.

Chargement au démarrage via `Gson`, rechargeable via `/session reload`.

Valeurs par défaut générées automatiquement si le fichier n'existe pas.

---

## 7. Persistance des données (data.json)

Stocké dans `config/relaiscraft/data.json` :

```json
{
  "session_active": false,
  "session_paused": false,
  "current_player_uuid": null,
  "current_player_name": null,
  "current_session_number": 0,
  "remaining_seconds": 0,
  "shared_player_state": { ... },
  "session_history": [
    {
      "session_number": 1,
      "player_uuid": "...",
      "player_name": "...",
      "end_time": 1234567890
    }
  ],
  "played_players": ["uuid1", "uuid2"]
}
```

---

## 8. Dépendances Gradle

### build.gradle (extrait)

```groovy
plugins {
    id 'fabric-loom' version '1.14-SNAPSHOT'
    id 'java'
}

repositories {
    maven { url "https://maven.fabricmc.net/" }
    maven { url "https://api.modrinth.com/maven" }  // Pour ServerReplay
}

dependencies {
    minecraft "com.mojang:minecraft:1.21.11"
    mappings loom.officialMojangMappings()
    modImplementation "net.fabricmc:fabric-loader:0.18.1"
    
    // Fabric API
    modImplementation "net.fabricmc.fabric-api:fabric-api:VERSION"
    
    // ServerReplay (compile-only, optionnel au runtime)
    modCompileOnly "maven.modrinth:server-replay:VERSION"
    
    // Gson (inclus dans Minecraft)
    // Pas besoin de dépendance supplémentaire
}
```

### gradle.properties

```properties
org.gradle.jvmargs=-Xmx2G
minecraft_version=1.21.11
yarn_mappings=1.21.11+build.1
loader_version=0.18.1
mod_version=1.0.0
maven_group=fr.lairhisson
archives_base_name=relaiscraft
```

### fabric.mod.json

```json
{
  "schemaVersion": 1,
  "id": "relaiscraft",
  "version": "${version}",
  "name": "RelaisCraft",
  "description": "Mod de survie à relais pour YouTubeurs",
  "authors": ["Lairhisson"],
  "contact": {},
  "license": "MIT",
  "environment": "server",
  "entrypoints": {
    "main": ["fr.lairhisson.relaiscraft.RelaisCraftMod"]
  },
  "depends": {
    "fabricloader": ">=0.18.1",
    "minecraft": "~1.21.11",
    "fabric-api": "*"
  },
  "suggests": {
    "server-replay": "*"
  }
}
```

---

## 9. Plan de migration classe par classe

### 9.1 RelaisCraft.java → RelaisCraftMod.java

| Aspect              | Avant (Paper)                        | Après (Fabric)                                      |
|---------------------|--------------------------------------|-----------------------------------------------------|
| Classe              | `extends JavaPlugin`                 | `implements ModInitializer`                         |
| Init                | `onEnable()`                         | `onInitialize()` + `ServerLifecycleEvents`          |
| Disable             | `onDisable()`                        | `ServerLifecycleEvents.SERVER_STOPPING`             |
| Commandes           | `getCommand("session")`              | `CommandRegistrationCallback.EVENT`                 |
| Listeners           | `registerEvents(listener, this)`     | `ServerPlayConnectionEvents.JOIN.register(...)`     |
| Logger              | `getLogger()`                        | `LoggerFactory.getLogger("relaiscraft")`            |

### 9.2 SessionCommand.java

| Aspect              | Avant (Paper)                        | Après (Fabric)                                      |
|---------------------|--------------------------------------|-----------------------------------------------------|
| Interface           | `CommandExecutor`, `TabCompleter`    | Brigadier `LiteralArgumentBuilder`                  |
| Permissions         | `sender.hasPermission("...")`        | `source.hasPermission(4)`                           |
| Args                | `String[] args`                      | `StringArgumentType`, `EntityArgument`              |
| Messages            | Adventure `Component`                | Vanilla `net.minecraft.network.chat.Component`      |
| Player lookup       | `Bukkit.getPlayer(name)`             | `EntityArgument.getPlayer(ctx, "player")`           |

### 9.3 PlayerListener.java → PlayerEventHandler.java

| Event               | Paper                                | Fabric                                              |
|---------------------|--------------------------------------|-----------------------------------------------------|
| Join                | `PlayerJoinEvent`                    | `ServerPlayConnectionEvents.JOIN`                   |
| Quit                | `PlayerQuitEvent`                    | `ServerPlayConnectionEvents.DISCONNECT`             |
| Bed                 | `PlayerBedEnterEvent`                | Mixin ou callback custom                            |

### 9.4 TimerManager.java

| Aspect              | Avant (Paper)                        | Après (Fabric)                                      |
|---------------------|--------------------------------------|-----------------------------------------------------|
| Scheduler           | `BukkitScheduler.runTaskTimer()`     | `ServerTickEvents.END_SERVER_TICK` + compteur       |
| BossBar             | `BossBar.bossBar()` Adventure        | `ServerBossEvent` vanilla                           |
| Title               | `player.showTitle()` Adventure       | Packets `ClientboundSetTitleTextPacket`              |
| Sound               | `player.playSound(Sound)`            | `player.playNotifySound(SoundEvent, ...)`           |

### 9.5 FreezeManager.java

| Aspect              | Avant (Paper)                        | Après (Fabric)                                      |
|---------------------|--------------------------------------|-----------------------------------------------------|
| Tick freeze         | `Bukkit.dispatchCommand("tick freeze")` | `server.getCommands().performPrefixedCommand()`  |
| GameRules           | `world.setGameRule(GameRule, value)`  | `server.getGameRules().getRule(GameRules.RULE_*)` + Registry |

### 9.6 BackupManager.java

Très peu de changements car utilise principalement `java.io` / `java.nio` / `java.util.zip` :
| Aspect              | Avant (Paper)                        | Après (Fabric)                                      |
|---------------------|--------------------------------------|-----------------------------------------------------|
| Data folder         | `plugin.getDataFolder()`             | `FabricLoader.getInstance().getConfigDir()`         |
| World folder        | `world.getWorldFolder()`             | `server.getWorldPath(LevelResource.ROOT)`           |
| Save worlds         | `world.save()`                       | `server.saveAllChunks(true, true, true)`            |

### 9.7 PlayerStateManager.java

| Aspect              | Avant (Paper)                        | Après (Fabric)                                      |
|---------------------|--------------------------------------|-----------------------------------------------------|
| Inventaire          | `player.getInventory().getContents()`| `player.getInventory().items` / `.armor` / `.offhand` |
| Sérialisation items | Base64 via `serializeAsBytes()`      | NBT `CompoundTag` via `ItemStack.save(registries)`  |
| Potion effects      | String custom parsing                | `MobEffectInstance.save()` → `CompoundTag`          |
| Bed spawn           | `player.getBedSpawnLocation()`       | `player.getRespawnPosition()`                       |
| Téléportation       | `player.teleport(Location)`          | `player.teleportTo(level, x, y, z, set, yaw, pitch)` |

### 9.8 ConfigManager.java

| Aspect              | Avant (Paper)                        | Après (Fabric)                                      |
|---------------------|--------------------------------------|-----------------------------------------------------|
| Format              | YAML (`config.yml`)                  | JSON (`config.json`)                                |
| Library             | Bukkit FileConfiguration             | Gson                                                |
| Path                | `plugin.saveDefaultConfig()`         | `FabricLoader.getConfigDir() + "/relaiscraft/"`     |

### 9.9 DataManager.java

Peu de changements (déjà en JSON/Gson) :
- Changer le chemin de `plugin.getDataFolder()` vers le config dir Fabric
- Le reste est identique

### 9.10 ReplayManager.java (nouveau)

Intégration directe avec l'API ServerReplay au lieu de dispatch de commandes :
- Vérifier `FabricLoader.getInstance().isModLoaded("server-replay")`
- Appeler l'API Java de ServerReplay pour start/stop les recordings
- Fallback sur les commandes si l'API directe n'est pas disponible

---

## 10. Plan de développement étape par étape

### Phase 1 : Setup du projet (1h)
- [ ] Générer le projet via Fabric Template Mod Generator
- [ ] Configurer `build.gradle`, `gradle.properties`, `fabric.mod.json`
- [ ] Ajouter les dépendances (Fabric API, ServerReplay en compileOnly)
- [ ] Créer la structure de packages
- [ ] Vérifier que le projet compile et le serveur de dev démarre

### Phase 2 : Core — Config et Persistance (2h)
- [ ] Porter `ConfigManager` (YAML → JSON avec Gson)
- [ ] Porter `DataManager` (adapter les chemins)
- [ ] Créer le fichier `config.json` par défaut avec les nouveaux champs
- [ ] Porter les modèles `PlayerState` et `SessionData`

### Phase 3 : Freeze du monde (1h)
- [ ] Porter `FreezeManager`
- [ ] Adapter les GameRules pour le nouveau système Registry de 1.21.11
- [ ] Tester le gel/dégel complet du monde

### Phase 4 : État joueur (3h)
- [ ] Porter `PlayerStateManager`
- [ ] Réécrire la sérialisation des items en NBT (CompoundTag) au lieu de Base64
- [ ] Réécrire la sérialisation des effets de potion en NBT
- [ ] Sérialisation/désérialisation de l'inventaire complet
- [ ] Capture et restauration du bed spawn
- [ ] Tester la capture et restauration complète entre 2 joueurs

### Phase 5 : Timer + Affichage (2h)
- [ ] Porter `TimerManager`
- [ ] Implémenter le timer via `ServerTickEvents.END_SERVER_TICK`
- [ ] Implémenter `ServerBossEvent` pour la BossBar (avec toggle config)
- [ ] Implémenter les Titles via packets (avec toggle config)
- [ ] Implémenter les alertes sonores
- [ ] Respecter la config `show_bossbar` et `show_titles`

### Phase 6 : Session Manager (3h)
- [ ] Porter `SessionManager`
- [ ] Adapter tous les appels Bukkit → Fabric
- [ ] Gérer le ban via `server.getPlayerList().getBans()`
- [ ] Gérer le kick via `player.connection.disconnect()`
- [ ] Implémenter la logique `prevent_consecutive_sessions`
- [ ] Tester le flow complet : start → timer → end → freeze → ban → kick

### Phase 7 : Commande /session (2h)
- [ ] Réécrire `SessionCommand` avec Brigadier
- [ ] Implémenter toutes les sous-commandes avec autocomplétion
- [ ] Messages avec `net.minecraft.network.chat.Component` (formatting vanilla)
- [ ] Tester chaque sous-commande

### Phase 8 : Events joueur (1h)
- [ ] Implémenter `ServerPlayConnectionEvents.JOIN` (auto-start + spectateur)
- [ ] Implémenter `ServerPlayConnectionEvents.DISCONNECT` (pause auto)
- [ ] Implémenter le callback bed (mixin ou event Fabric)
- [ ] Tester le flow : rejoin → auto-resume

### Phase 9 : Backups (1h)
- [ ] Porter `BackupManager`
- [ ] Adapter les chemins (world folder, data folder)
- [ ] Tester backup + restauration

### Phase 10 : Intégration ServerReplay (2h)
- [ ] Implémenter `ReplayManager` avec API directe ServerReplay
- [ ] Détection optionnelle de ServerReplay via `FabricLoader.isModLoaded()`
- [ ] Hook dans SessionManager (start/stop/pause/resume/skip/next)
- [ ] Configuration complète (player recording, chunk recording, dimensions)
- [ ] Tester avec et sans ServerReplay installé

### Phase 11 : Logs et datavisualisation (1h)
- [ ] Sauvegarder les données inventaire/position en JSON après chaque session
- [ ] Format exploitable pour datavisualisation ultérieure
- [ ] Dossier `config/relaiscraft/logs/`

### Phase 12 : Tests et polish (2h)
- [ ] Test complet du flow multi-sessions
- [ ] Test du redémarrage serveur (persistance)
- [ ] Test du rollback
- [ ] Test avec ServerReplay activé
- [ ] Vérification des edge cases (déconnexion, double rejoin, etc.)
- [ ] Cleanup et documentation

---

## 11. Notes techniques importantes

### 11.1 Accéder au MinecraftServer

Dans Fabric, le `MinecraftServer` n'est pas un singleton global comme `Bukkit.getServer()`. Il faut le passer via :
- `ServerLifecycleEvents.SERVER_STARTED` → stocker la référence
- Le passer aux managers lors de l'initialisation
- Ou utiliser le contexte des commandes/events

### 11.2 Thread safety

- Toute modification du monde/joueur doit se faire sur le **server thread**
- Utiliser `server.execute(() -> { ... })` pour scheduler depuis un autre thread
- Les backups ZIP peuvent être faits async, mais `world.save()` doit être sync

### 11.3 Mixins (si nécessaire)

Pour certains événements non couverts par Fabric API (ex: bed enter), il faudra peut-être un mixin :

```java
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "startSleepInBed", at = @At("HEAD"))
    private void onStartSleeping(BlockPos pos, CallbackInfoReturnable<Either> cir) {
        // Notifier le PlayerEventHandler
    }
}
```

Fichier `relaiscraft.mixins.json` à créer dans `resources/`.

### 11.4 ServerReplay API

L'intégration directe nécessitera d'examiner le code source de ServerReplay pour identifier les classes/méthodes publiques :
- Repository : `github.com/senseiwells/ServerReplay`
- Package probable : `me.senseiwells.replay`
- Utiliser la réflexion ou l'accès direct selon ce que l'API expose

Si l'API n'est pas stable/documentée, alternative : dispatcher les commandes `/replay` via `server.getCommands().performPrefixedCommand()`.

### 11.5 Transition vers 26.1

Le mod est préparé pour la transition [voir fabric-12111.md] :
- Utilisation de Mojang Mappings (pas Yarn)
- Pas de dépendance à Intermediary
- Recompilation nécessaire mais pas de refactoring majeur attendu

---

## 12. Checklist de validation finale

- [ ] Le mod compile sans erreurs
- [ ] Le serveur démarre avec le mod installé
- [ ] La config JSON est générée correctement au premier démarrage
- [ ] Le flow complet fonctionne : join → session → timer → end → freeze → kick
- [ ] L'état joueur est parfaitement transféré entre 2 joueurs différents
- [ ] Le ban automatique fonctionne (et est désactivable)
- [ ] La prévention des sessions consécutives fonctionne
- [ ] Les BossBar et Titles sont affichés (et désactivables)
- [ ] La pause auto sur déconnexion fonctionne
- [ ] La reprise auto sur reconnexion fonctionne
- [ ] Les backups sont créés à chaque fin de session
- [ ] Le rollback restaure les données correctement
- [ ] Le mod fonctionne sans ServerReplay (pas de crash)
- [ ] Le mod enregistre les sessions avec ServerReplay quand disponible
- [ ] Les données persistent après un redémarrage serveur
- [ ] Toutes les commandes `/session` fonctionnent avec autocomplétion
- [ ] Les logs JSON sont générés pour datavisualisation
