package fr.lairhisson.relaiscraft.managers;

import fr.lairhisson.relaiscraft.RelaisCraft;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;

/**
 * Gère le timer de 3 minutes avec affichage BossBar
 * Timer basé sur les ticks serveur pour une précision maximale
 */
public class TimerManager {

    private final RelaisCraft plugin;

    // Durée de session en secondes (3 minutes = 180 secondes)
    private static final int SESSION_DURATION_SECONDS = 180;
    private static final int TICKS_PER_SECOND = 20;

    // État du timer
    private BukkitTask timerTask;
    private BossBar bossBar;
    private int remainingSeconds;
    private Player currentPlayer;
    private boolean isPaused = false;

    // Seuils pour les alertes
    private static final int WARNING_THRESHOLD = 30; // 30 secondes
    private static final int CRITICAL_THRESHOLD = 10; // 10 secondes

    public TimerManager(RelaisCraft plugin) {
        this.plugin = plugin;
    }

    /**
     * Démarre un nouveau timer pour un joueur
     */
    public void startTimer(Player player) {
        this.currentPlayer = player;
        this.remainingSeconds = SESSION_DURATION_SECONDS;
        this.isPaused = false;

        // Créer la BossBar
        createBossBar();

        // Afficher la BossBar au joueur
        player.showBossBar(bossBar);

        // Afficher à tous les joueurs en ligne (spectateurs)
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!online.equals(player)) {
                online.showBossBar(bossBar);
            }
        }

        // Démarrer la tâche de countdown
        startCountdownTask();

        plugin.getLogger().info("Timer started for " + player.getName() + " - " + SESSION_DURATION_SECONDS + " seconds");
    }

    /**
     * Met le timer en pause
     */
    public void pauseTimer() {
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
        isPaused = true;

        // Mettre à jour la BossBar
        if (bossBar != null) {
            bossBar.name(Component.text("⏸ PAUSE - ", NamedTextColor.YELLOW)
                    .append(formatTime(remainingSeconds)));
            bossBar.color(BossBar.Color.YELLOW);
        }

        plugin.getLogger().info("Timer paused with " + remainingSeconds + " seconds remaining");
    }

    /**
     * Reprend le timer
     */
    public void resumeTimer(Player player) {
        if (!isPaused) return;

        this.currentPlayer = player;
        this.isPaused = false;

        // S'assurer que le joueur voit la BossBar
        if (bossBar != null) {
            player.showBossBar(bossBar);
        }

        // Redémarrer le countdown
        startCountdownTask();

        plugin.getLogger().info("Timer resumed for " + player.getName() + " with " + remainingSeconds + " seconds remaining");
    }

    /**
     * Arrête complètement le timer
     */
    public void stopTimer() {
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }

        // Cacher la BossBar de tous les joueurs
        if (bossBar != null) {
            for (Player online : Bukkit.getOnlinePlayers()) {
                online.hideBossBar(bossBar);
            }
            bossBar = null;
        }

        currentPlayer = null;
        remainingSeconds = 0;
        isPaused = false;

        plugin.getLogger().info("Timer stopped");
    }

    /**
     * Annule toutes les tâches (appelé lors de l'arrêt du plugin)
     */
    public void cancelAllTasks() {
        stopTimer();
    }

    /**
     * Crée la BossBar
     */
    private void createBossBar() {
        bossBar = BossBar.bossBar(
                formatTime(remainingSeconds),
                1.0f,
                BossBar.Color.GREEN,
                BossBar.Overlay.PROGRESS
        );
    }

    /**
     * Démarre la tâche de décompte
     */
    private void startCountdownTask() {
        timerTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (isPaused) return;

            remainingSeconds--;

            // Mettre à jour la BossBar
            updateBossBar();

            // Vérifier les alertes
            checkAlerts();

            // Vérifier si le temps est écoulé
            if (remainingSeconds <= 0) {
                onTimerEnd();
            }

        }, TICKS_PER_SECOND, TICKS_PER_SECOND); // Toutes les secondes
    }

    /**
     * Met à jour l'affichage de la BossBar
     */
    private void updateBossBar() {
        if (bossBar == null) return;

        float progress = (float) remainingSeconds / SESSION_DURATION_SECONDS;
        bossBar.progress(Math.max(0, Math.min(1, progress)));
        bossBar.name(formatTime(remainingSeconds));

        // Changer la couleur selon le temps restant
        if (remainingSeconds <= CRITICAL_THRESHOLD) {
            bossBar.color(BossBar.Color.RED);
        } else if (remainingSeconds <= WARNING_THRESHOLD) {
            bossBar.color(BossBar.Color.YELLOW);
        } else {
            bossBar.color(BossBar.Color.GREEN);
        }
    }

    /**
     * Vérifie et déclenche les alertes sonores/visuelles
     */
    private void checkAlerts() {
        if (currentPlayer == null || !currentPlayer.isOnline()) return;

        // Alertes sonores uniquement - pas d'affichage visuel
        if (remainingSeconds <= CRITICAL_THRESHOLD && remainingSeconds > 0) {
            // Son de tic-tac critique (discret)
            currentPlayer.playSound(currentPlayer.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.3f, 0.5f);
        }
        // Alerte à 30 secondes
        else if (remainingSeconds == WARNING_THRESHOLD) {
            currentPlayer.playSound(currentPlayer.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.0f);
        }
        // Alerte à 1 minute
        else if (remainingSeconds == 60) {
            currentPlayer.playSound(currentPlayer.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.2f);
        }
    }

    /**
     * Appelé quand le timer atteint 0
     */
    private void onTimerEnd() {
        stopTimer();

        plugin.getLogger().info("Timer ended - session complete!");

        // Notifier le SessionManager
        plugin.getSessionManager().endCurrentSession();
    }

    /**
     * Formate le temps en MM:SS avec style
     */
    private Component formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        String timeStr = String.format("%02d:%02d", minutes, seconds);

        NamedTextColor color;
        if (totalSeconds <= CRITICAL_THRESHOLD) {
            color = NamedTextColor.RED;
        } else if (totalSeconds <= WARNING_THRESHOLD) {
            color = NamedTextColor.YELLOW;
        } else {
            color = NamedTextColor.GREEN;
        }

        return Component.text("⏱ ", NamedTextColor.WHITE)
                .append(Component.text("RelaisCraft", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text(" - ", NamedTextColor.GRAY))
                .append(Component.text(timeStr, color, TextDecoration.BOLD));
    }

    // ==================== GETTERS ====================

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public boolean isRunning() {
        return timerTask != null && !isPaused;
    }

    /**
     * Définit le temps restant (pour la restauration)
     */
    public void setRemainingSeconds(int seconds) {
        this.remainingSeconds = seconds;
    }
}
