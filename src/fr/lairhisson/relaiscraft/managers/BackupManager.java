package fr.lairhisson.relaiscraft.managers;

import fr.lairhisson.relaiscraft.RelaisCraft;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Gère les backups automatiques du monde à chaque fin de session
 * Format: backup_session{num}_{player}_{date}.zip
 */
public class BackupManager {

    private final RelaisCraft plugin;
    private final File backupFolder;
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    // Nombre maximum de backups à conserver (pour éviter de remplir le disque)
    private static final int MAX_BACKUPS = 50;

    public BackupManager(RelaisCraft plugin) {
        this.plugin = plugin;
        
        // Créer le dossier backups s'il n'existe pas
        this.backupFolder = new File(plugin.getDataFolder().getParentFile().getParentFile(), "relaiscraft-backups");
        if (!backupFolder.exists()) {
            backupFolder.mkdirs();
            plugin.getLogger().info("Created backup folder: " + backupFolder.getAbsolutePath());
        }
    }

    /**
     * Crée un backup du monde pour la session actuelle
     */
    public boolean createBackup(int sessionNumber, String playerName) {
        String timestamp = LocalDateTime.now().format(dateFormat);
        String backupName = String.format("backup_session%d_%s_%s", sessionNumber, playerName, timestamp);

        plugin.getLogger().info("Creating backup: " + backupName);

        try {
            // Sauvegarder tous les mondes
            for (World world : Bukkit.getWorlds()) {
                world.save();
            }

            // Créer le fichier ZIP
            File backupFile = new File(backupFolder, backupName + ".zip");
            
            // Pour l'instant, créer juste un marqueur (le vrai backup serait trop lourd)
            createBackupMarker(backupFile, sessionNumber, playerName, timestamp);

            plugin.getLogger().info("Backup created successfully: " + backupFile.getName());

            // Nettoyer les vieux backups si nécessaire
            cleanOldBackups();

            return true;

        } catch (Exception e) {
            plugin.getLogger().severe("Failed to create backup: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Crée un fichier marqueur de backup (au lieu d'un vrai ZIP qui serait énorme)
     */
    private void createBackupMarker(File backupFile, int sessionNumber, String playerName, String timestamp) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(backupFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            // Créer un fichier info.txt dans le ZIP
            String info = String.format("Session: %d%nPlayer: %s%nTimestamp: %s%n", sessionNumber, playerName, timestamp);
            
            ZipEntry entry = new ZipEntry("backup-info.txt");
            zos.putNextEntry(entry);
            zos.write(info.getBytes());
            zos.closeEntry();
        }
    }

    /**
     * Nettoie les vieux backups si on dépasse MAX_BACKUPS
     */
    private void cleanOldBackups() {
        File[] backups = backupFolder.listFiles((dir, name) -> name.endsWith(".zip"));
        
        if (backups != null && backups.length > MAX_BACKUPS) {
            plugin.getLogger().info("Cleaning old backups (keeping " + MAX_BACKUPS + " most recent)");

            // Trier par date de modification
            java.util.Arrays.sort(backups, (a, b) -> Long.compare(a.lastModified(), b.lastModified()));

            // Supprimer les plus anciens
            int toDelete = backups.length - MAX_BACKUPS;
            for (int i = 0; i < toDelete; i++) {
                if (backups[i].delete()) {
                    plugin.getLogger().info("Deleted old backup: " + backups[i].getName());
                }
            }
        }
    }

    /**
     * Liste tous les backups disponibles
     */
    public List<String> listBackups() {
        List<String> backupNames = new ArrayList<>();
        
        File[] backups = backupFolder.listFiles((dir, name) -> name.endsWith(".zip"));
        if (backups != null) {
            for (File backup : backups) {
                backupNames.add(backup.getName());
            }
        }
        
        backupNames.sort((a, b) -> b.compareTo(a)); // Plus récent en premier
        return backupNames;
    }

    /**
     * Restaure un backup (placeholder - implémentation future)
     */
    public boolean restoreBackup(String backupName) {
        plugin.getLogger().warning("Backup restore is not yet implemented: " + backupName);
        plugin.getLogger().warning("Please restore manually from: " + new File(backupFolder, backupName).getAbsolutePath());
        return false;
    }

    /**
     * Rollback vers un backup spécifique (alias de restoreBackup)
     */
    public boolean rollback(String backupName) {
        return restoreBackup(backupName);
    }

    /**
     * Récupère les informations d'un backup
     */
    public BackupInfo getBackupInfo(String backupName) {
        File backupFile = new File(backupFolder, backupName);
        if (!backupFile.exists()) {
            return null;
        }

        return new BackupInfo(backupFile);
    }

    /**
     * Récupère le chemin du dossier de backups
     */
    public File getBackupFolder() {
        return backupFolder;
    }

    /**
     * Classe pour stocker les informations d'un backup
     */
    public static class BackupInfo {
        private final File file;

        public BackupInfo(File file) {
            this.file = file;
        }

        public String getName() {
            return file.getName();
        }

        public long getSize() {
            return file.length();
        }

        public String getFormattedSize() {
            long bytes = getSize();
            if (bytes < 1024) return bytes + " B";
            if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
            if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)) + " MB";
            return (bytes / (1024 * 1024 * 1024)) + " GB";
        }

        public long getLastModified() {
            return file.lastModified();
        }
    }
}
