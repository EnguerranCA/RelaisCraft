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

        plugin.getLogger().info("Configuration loaded!");
        plugin.getLogger().info("- Session duration: " + sessionDurationSeconds + "s");
        plugin.getLogger().info("- Max backups: " + maxBackups);
        plugin.getLogger().info("- Auto backup: " + autoBackup);
        plugin.getLogger().info("- Ban on session end: " + banOnSessionEnd);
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
}
