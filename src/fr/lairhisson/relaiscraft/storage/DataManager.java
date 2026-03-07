package fr.lairhisson.relaiscraft.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.lairhisson.relaiscraft.RelaisCraft;
import fr.lairhisson.relaiscraft.models.PlayerState;
import fr.lairhisson.relaiscraft.models.SessionData;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Gère la persistance des données du plugin (sessions, état joueur, etc.)
 */
public class DataManager {

    private final RelaisCraft plugin;
    private final File dataFile;
    private final Gson gson;

    // Données persistantes
    private PluginData data;

    public DataManager(RelaisCraft plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.data = new PluginData();
    }

    /**
     * Charge les données depuis le fichier JSON
     */
    public void loadData() {
        if (!dataFile.exists()) {
            plugin.getLogger().info("No existing data file found, starting fresh.");
            return;
        }

        try (Reader reader = new FileReader(dataFile)) {
            data = gson.fromJson(reader, PluginData.class);
            if (data == null) {
                data = new PluginData();
            }
            plugin.getLogger().info("Data loaded successfully!");
            plugin.getLogger().info("- Sessions completed: " + data.sessionHistory.size());
            plugin.getLogger().info("- Current session: #" + data.currentSessionNumber);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load data: " + e.getMessage());
            data = new PluginData();
        }
    }

    /**
     * Sauvegarde les données dans le fichier JSON
     */
    public void saveData() {
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }

            try (Writer writer = new FileWriter(dataFile)) {
                gson.toJson(data, writer);
            }
            plugin.getLogger().info("Data saved successfully!");
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save data: " + e.getMessage());
        }
    }

    // ==================== SESSION STATE ====================

    public boolean wasSessionActive() {
        return data.sessionActive;
    }

    public void setSessionActive(boolean active) {
        data.sessionActive = active;
    }

    public boolean wasSessionPaused() {
        return data.sessionPaused;
    }

    public void setSessionPaused(boolean paused) {
        data.sessionPaused = paused;
    }

    public UUID getCurrentPlayerUUID() {
        return data.currentPlayerUUID != null ? UUID.fromString(data.currentPlayerUUID) : null;
    }

    public void setCurrentPlayerUUID(UUID uuid) {
        data.currentPlayerUUID = uuid != null ? uuid.toString() : null;
    }

    public String getCurrentPlayerName() {
        return data.currentPlayerName;
    }

    public void setCurrentPlayerName(String name) {
        data.currentPlayerName = name;
    }

    public int getCurrentSessionNumber() {
        return data.currentSessionNumber;
    }

    public void setCurrentSessionNumber(int number) {
        data.currentSessionNumber = number;
    }

    // ==================== PLAYER STATE ====================

    public PlayerState getSharedPlayerState() {
        return data.sharedPlayerState;
    }

    public void setSharedPlayerState(PlayerState state) {
        data.sharedPlayerState = state;
    }

    // ==================== SESSION HISTORY ====================

    public void addSessionToHistory(SessionData session) {
        data.sessionHistory.add(session);
    }

    public List<SessionData> getSessionHistory() {
        return new ArrayList<>(data.sessionHistory);
    }

    public SessionData getSession(int sessionNumber) {
        return data.sessionHistory.stream()
                .filter(s -> s.getSessionNumber() == sessionNumber)
                .findFirst()
                .orElse(null);
    }

    // ==================== TIMER STATE ====================

    public int getRemainingSeconds() {
        return data.remainingSeconds;
    }

    public void setRemainingSeconds(int seconds) {
        data.remainingSeconds = seconds;
    }

    /**
     * Supprime toutes les données du plugin (reset complet)
     */
    public void deleteAllData() {
        // Réinitialiser les données en mémoire
        this.data = new PluginData();
        
        // Supprimer le fichier data.json
        if (dataFile.exists()) {
            if (dataFile.delete()) {
                plugin.getLogger().info("Data file deleted: " + dataFile.getName());
            }
        }
        
        // Supprimer le fichier shared_playerdata.dat s'il existe
        File sharedPlayerData = new File(plugin.getDataFolder(), "shared_playerdata.dat");
        if (sharedPlayerData.exists()) {
            if (sharedPlayerData.delete()) {
                plugin.getLogger().info("Shared player data deleted: " + sharedPlayerData.getName());
            }
        }
        
        // Supprimer tous les fichiers de logs JSON
        File logsFolder = new File(plugin.getDataFolder(), "logs");
        if (logsFolder.exists() && logsFolder.isDirectory()) {
            File[] logFiles = logsFolder.listFiles();
            if (logFiles != null) {
                for (File logFile : logFiles) {
                    logFile.delete();
                }
            }
            logsFolder.delete();
            plugin.getLogger().info("Logs folder deleted");
        }
        
        plugin.getLogger().info("All plugin data has been deleted");
    }

    // ==================== INNER DATA CLASS ====================

    /**
     * Classe interne pour stocker toutes les données
     */
    private static class PluginData {
        // Session state
        boolean sessionActive = false;
        boolean sessionPaused = false;
        String currentPlayerUUID = null;
        String currentPlayerName = null;
        int currentSessionNumber = 0;
        int remainingSeconds = 0;

        // Player state
        PlayerState sharedPlayerState = null;

        // History
        List<SessionData> sessionHistory = new ArrayList<>();
    }
}
