package fr.lairhisson.relaiscraft.managers;

import fr.lairhisson.relaiscraft.RelaisCraft;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Gère l'intégration avec ServerReplay pour enregistrer automatiquement les sessions.
 * Dispatche les commandes /replay au début et à la fin de chaque session.
 */
public class ReplayManager {

    private final RelaisCraft plugin;

    private boolean currentlyRecording = false;
    private String recordingPlayerName = null;
    private String currentChunkRecordingName = null;

    public ReplayManager(RelaisCraft plugin) {
        this.plugin = plugin;
    }

    /**
     * Démarre l'enregistrement pour une session
     */
    public void startRecording(Player player, int sessionNumber) {
        if (!plugin.getConfigManager().isReplayEnabled()) return;

        // Enregistrement du joueur
        if (plugin.getConfigManager().isReplayRecordPlayer()) {
            String cmd = "replay start players " + player.getName();
            plugin.getLogger().info("[Replay] Starting player recording: " + cmd);
            boolean success = Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            if (success) {
                recordingPlayerName = player.getName();
            } else {
                plugin.getLogger().warning("[Replay] Failed to start player recording. Is ServerReplay installed?");
            }
        }

        // Enregistrement de chunks
        if (plugin.getConfigManager().isReplayRecordChunks()) {
            startChunkRecording(sessionNumber);
        }

        currentlyRecording = true;
        plugin.getLogger().info("[Replay] Recording started for session #" + sessionNumber);
    }

    /**
     * Arrête l'enregistrement en cours (fin de session normale)
     */
    public void stopRecording() {
        if (!plugin.getConfigManager().isReplayEnabled() || !currentlyRecording) return;

        stopPlayerRecording();
        stopChunkRecording();

        currentlyRecording = false;
        plugin.getLogger().info("[Replay] Recording stopped.");
    }

    /**
     * Arrête l'enregistrement du joueur par son nom (utile quand le joueur est déjà déconnecté)
     */
    public void stopRecordingForPlayer(String playerName) {
        if (!plugin.getConfigManager().isReplayEnabled() || !currentlyRecording) return;

        if (playerName != null && plugin.getConfigManager().isReplayRecordPlayer()) {
            String cmd = "replay stop players " + playerName;
            plugin.getLogger().info("[Replay] Stopping player recording: " + cmd);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }

        stopChunkRecording();

        recordingPlayerName = null;
        currentlyRecording = false;
    }

    private void stopPlayerRecording() {
        if (recordingPlayerName != null && plugin.getConfigManager().isReplayRecordPlayer()) {
            String cmd = "replay stop players " + recordingPlayerName;
            plugin.getLogger().info("[Replay] Stopping player recording: " + cmd);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            recordingPlayerName = null;
        }
    }

    private void startChunkRecording(int sessionNumber) {
        int fromX = plugin.getConfigManager().getReplayChunkFromX();
        int fromZ = plugin.getConfigManager().getReplayChunkFromZ();
        int toX = plugin.getConfigManager().getReplayChunkToX();
        int toZ = plugin.getConfigManager().getReplayChunkToZ();
        String dimension = plugin.getConfigManager().getReplayChunkDimension();

        currentChunkRecordingName = "RelaisCraft-S" + sessionNumber;

        String cmd = String.format("replay start chunks from %d %d to %d %d in %s named %s",
                fromX, fromZ, toX, toZ, dimension, currentChunkRecordingName);
        plugin.getLogger().info("[Replay] Starting chunk recording: " + cmd);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
    }

    private void stopChunkRecording() {
        if (currentChunkRecordingName != null && plugin.getConfigManager().isReplayRecordChunks()) {
            String cmd = "replay stop chunks named \"" + currentChunkRecordingName + "\"";
            plugin.getLogger().info("[Replay] Stopping chunk recording: " + cmd);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            currentChunkRecordingName = null;
        }
    }

    /**
     * Arrête tous les enregistrements en cours (utilisé au shutdown du plugin)
     */
    public void stopAllRecordings() {
        if (!currentlyRecording) return;

        plugin.getLogger().info("[Replay] Stopping all recordings (plugin shutdown)...");
        stopPlayerRecording();
        stopChunkRecording();
        currentlyRecording = false;
    }

    public boolean isCurrentlyRecording() {
        return currentlyRecording;
    }
}
