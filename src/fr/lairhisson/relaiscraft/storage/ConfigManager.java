package fr.lairhisson.relaiscraft.storage;

import fr.lairhisson.relaiscraft.RelaisCraft;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Gère la configuration du plugin (config.yml)
 */
public class ConfigManager {

    private final RelaisCraft plugin;

    // Configuration values
    private int sessionDurationSeconds = 180; // 3 minutes par défaut
    private int maxBackups = 50;
    private boolean autoBackup = true;
    private boolean banOnSessionEnd = true;
    private boolean useTickFreeze = true;
    private String worldName = "world"; // Nom du monde principal

    // Replay config
    private boolean replayEnabled = false;
    private boolean replayRecordPlayer = true;
    private boolean replayRecordChunks = false;
    private int replayChunkFromX = -5;
    private int replayChunkFromZ = -5;
    private int replayChunkToX = 5;
    private int replayChunkToZ = 5;
    private String replayChunkDimension = "minecraft:overworld";

    public ConfigManager(RelaisCraft plugin) {
        this.plugin = plugin;
    }

    /**
     * Charge la configuration depuis config.yml
     */
    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        FileConfiguration config = plugin.getConfig();

        sessionDurationSeconds = config.getInt("session.duration-seconds", 180);
        maxBackups = config.getInt("backup.max-backups", 50);
        autoBackup = config.getBoolean("backup.auto-backup", true);
        banOnSessionEnd = config.getBoolean("session.ban-on-end", true);
        useTickFreeze = config.getBoolean("freeze.use-tick-freeze", true);
        worldName = config.getString("world.name", "world");

        // Replay
        replayEnabled = config.getBoolean("replay.enabled", false);
        replayRecordPlayer = config.getBoolean("replay.record-player", true);
        replayRecordChunks = config.getBoolean("replay.record-chunks", false);
        replayChunkFromX = config.getInt("replay.chunk-from-x", -5);
        replayChunkFromZ = config.getInt("replay.chunk-from-z", -5);
        replayChunkToX = config.getInt("replay.chunk-to-x", 5);
        replayChunkToZ = config.getInt("replay.chunk-to-z", 5);
        replayChunkDimension = config.getString("replay.chunk-dimension", "minecraft:overworld");

        plugin.getLogger().info("Configuration loaded!");
        plugin.getLogger().info("- Session duration: " + sessionDurationSeconds + "s");
        plugin.getLogger().info("- Max backups: " + maxBackups);
        plugin.getLogger().info("- Auto backup: " + autoBackup);
        plugin.getLogger().info("- Ban on session end: " + banOnSessionEnd);
        plugin.getLogger().info("- Replay enabled: " + replayEnabled);
    }

    /**
     * Recharge la configuration
     */
    public void reloadConfig() {
        loadConfig();
    }

    // ==================== GETTERS ====================

    public int getSessionDurationSeconds() {
        return sessionDurationSeconds;
    }

    public int getMaxBackups() {
        return maxBackups;
    }

    public boolean isAutoBackup() {
        return autoBackup;
    }

    public boolean isBanOnSessionEnd() {
        return banOnSessionEnd;
    }

    public boolean isUseTickFreeze() {
        return useTickFreeze;
    }

    public String getWorldName() {
        return worldName;
    }

    public boolean isReplayEnabled() {
        return replayEnabled;
    }

    public boolean isReplayRecordPlayer() {
        return replayRecordPlayer;
    }

    public boolean isReplayRecordChunks() {
        return replayRecordChunks;
    }

    public int getReplayChunkFromX() {
        return replayChunkFromX;
    }

    public int getReplayChunkFromZ() {
        return replayChunkFromZ;
    }

    public int getReplayChunkToX() {
        return replayChunkToX;
    }

    public int getReplayChunkToZ() {
        return replayChunkToZ;
    }

    public String getReplayChunkDimension() {
        return replayChunkDimension;
    }
}
