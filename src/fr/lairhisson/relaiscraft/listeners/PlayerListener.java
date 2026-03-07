package fr.lairhisson.relaiscraft.listeners;

import fr.lairhisson.relaiscraft.RelaisCraft;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

/**
 * Gère les événements liés aux joueurs
 */
public class PlayerListener implements Listener {

    private final RelaisCraft plugin;

    public PlayerListener(RelaisCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Si une session est en cours
        if (plugin.getSessionManager().isSessionActive()) {
            // Vérifier si c'est le joueur de la session
            if (player.getUniqueId().equals(plugin.getSessionManager().getCurrentPlayerUUID())) {
                // C'est le joueur de la session qui revient
                if (plugin.getSessionManager().isSessionPaused()) {
                    // Reprendre automatiquement sa session
                    plugin.getLogger().info("Joueur de la session en pause rejoint - reprise automatique");
                    plugin.getSessionManager().resumeSession();
                }
            } else {
                // C'est un autre joueur - le mettre en spectateur
                player.setGameMode(GameMode.SPECTATOR);
                player.sendMessage(Component.text("ℹ ", NamedTextColor.BLUE)
                        .append(Component.text("Une session est en cours avec ", NamedTextColor.GRAY))
                        .append(Component.text(plugin.getSessionManager().getCurrentPlayerName(), NamedTextColor.GOLD))
                        .append(Component.text(". Tu es en mode spectateur.", NamedTextColor.GRAY)));
            }
        } else {
            // Aucune session en cours - démarrer automatiquement la session pour ce joueur
            plugin.getLogger().info("Aucune session active - démarrage automatique pour " + player.getName());
            
            // Petite attente pour que le joueur charge complètement
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) {
                    boolean success = plugin.getSessionManager().startSession(player);
                    if (!success) {
                        // En cas d'erreur uniquement
                        player.setGameMode(GameMode.SPECTATOR);
                    }
                    // Pas de message - démarrage silencieux
                }
            }, 20L); // 1 seconde de délai
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // Si le joueur qui quitte est celui de la session active
        if (plugin.getSessionManager().isSessionActive() &&
            !plugin.getSessionManager().isSessionPaused() &&
            player.getUniqueId().equals(plugin.getSessionManager().getCurrentPlayerUUID())) {

            plugin.getLogger().warning("Active session player " + player.getName() + " disconnected! Pausing session...");

            // Mettre la session en pause automatiquement
            plugin.getSessionManager().pauseSession();
        }
    }

    /**
     * Détecte quand un joueur dort dans un lit (définit le spawn)
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerBedEnter(PlayerBedEnterEvent event) {
        // Ne capturer que si le joueur entre réellement dans le lit (pas annulé)
        if (event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        
        // Vérifier si c'est le joueur de la session active
        if (plugin.getSessionManager().isSessionActive() &&
            !plugin.getSessionManager().isSessionPaused() &&
            player.getUniqueId().equals(plugin.getSessionManager().getCurrentPlayerUUID())) {
            
            // Le spawn sera automatiquement défini par Minecraft
            // On log juste pour information
            plugin.getLogger().info("Player " + player.getName() + " entered a bed - spawn point will be updated");
        }
    }
}
