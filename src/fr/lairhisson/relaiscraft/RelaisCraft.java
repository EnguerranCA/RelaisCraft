package fr.lairhisson.relaiscraft;

import fr.lairhisson.relaiscraft.commands.SessionCommand;
import fr.lairhisson.relaiscraft.listeners.PlayerListener;
import fr.lairhisson.relaiscraft.managers.*;
import fr.lairhisson.relaiscraft.storage.ConfigManager;
import fr.lairhisson.relaiscraft.storage.DataManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

/**
 * RelaisCraft - Plugin de survie à relais pour YouTubeurs
 * Permet à des joueurs de jouer à tour de rôle dans une même partie
 * en conservant exactement le même personnage (position, inventaire, état).
 *
 * @author Lairhisson
 */
public class RelaisCraft extends JavaPlugin {

    private static RelaisCraft instance;

    // Managers
    private ConfigManager configManager;
    private DataManager dataManager;
    private SessionManager sessionManager;
    private PlayerStateManager playerStateManager;
    private TimerManager timerManager;
    private FreezeManager freezeManager;
    private BackupManager backupManager;
    private ReplayManager replayManager;

    @Override
    public void onEnable() {
        instance = this;
        long startTime = System.currentTimeMillis();

        getLogger().info("╔══════════════════════════════════════╗");
        getLogger().info("║      RelaisCraft - Enabling...       ║");
        getLogger().info("╚══════════════════════════════════════╝");

        // Initialisation des managers
        initializeManagers();

        // Enregistrement des commandes
        registerCommands();

        // Enregistrement des listeners
        registerListeners();

        // Chargement des données sauvegardées
        loadData();

        long loadTime = System.currentTimeMillis() - startTime;
        getLogger().info("╔══════════════════════════════════════╗");
        getLogger().info("║   RelaisCraft enabled in " + loadTime + "ms!    ║");
        getLogger().info("╚══════════════════════════════════════╝");
    }

    @Override
    public void onDisable() {
        getLogger().info("╔══════════════════════════════════════╗");
        getLogger().info("║     RelaisCraft - Disabling...       ║");
        getLogger().info("╚══════════════════════════════════════╝");

        // Sauvegarde des données avant extinction
        saveData();

        // Arrêter les enregistrements replay en cours
        if (replayManager != null) {
            replayManager.stopAllRecordings();
        }

        // Arrêt propre de la session en cours si nécessaire
        if (sessionManager != null && sessionManager.isSessionActive()) {
            sessionManager.pauseSession();
        }

        // Annulation des tâches
        if (timerManager != null) {
            timerManager.cancelAllTasks();
        }

        getLogger().info("RelaisCraft disabled successfully!");
    }

    private void initializeManagers() {
        getLogger().info("Initializing managers...");

        this.configManager = new ConfigManager(this);
        this.dataManager = new DataManager(this);
        this.playerStateManager = new PlayerStateManager(this);
        this.freezeManager = new FreezeManager(this);
        this.backupManager = new BackupManager(this);
        this.replayManager = new ReplayManager(this);
        this.timerManager = new TimerManager(this);
        this.sessionManager = new SessionManager(this);

        getLogger().info("All managers initialized!");
    }

    private void registerCommands() {
        getLogger().info("Registering commands...");

        SessionCommand sessionCommand = new SessionCommand(this);
        var command = getCommand("session");
        if (command != null) {
            command.setExecutor(sessionCommand);
            command.setTabCompleter(sessionCommand);
        } else {
            getLogger().log(Level.SEVERE, "Failed to register /session command! Check plugin.yml");
        }
    }

    private void registerListeners() {
        getLogger().info("Registering listeners...");
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
    }

    private void loadData() {
        getLogger().info("Loading data...");
        configManager.loadConfig();
        dataManager.loadData();

        // Restauration de l'état si une session était en cours
        if (dataManager.wasSessionActive()) {
            getLogger().info("Previous session detected - ready to resume");
            freezeManager.freezeWorld();
        }
    }

    private void saveData() {
        getLogger().info("Saving data...");
        if (dataManager != null) {
            dataManager.saveData();
        }
    }

    // ==================== GETTERS ====================

    public static RelaisCraft getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public PlayerStateManager getPlayerStateManager() {
        return playerStateManager;
    }

    public TimerManager getTimerManager() {
        return timerManager;
    }

    public FreezeManager getFreezeManager() {
        return freezeManager;
    }

    public BackupManager getBackupManager() {
        return backupManager;
    }

    public ReplayManager getReplayManager() {
        return replayManager;
    }
}
