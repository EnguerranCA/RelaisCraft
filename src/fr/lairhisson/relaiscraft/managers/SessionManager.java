package fr.lairhisson.relaiscraft.managers;

import fr.lairhisson.relaiscraft.RelaisCraft;
import fr.lairhisson.relaiscraft.models.PlayerState;
import fr.lairhisson.relaiscraft.models.SessionData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.UUID;

/**
 * Gère les sessions de jeu - démarrage, pause, arrêt et transitions entre joueurs
 */
public class SessionManager {

    private final RelaisCraft plugin;

    private boolean sessionActive = false;
    private boolean sessionPaused = false;
    private UUID currentPlayerUUID = null;
    private int currentSessionNumber = 0;
    private String currentPlayerName = null;

    public SessionManager(RelaisCraft plugin) {
        this.plugin = plugin;
    }

    /**
     * Démarre une nouvelle session pour un joueur
     */
    public boolean startSession(Player player) {
        if (sessionActive && !sessionPaused) {
            return false; // Session déjà en cours
        }

        // Si c'est une reprise après pause
        if (sessionPaused && currentPlayerUUID != null) {
            return resumeSession();
        }

        currentPlayerUUID = player.getUniqueId();
        currentPlayerName = player.getName();
        currentSessionNumber++;
        sessionActive = true;
        sessionPaused = false;

        plugin.getLogger().info("Starting session #" + currentSessionNumber + " for " + player.getName());

        // Appliquer l'état sauvegardé si existant, sinon préparer le joueur
        PlayerState savedState = plugin.getDataManager().getSharedPlayerState();
        if (savedState != null) {
            plugin.getPlayerStateManager().applyState(player, savedState);
        } else {
            // Première session - configurer le joueur
            player.setGameMode(GameMode.SURVIVAL);
        }

        // Dégeler le monde
        plugin.getFreezeManager().unfreezeWorld();

        // Démarrer le timer
        plugin.getTimerManager().startTimer(player);

        // Effets visuels de démarrage
        showStartEffects(player);

        // Sauvegarder l'état de la session
        saveSessionState();

        return true;
    }

    /**
     * Met la session en pause
     */
    public boolean pauseSession() {
        if (!sessionActive || sessionPaused) {
            return false;
        }

        Player currentPlayer = getCurrentPlayer();
        if (currentPlayer != null) {
            // Sauvegarder l'état actuel du joueur
            PlayerState state = plugin.getPlayerStateManager().captureState(currentPlayer);
            plugin.getDataManager().setSharedPlayerState(state);

            // Mettre le joueur en spectateur
            currentPlayer.setGameMode(GameMode.SPECTATOR);

            // Afficher message de pause
            currentPlayer.sendMessage(Component.text("⏸ Session mise en pause!", NamedTextColor.YELLOW));
        }

        // Arrêter le timer
        plugin.getTimerManager().pauseTimer();

        // Geler le monde
        plugin.getFreezeManager().freezeWorld();

        sessionPaused = true;

        plugin.getLogger().info("Session #" + currentSessionNumber + " paused");

        // Sauvegarder
        saveSessionState();

        return true;
    }

    /**
     * Reprend une session en pause
     */
    public boolean resumeSession() {
        if (!sessionActive || !sessionPaused) {
            return false;
        }

        Player currentPlayer = getCurrentPlayer();
        if (currentPlayer == null || !currentPlayer.isOnline()) {
            plugin.getLogger().warning("Cannot resume - player not online");
            return false;
        }

        // Restaurer l'état du joueur
        PlayerState savedState = plugin.getDataManager().getSharedPlayerState();
        if (savedState != null) {
            plugin.getPlayerStateManager().applyState(currentPlayer, savedState);
        }

        // Dégeler le monde
        plugin.getFreezeManager().unfreezeWorld();

        // Reprendre le timer
        plugin.getTimerManager().resumeTimer(currentPlayer);

        sessionPaused = false;

        // Afficher message de reprise
        currentPlayer.sendMessage(Component.text("▶ Session reprise!", NamedTextColor.GREEN));

        plugin.getLogger().info("Session #" + currentSessionNumber + " resumed for " + currentPlayer.getName());

        return true;
    }

