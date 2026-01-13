package fr.lairhisson.relaiscraft.managers;

import fr.lairhisson.relaiscraft.RelaisCraft;
import org.bukkit.Bukkit;
import org.bukkit.World;

/**
 * Gère le gel/dégel du monde entre les sessions
 * Utilise la commande /tick freeze de Minecraft 1.20.4+
 */
public class FreezeManager {

    private final RelaisCraft plugin;
    private boolean isFrozen = false;

    public FreezeManager(RelaisCraft plugin) {
        this.plugin = plugin;
    }

    /**
     * Gèle le monde - arrête tous les ticks
     * Utilise /tick freeze (Minecraft 1.20.4+)
     */
    public void freezeWorld() {
        if (isFrozen) {
            plugin.getLogger().info("World is already frozen");
            return;
        }

        plugin.getLogger().info("Freezing world...");

        // Utiliser la commande /tick freeze
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "tick freeze");

        // Backup: appliquer aussi les gamerules pour plus de sécurité
        applyFreezeGamerules();

        isFrozen = true;
        plugin.getLogger().info("World frozen successfully!");
    }

    /**
     * Dégèle le monde - reprend les ticks normaux
     * Utilise /tick unfreeze (Minecraft 1.20.4+)
     */
    public void unfreezeWorld() {
        if (!isFrozen) {
            plugin.getLogger().info("World is not frozen");
            return;
        }

        plugin.getLogger().info("Unfreezing world...");

        // Utiliser la commande /tick unfreeze
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "tick unfreeze");

        // Restaurer les gamerules normales
        restoreGamerules();

        isFrozen = false;
        plugin.getLogger().info("World unfrozen successfully!");
    }

    /**
     * Applique des gamerules de backup pour s'assurer que rien ne bouge
     */
    private void applyFreezeGamerules() {
        for (World world : Bukkit.getWorlds()) {
            // Désactiver le cycle jour/nuit
            world.setGameRule(org.bukkit.GameRule.DO_DAYLIGHT_CYCLE, false);

            // Désactiver la météo
            world.setGameRule(org.bukkit.GameRule.DO_WEATHER_CYCLE, false);

            // Désactiver le spawn des mobs
            world.setGameRule(org.bukkit.GameRule.DO_MOB_SPAWNING, false);

            // Désactiver les random ticks (pousse des plantes, etc.)
            world.setGameRule(org.bukkit.GameRule.RANDOM_TICK_SPEED, 0);

            // Désactiver la propagation du feu
            world.setGameRule(org.bukkit.GameRule.DO_FIRE_TICK, false);

            // Désactiver les raids
            world.setGameRule(org.bukkit.GameRule.DISABLE_RAIDS, true);

            // Désactiver l'insomnie (Phantoms)
            world.setGameRule(org.bukkit.GameRule.DO_INSOMNIA, false);

            // Désactiver le spawning des patrouilles
            world.setGameRule(org.bukkit.GameRule.DO_PATROL_SPAWNING, false);

            // Désactiver le spawning des traders
            world.setGameRule(org.bukkit.GameRule.DO_TRADER_SPAWNING, false);

            // Désactiver le spawning des gardiens
            world.setGameRule(org.bukkit.GameRule.DO_WARDEN_SPAWNING, false);
        }
    }

    /**
     * Restaure les gamerules normales pour le gameplay
     */
    private void restoreGamerules() {
        for (World world : Bukkit.getWorlds()) {
            // Réactiver le cycle jour/nuit
            world.setGameRule(org.bukkit.GameRule.DO_DAYLIGHT_CYCLE, true);

            // Réactiver la météo
            world.setGameRule(org.bukkit.GameRule.DO_WEATHER_CYCLE, true);

            // Réactiver le spawn des mobs
            world.setGameRule(org.bukkit.GameRule.DO_MOB_SPAWNING, true);

            // Restaurer les random ticks (valeur par défaut: 3)
            world.setGameRule(org.bukkit.GameRule.RANDOM_TICK_SPEED, 3);

            // Réactiver la propagation du feu
            world.setGameRule(org.bukkit.GameRule.DO_FIRE_TICK, true);

            // Réactiver les raids
            world.setGameRule(org.bukkit.GameRule.DISABLE_RAIDS, false);

            // Réactiver l'insomnie
            world.setGameRule(org.bukkit.GameRule.DO_INSOMNIA, true);

            // Réactiver le spawning des patrouilles
            world.setGameRule(org.bukkit.GameRule.DO_PATROL_SPAWNING, true);

            // Réactiver le spawning des traders
            world.setGameRule(org.bukkit.GameRule.DO_TRADER_SPAWNING, true);

            // Réactiver le spawning des gardiens
            world.setGameRule(org.bukkit.GameRule.DO_WARDEN_SPAWNING, true);
        }
    }

    /**
     * Force le freeze avec des méthodes alternatives si /tick freeze ne fonctionne pas
     */
    public void forceFreeze() {
        plugin.getLogger().info("Force freezing world with alternative methods...");

        // Gamerules de freeze
        applyFreezeGamerules();

        // Essayer /tick freeze quand même
        try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "tick freeze");
        } catch (Exception e) {
            plugin.getLogger().warning("Could not execute /tick freeze: " + e.getMessage());
        }

        isFrozen = true;
    }

    // ==================== GETTERS ====================

    public boolean isFrozen() {
        return isFrozen;
    }

    public void setFrozen(boolean frozen) {
        this.isFrozen = frozen;
    }
}
