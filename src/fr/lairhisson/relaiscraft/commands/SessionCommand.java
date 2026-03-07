package fr.lairhisson.relaiscraft.commands;

import fr.lairhisson.relaiscraft.RelaisCraft;
import fr.lairhisson.relaiscraft.managers.BackupManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Commande principale /session pour gérer les sessions de jeu
 * 
 * /session start <player> - Démarre une session
 * /session pause - Met en pause
 * /session resume - Reprend
 * /session next <player> - Passe au joueur suivant
 * /session status - Affiche le statut
 * /session rollback <backup> - Restaure un backup
 * /session backups - Liste les backups
 * /session reload - Recharge la config
 */
public class SessionCommand implements CommandExecutor, TabCompleter {

    private final RelaisCraft plugin;
    private static final String PERMISSION = "relaiscraft.admin";

    public SessionCommand(RelaisCraft plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                             @NotNull String label, @NotNull String[] args) {

        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Tu n'as pas la permission!", NamedTextColor.GRAY)));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "start" -> handleStart(sender, args);
            case "pause" -> handlePause(sender);
            case "resume" -> handleResume(sender);
            case "next" -> handleNext(sender, args);
            case "status" -> handleStatus(sender);
            case "rollback" -> handleRollback(sender, args);
            case "backups" -> handleBackups(sender);
            case "reload" -> handleReload(sender);
            case "reset" -> handleReset(sender, args);
            case "help" -> sendHelp(sender);
            default -> {
                sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                        .append(Component.text("Commande inconnue! Utilise /session help", NamedTextColor.GRAY)));
            }
        }

        return true;
    }

    /**
     * /session start <player>
     */
    private void handleStart(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Usage: /session start <joueur>", NamedTextColor.GRAY)));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Joueur non trouvé: " + args[1], NamedTextColor.GRAY)));
            return;
        }

        if (plugin.getSessionManager().isSessionActive() && !plugin.getSessionManager().isSessionPaused()) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Une session est déjà en cours! Utilise /session pause d'abord.", NamedTextColor.GRAY)));
            return;
        }

        boolean success = plugin.getSessionManager().startSession(target);
        if (success) {
            sender.sendMessage(Component.text("✓ ", NamedTextColor.GREEN)
                    .append(Component.text("Session démarrée pour ", NamedTextColor.GRAY))
                    .append(Component.text(target.getName(), NamedTextColor.GOLD)));
        } else {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Impossible de démarrer la session!", NamedTextColor.GRAY)));
        }
    }

    /**
     * /session pause
     */
    private void handlePause(CommandSender sender) {
        if (!plugin.getSessionManager().isSessionActive()) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Aucune session en cours!", NamedTextColor.GRAY)));
            return;
        }

        if (plugin.getSessionManager().isSessionPaused()) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("La session est déjà en pause!", NamedTextColor.GRAY)));
            return;
        }

        boolean success = plugin.getSessionManager().pauseSession();
        if (success) {
            sender.sendMessage(Component.text("✓ ", NamedTextColor.GREEN)
                    .append(Component.text("Session mise en pause!", NamedTextColor.YELLOW)));
        }
    }

    /**
     * /session resume
     */
    private void handleResume(CommandSender sender) {
        if (!plugin.getSessionManager().isSessionPaused()) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Aucune session en pause!", NamedTextColor.GRAY)));
            return;
        }

        boolean success = plugin.getSessionManager().resumeSession();
        if (success) {
            sender.sendMessage(Component.text("✓ ", NamedTextColor.GREEN)
                    .append(Component.text("Session reprise!", NamedTextColor.GREEN)));
        } else {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Impossible de reprendre - le joueur est-il en ligne?", NamedTextColor.GRAY)));
        }
    }

    /**
     * /session next <player>
     */
    private void handleNext(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Usage: /session next <joueur>", NamedTextColor.GRAY)));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Joueur non trouvé: " + args[1], NamedTextColor.GRAY)));
            return;
        }

        plugin.getSessionManager().forceNextPlayer(target);
        sender.sendMessage(Component.text("✓ ", NamedTextColor.GREEN)
                .append(Component.text("Session passée à ", NamedTextColor.GRAY))
                .append(Component.text(target.getName(), NamedTextColor.GOLD)));
    }

    /**
     * /session status
     */
    private void handleStatus(CommandSender sender) {
        sender.sendMessage(Component.text(""));
        sender.sendMessage(Component.text("═══════ RelaisCraft Status ═══════", NamedTextColor.GOLD, TextDecoration.BOLD));
        
        boolean active = plugin.getSessionManager().isSessionActive();
        boolean paused = plugin.getSessionManager().isSessionPaused();
        
        // État
        Component statusComponent;
        if (!active) {
            statusComponent = Component.text("⏹ Inactive", NamedTextColor.GRAY);
        } else if (paused) {
            statusComponent = Component.text("⏸ En pause", NamedTextColor.YELLOW);
        } else {
            statusComponent = Component.text("▶ Active", NamedTextColor.GREEN);
        }
        
        sender.sendMessage(Component.text("État: ", NamedTextColor.WHITE).append(statusComponent));
        
        // Session actuelle
        sender.sendMessage(Component.text("Session: ", NamedTextColor.WHITE)
                .append(Component.text("#" + plugin.getSessionManager().getCurrentSessionNumber(), NamedTextColor.AQUA)));
        
        // Joueur actuel
        String playerName = plugin.getSessionManager().getCurrentPlayerName();
        sender.sendMessage(Component.text("Joueur: ", NamedTextColor.WHITE)
                .append(Component.text(playerName != null ? playerName : "Aucun", 
                        playerName != null ? NamedTextColor.GREEN : NamedTextColor.GRAY)));
        
        // Temps restant
        if (active && !paused) {
            int remaining = plugin.getTimerManager().getRemainingSeconds();
            int minutes = remaining / 60;
            int seconds = remaining % 60;
            sender.sendMessage(Component.text("Temps restant: ", NamedTextColor.WHITE)
                    .append(Component.text(String.format("%02d:%02d", minutes, seconds), NamedTextColor.YELLOW)));
        }
        
        // État du monde
        boolean frozen = plugin.getFreezeManager().isFrozen();
        sender.sendMessage(Component.text("Monde: ", NamedTextColor.WHITE)
                .append(Component.text(frozen ? "❄ Gelé" : "☀ Normal", 
                        frozen ? NamedTextColor.AQUA : NamedTextColor.GREEN)));
        
        sender.sendMessage(Component.text("═══════════════════════════════", NamedTextColor.GOLD));
    }

    /**
     * /session rollback <backup>
     */
    private void handleRollback(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Usage: /session rollback <nom_backup>", NamedTextColor.GRAY)));
            sender.sendMessage(Component.text("  ", NamedTextColor.GRAY)
                    .append(Component.text("Utilise /session backups pour voir la liste", NamedTextColor.GRAY)));
            return;
        }

        String backupName = args[1];
        if (!backupName.endsWith(".zip")) {
            backupName += ".zip";
        }

        sender.sendMessage(Component.text("⚠ ", NamedTextColor.YELLOW)
                .append(Component.text("Attention! Le rollback va arrêter le serveur!", NamedTextColor.RED)));
        sender.sendMessage(Component.text("  Backup: ", NamedTextColor.GRAY)
                .append(Component.text(backupName, NamedTextColor.WHITE)));

        boolean success = plugin.getBackupManager().rollback(backupName);
        if (!success) {
            sender.sendMessage(Component.text("✖ ", NamedTextColor.RED)
                    .append(Component.text("Backup non trouvé!", NamedTextColor.GRAY)));
        }
    }

    /**
     * /session backups
     */
    private void handleBackups(CommandSender sender) {
        List<String> backups = plugin.getBackupManager().listBackups();

        if (backups.isEmpty()) {
            sender.sendMessage(Component.text("ℹ ", NamedTextColor.BLUE)
                    .append(Component.text("Aucun backup disponible.", NamedTextColor.GRAY)));
            return;
        }

        sender.sendMessage(Component.text(""));
        sender.sendMessage(Component.text("═══════ Backups Disponibles ═══════", NamedTextColor.GOLD, TextDecoration.BOLD));

        int count = 0;
        for (String backup : backups) {
            if (count >= 10) {
                sender.sendMessage(Component.text("  ... et " + (backups.size() - 10) + " autres", NamedTextColor.GRAY));
                break;
            }

            BackupManager.BackupInfo info = plugin.getBackupManager().getBackupInfo(backup);
            if (info != null) {
                sender.sendMessage(Component.text(" • ", NamedTextColor.GRAY)
                        .append(Component.text(backup, NamedTextColor.WHITE))
                        .append(Component.text(" (" + info.getFormattedSize() + ")", NamedTextColor.DARK_GRAY)));
            }
            count++;
        }

        sender.sendMessage(Component.text("════════════════════════════════", NamedTextColor.GOLD));
    }

    /**
     * /session reload
     */
    private void handleReload(CommandSender sender) {
        plugin.getConfigManager().reloadConfig();
        sender.sendMessage(Component.text("✓ ", NamedTextColor.GREEN)
                .append(Component.text("Configuration rechargée!", NamedTextColor.GREEN)));
    }

    /**
     * /session reset [confirm]
     * Remet tout à zéro : backups, données, et régénère le monde
     */
    private void handleReset(CommandSender sender, String[] args) {
        // Vérifier si confirmation fournie
        if (args.length < 2 || !args[1].equalsIgnoreCase("confirm")) {
            sender.sendMessage(Component.text(""));
            sender.sendMessage(Component.text("⚠ ATTENTION ⚠", NamedTextColor.RED, TextDecoration.BOLD));
            sender.sendMessage(Component.text("Cette commande va:", NamedTextColor.YELLOW));
            sender.sendMessage(Component.text(" • Supprimer TOUS les backups", NamedTextColor.RED));
            sender.sendMessage(Component.text(" • Supprimer toutes les données de session", NamedTextColor.RED));
            sender.sendMessage(Component.text(" • Régénérer le monde depuis zéro", NamedTextColor.RED));
            sender.sendMessage(Component.text(" • Kick tous les joueurs", NamedTextColor.RED));
            sender.sendMessage(Component.text(""));
            sender.sendMessage(Component.text("Pour confirmer: ", NamedTextColor.YELLOW)
                    .append(Component.text("/session reset confirm", NamedTextColor.GREEN, TextDecoration.BOLD)));
            return;
        }

        sender.sendMessage(Component.text("⏳ Reset en cours...", NamedTextColor.YELLOW));

        // 1. Arrêter la session en cours si elle existe
        if (plugin.getSessionManager().isSessionActive()) {
            plugin.getSessionManager().forceEndSession();
            sender.sendMessage(Component.text("  ✓ Session arrêtée", NamedTextColor.GREEN));
        }

        // 2. Supprimer tous les backups
        int backupsDeleted = plugin.getBackupManager().deleteAllBackups();
        sender.sendMessage(Component.text("  ✓ " + backupsDeleted + " backup(s) supprimé(s)", NamedTextColor.GREEN));

        // 3. Supprimer les données du plugin
        plugin.getDataManager().deleteAllData();
        sender.sendMessage(Component.text("  ✓ Données du plugin supprimées", NamedTextColor.GREEN));

        // 4. Kick tous les joueurs
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.kick(Component.text("Le serveur est en cours de reset. Reconnectez-vous dans quelques instants.", NamedTextColor.YELLOW));
        }

        // 5. Régénérer le monde
        String worldName = plugin.getConfigManager().getWorldName();
        sender.sendMessage(Component.text("  ⏳ Régénération du monde '", NamedTextColor.YELLOW)
                .append(Component.text(worldName, NamedTextColor.AQUA))
                .append(Component.text("'...", NamedTextColor.YELLOW)));

        boolean success = plugin.getBackupManager().regenerateWorld(worldName);

        if (success) {
            sender.sendMessage(Component.text("✓ Reset complet terminé!", NamedTextColor.GREEN, TextDecoration.BOLD));
            sender.sendMessage(Component.text("Le monde a été régénéré avec une nouvelle seed.", NamedTextColor.GREEN));
        } else {
            sender.sendMessage(Component.text("✗ Erreur lors de la régénération du monde.", NamedTextColor.RED));
            sender.sendMessage(Component.text("Un redémarrage du serveur peut être nécessaire.", NamedTextColor.YELLOW));
        }
    }

    /**
     * Affiche l'aide
     */
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text(""));
        sender.sendMessage(Component.text("═══════ RelaisCraft Help ═══════", NamedTextColor.GOLD, TextDecoration.BOLD));
        sender.sendMessage(Component.text(" /session start <joueur>", NamedTextColor.YELLOW)
                .append(Component.text(" - Démarre une session", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text(" /session pause", NamedTextColor.YELLOW)
                .append(Component.text(" - Met en pause", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text(" /session resume", NamedTextColor.YELLOW)
                .append(Component.text(" - Reprend la session", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text(" /session next <joueur>", NamedTextColor.YELLOW)
                .append(Component.text(" - Force le passage au suivant", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text(" /session status", NamedTextColor.YELLOW)
                .append(Component.text(" - Affiche le statut", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text(" /session backups", NamedTextColor.YELLOW)
                .append(Component.text(" - Liste les backups", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text(" /session rollback <backup>", NamedTextColor.YELLOW)
                .append(Component.text(" - Restaure un backup", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text(" /session reload", NamedTextColor.YELLOW)
                .append(Component.text(" - Recharge la config", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text(" /session reset", NamedTextColor.RED)
                .append(Component.text(" - Reset complet (monde + données)", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("═════════════════════════════════", NamedTextColor.GOLD));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, 
                                                 @NotNull String alias, @NotNull String[] args) {

        if (!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            return filterStartsWith(Arrays.asList(
                    "start", "pause", "resume", "next", "status", "backups", "rollback", "reload", "reset", "help"
            ), args[0]);
        }

        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();

            // Pour start et next, suggérer les joueurs en ligne
            if (subCommand.equals("start") || subCommand.equals("next")) {
                return filterStartsWith(
                        Bukkit.getOnlinePlayers().stream()
                                .map(Player::getName)
                                .collect(Collectors.toList()),
                        args[1]
                );
            }

            // Pour rollback, suggérer les backups
            if (subCommand.equals("rollback")) {
                return filterStartsWith(plugin.getBackupManager().listBackups(), args[1]);
            }
        }

        return new ArrayList<>();
    }

    private List<String> filterStartsWith(List<String> options, String prefix) {
        return options.stream()
                .filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }
}