    /**
     * Termine la session actuelle et passe au joueur suivant (ou attend)
     */
    public void endCurrentSession() {
        Player currentPlayer = getCurrentPlayer();

        if (currentPlayer != null && currentPlayer.isOnline()) {
            // Sauvegarder l'état final (données en mémoire pour application rapide)
            PlayerState finalState = plugin.getPlayerStateManager().captureState(currentPlayer);
            plugin.getDataManager().setSharedPlayerState(finalState);

            // Sauvegarder le playerdata natif (toutes les données Minecraft)
            plugin.getPlayerStateManager().savePlayerDataToShared(currentPlayer);

            // Créer un backup
            plugin.getBackupManager().createBackup(currentSessionNumber, currentPlayerName);

            // Effets de fin
            showEndEffects(currentPlayer);

            // Enregistrer dans l'historique
            plugin.getDataManager().addSessionToHistory(new SessionData(
                    currentSessionNumber,
                    currentPlayerUUID,
                    currentPlayerName,
                    System.currentTimeMillis()
            ));

            // Ban du joueur (selon les spécifications)
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (currentPlayer.isOnline()) {
                    Bukkit.getBanList(org.bukkit.BanList.Type.NAME).addBan(
                            currentPlayer.getName(),
                            "§c§lSession terminée!\n§7Merci d'avoir participé à RelaisCraft!",
                            null, // Permanent
                            "RelaisCraft"
                    );
                    currentPlayer.kick(Component.text("Session terminée! Tu as été banni du serveur.\nMerci d'avoir participé!", NamedTextColor.RED));
                }
            }, 60L); // 3 secondes après les effets
        }

        // Geler le monde
        plugin.getFreezeManager().freezeWorld();

        // Arrêter le timer
        plugin.getTimerManager().stopTimer();

        // Réinitialiser pour la prochaine session
        currentPlayerUUID = null;
        currentPlayerName = null;
        sessionActive = false;
        sessionPaused = false;

        // Sauvegarder
        saveSessionState();

        plugin.getLogger().info("Session #" + currentSessionNumber + " ended. World frozen, waiting for next player.");
    }

    /**
     * Force l'arrêt de la session sans backup ni ban (utilisé pour le rollback)
     */
    public void forceEndSession() {
        plugin.getTimerManager().stopTimer();
        
        currentPlayerUUID = null;
        currentPlayerName = null;
        sessionActive = false;
        sessionPaused = false;
        
        plugin.getLogger().info("Session forcefully ended for rollback.");
    }

    /**
     * Passe immédiatement au joueur suivant (commande admin)
     */
    public void forceNextPlayer(Player nextPlayer) {
        if (sessionActive && !sessionPaused) {
            // Sauvegarder l'état du joueur actuel sans le bannir
            Player currentPlayer = getCurrentPlayer();
            if (currentPlayer != null && currentPlayer.isOnline()) {
                PlayerState state = plugin.getPlayerStateManager().captureState(currentPlayer);
                plugin.getDataManager().setSharedPlayerState(state);

                currentPlayer.setGameMode(GameMode.SPECTATOR);
                currentPlayer.sendMessage(Component.text("⏭ Session passée au joueur suivant!", NamedTextColor.YELLOW));
            }

            plugin.getTimerManager().stopTimer();
        }

        // Démarrer avec le nouveau joueur
        currentPlayerUUID = nextPlayer.getUniqueId();
        currentPlayerName = nextPlayer.getName();
        currentSessionNumber++;
        sessionActive = true;
        sessionPaused = false;

        // Appliquer l'état
        PlayerState savedState = plugin.getDataManager().getSharedPlayerState();
        if (savedState != null) {
            plugin.getPlayerStateManager().applyState(nextPlayer, savedState);
        }

        plugin.getFreezeManager().unfreezeWorld();
        plugin.getTimerManager().startTimer(nextPlayer);
        showStartEffects(nextPlayer);

        saveSessionState();
    }

    /**
     * Affiche les effets visuels de début de session
     */
    private void showStartEffects(Player player) {
        // Title
        Title title = Title.title(
                Component.text("SESSION #" + currentSessionNumber, NamedTextColor.GREEN),
                Component.text("C'est ton tour " + player.getName() + "!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(2), Duration.ofMillis(500))
        );
        player.showTitle(title);

        // Son
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);

        // Message console broadcast
        Bukkit.broadcast(Component.text("▶ ", NamedTextColor.GREEN)
                .append(Component.text(player.getName(), NamedTextColor.GOLD))
                .append(Component.text(" commence la session #" + currentSessionNumber + "!", NamedTextColor.GREEN)));
    }

    /**
     * Affiche les effets visuels de fin de session
     */
    private void showEndEffects(Player player) {
        // Title rouge
        Title title = Title.title(
                Component.text("TEMPS ÉCOULÉ!", NamedTextColor.RED),
                Component.text("Session terminée!", NamedTextColor.DARK_RED),
                Title.Times.times(Duration.ofMillis(250), Duration.ofSeconds(2), Duration.ofMillis(500))
        );
        player.showTitle(title);

        // Sons d'alerte
        player.playSound(player.getLocation(), Sound.ENTITY_WITHER_DEATH, 0.5f, 0.5f);

        // Broadcast
        Bukkit.broadcast(Component.text("⏹ ", NamedTextColor.RED)
                .append(Component.text(player.getName(), NamedTextColor.GOLD))
                .append(Component.text(" a terminé sa session #" + currentSessionNumber + "!", NamedTextColor.RED)));
    }

    /**
     * Sauvegarde l'état actuel de la session
     */
    private void saveSessionState() {
        plugin.getDataManager().setSessionActive(sessionActive);
        plugin.getDataManager().setSessionPaused(sessionPaused);
        plugin.getDataManager().setCurrentPlayerUUID(currentPlayerUUID);
        plugin.getDataManager().setCurrentPlayerName(currentPlayerName);
        plugin.getDataManager().setCurrentSessionNumber(currentSessionNumber);
        plugin.getDataManager().saveData();
    }

    /**
     * Restaure l'état de la session depuis les données sauvegardées
     */
    public void restoreSessionState() {
        this.sessionActive = plugin.getDataManager().wasSessionActive();
        this.sessionPaused = plugin.getDataManager().wasSessionPaused();
        this.currentPlayerUUID = plugin.getDataManager().getCurrentPlayerUUID();
        this.currentPlayerName = plugin.getDataManager().getCurrentPlayerName();
        this.currentSessionNumber = plugin.getDataManager().getCurrentSessionNumber();
    }

    // ==================== GETTERS ====================

    public boolean isSessionActive() {
        return sessionActive;
    }

    public boolean isSessionPaused() {
        return sessionPaused;
    }

    public Player getCurrentPlayer() {
        if (currentPlayerUUID == null) return null;
        return Bukkit.getPlayer(currentPlayerUUID);
    }

    public UUID getCurrentPlayerUUID() {
        return currentPlayerUUID;
    }

    public String getCurrentPlayerName() {
        return currentPlayerName;
    }

    public int getCurrentSessionNumber() {
        return currentSessionNumber;
    }
}
