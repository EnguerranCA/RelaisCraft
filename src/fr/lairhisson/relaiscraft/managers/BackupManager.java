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
import java.util.zip.ZipInputStream;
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
            
            // Créer le backup complet du monde principal
            World mainWorld = Bukkit.getWorlds().get(0);
            File worldFolder = mainWorld.getWorldFolder();
            
            createWorldBackup(backupFile, worldFolder, sessionNumber, playerName, timestamp);

            plugin.getLogger().info("Backup created successfully: " + backupFile.getName() + " (" + formatFileSize(backupFile.length()) + ")");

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
     * Formate la taille d'un fichier en format lisible
     */
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)) + " MB";
        return (bytes / (1024 * 1024 * 1024)) + " GB";
    }

    /**
     * Crée un backup ZIP complet du monde
     */
    private void createWorldBackup(File backupFile, File worldFolder, int sessionNumber, String playerName, String timestamp) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(backupFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            // Ajouter le fichier info.txt avec les métadonnées
            String info = String.format("Session: %d%nPlayer: %s%nTimestamp: %s%nWorld: %s%n", 
                sessionNumber, playerName, timestamp, worldFolder.getName());
            
            ZipEntry infoEntry = new ZipEntry("backup-info.txt");
            zos.putNextEntry(infoEntry);
            zos.write(info.getBytes());
            zos.closeEntry();

            // Ajouter le data.json du plugin (état des sessions, inventaire partagé, etc.)
            File dataFile = new File(plugin.getDataFolder(), "data.json");
            if (dataFile.exists()) {
                try (FileInputStream fis = new FileInputStream(dataFile)) {
                    ZipEntry dataEntry = new ZipEntry("plugin-data/data.json");
                    zos.putNextEntry(dataEntry);
                    
                    byte[] buffer = new byte[8192];
                    int length;
                    while ((length = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, length);
                    }
                    
                    zos.closeEntry();
                    plugin.getLogger().info("Added plugin data to backup");
                }
            }

            // Ajouter le shared_playerdata.dat (données natives du joueur partagé)
            File sharedPlayerDataFile = new File(plugin.getDataFolder(), "shared_playerdata.dat");
            if (sharedPlayerDataFile.exists()) {
                try (FileInputStream fis = new FileInputStream(sharedPlayerDataFile)) {
                    ZipEntry playerDataEntry = new ZipEntry("plugin-data/shared_playerdata.dat");
                    zos.putNextEntry(playerDataEntry);
                    
                    byte[] buffer = new byte[8192];
                    int length;
                    while ((length = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, length);
                    }
                    
                    zos.closeEntry();
                    plugin.getLogger().info("Added shared playerdata to backup");
                }
            }

            // Ajouter tous les fichiers du monde
            Path worldPath = worldFolder.toPath();
            addFolderToZip(zos, worldFolder, worldPath);
        }
    }

    /**
     * Ajoute récursivement un dossier au ZIP
     */
    private void addFolderToZip(ZipOutputStream zos, File folder, Path basePath) throws IOException {
        File[] files = folder.listFiles();
        if (files == null) return;

        for (File file : files) {
            // Ignorer le fichier session.lock qui est verrouillé par le serveur
            if (file.getName().equals("session.lock")) {
                continue;
            }

            String relativePath = basePath.relativize(file.toPath()).toString().replace("\\", "/");

            if (file.isDirectory()) {
                // Ajouter l'entrée du dossier
                zos.putNextEntry(new ZipEntry(relativePath + "/"));
                zos.closeEntry();
                // Récurser dans le sous-dossier
                addFolderToZip(zos, file, basePath);
            } else {
                // Ajouter le fichier
                try (FileInputStream fis = new FileInputStream(file)) {
                    ZipEntry entry = new ZipEntry(relativePath);
                    zos.putNextEntry(entry);
                    
                    byte[] buffer = new byte[8192];
                    int length;
                    while ((length = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, length);
                    }
                    
                    zos.closeEntry();
                } catch (IOException e) {
                    plugin.getLogger().warning("Could not backup file: " + file.getName() + " - " + e.getMessage());
                }
            }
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
     * Restaure les données du plugin depuis un backup
     * Note: Le monde doit être restauré manuellement car le serveur ne peut pas
     * unload le monde principal pendant qu'il tourne.
     * 
     * @return RestoreResult avec le statut et les instructions
     */
    public RestoreResult restoreBackup(String backupName) {
        File backupFile = new File(backupFolder, backupName);
        if (!backupFile.exists()) {
            plugin.getLogger().severe("Backup file not found: " + backupFile.getAbsolutePath());
            return new RestoreResult(false, "Backup non trouvé: " + backupName, null);
        }

        plugin.getLogger().warning("Starting backup data restoration: " + backupName);

        try {
            // 1. Arrêter toute session en cours
            if (plugin.getSessionManager().isSessionActive()) {
                plugin.getSessionManager().forceEndSession();
            }

            // 2. Extraire les données du plugin depuis le ZIP
            File tempDir = new File(plugin.getDataFolder(), "temp_restore");
            if (tempDir.exists()) {
                deleteDirectory(tempDir);
            }
            tempDir.mkdirs();

            // Extraire uniquement le dossier plugin-data du ZIP
            extractPluginDataFromBackup(backupFile, tempDir);

            // 3. Restaurer data.json
            File extractedDataFile = new File(tempDir, "data.json");
            if (extractedDataFile.exists()) {
                File targetDataFile = new File(plugin.getDataFolder(), "data.json");
                Files.copy(extractedDataFile.toPath(), targetDataFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                plugin.getLogger().info("Plugin data.json restored from backup");
            }

            // 4. Restaurer shared_playerdata.dat
            File extractedPlayerDataFile = new File(tempDir, "shared_playerdata.dat");
            if (extractedPlayerDataFile.exists()) {
                File targetPlayerDataFile = new File(plugin.getDataFolder(), "shared_playerdata.dat");
                Files.copy(extractedPlayerDataFile.toPath(), targetPlayerDataFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                plugin.getLogger().info("Shared playerdata restored from backup");
            }

            // 5. Nettoyer le dossier temporaire
            deleteDirectory(tempDir);

            // 6. Recharger les données du plugin
            plugin.getDataManager().loadData();

            // 7. Récupérer le chemin du backup pour les instructions
            String worldName = plugin.getConfigManager().getWorldName();

            plugin.getLogger().info("Plugin data restored successfully from backup!");
            
            return new RestoreResult(true, 
                "Données du plugin restaurées depuis " + backupName, 
                backupFile.getAbsolutePath());

        } catch (Exception e) {
            plugin.getLogger().severe("Failed to restore backup: " + e.getMessage());
            e.printStackTrace();
            return new RestoreResult(false, "Erreur: " + e.getMessage(), null);
        }
    }

    /**
     * Extrait uniquement les données du plugin depuis un backup ZIP
     */
    private void extractPluginDataFromBackup(File zipFile, File destFolder) throws IOException {
        try (FileInputStream fis = new FileInputStream(zipFile);
             ZipInputStream zis = new ZipInputStream(fis)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();
                
                // On cherche les fichiers dans plugin-data/
                if (entryName.startsWith("plugin-data/") && !entry.isDirectory()) {
                    // Extraire le fichier vers le dossier de destination
                    String fileName = entryName.substring("plugin-data/".length());
                    File outputFile = new File(destFolder, fileName);
                    
                    outputFile.getParentFile().mkdirs();
                    
                    try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                        byte[] buffer = new byte[8192];
                        int length;
                        while ((length = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, length);
                        }
                    }
                    plugin.getLogger().info("Extracted: " + fileName);
                }
                
                zis.closeEntry();
            }
        }
    }

    /**
     * Résultat d'une restauration de backup
     */
    public static class RestoreResult {
        private final boolean success;
        private final String message;
        private final String backupPath;

        public RestoreResult(boolean success, String message, String backupPath) {
            this.success = success;
            this.message = message;
            this.backupPath = backupPath;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public String getBackupPath() { return backupPath; }
    }

    /**
     * Extrait un fichier ZIP vers un dossier (pour restauration complète manuelle)
     */
    private void extractBackup(File zipFile, File destFolder) throws IOException {
        try (FileInputStream fis = new FileInputStream(zipFile);
             ZipInputStream zis = new ZipInputStream(fis)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();
                
                // Ignorer le fichier backup-info.txt
                if (entryName.equals("backup-info.txt")) {
                    zis.closeEntry();
                    continue;
                }

                File outputFile = new File(destFolder, entryName);

                if (entry.isDirectory()) {
                    outputFile.mkdirs();
                } else {
                    // Créer les dossiers parents si nécessaire
                    outputFile.getParentFile().mkdirs();
                    
                    try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                        byte[] buffer = new byte[8192];
                        int length;
                        while ((length = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, length);
                        }
                    }
                }
                
                zis.closeEntry();
            }
        }
    }

    /**
     * Supprime récursivement un dossier et tout son contenu
     */
    private void deleteDirectory(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }

    /**
     * Rollback vers un backup spécifique (alias de restoreBackup)
     */
    public RestoreResult rollback(String backupName) {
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
     * Supprime tous les backups
     * @return le nombre de backups supprimés
     */
    public int deleteAllBackups() {
        int count = 0;
        File[] files = backupFolder.listFiles((dir, name) -> name.endsWith(".zip"));
        if (files != null) {
            for (File file : files) {
                if (file.delete()) {
                    count++;
                    plugin.getLogger().info("Deleted backup: " + file.getName());
                }
            }
        }
        plugin.getLogger().info("Deleted " + count + " backup(s)");
        return count;
    }

    /**
     * Régénère un monde (supprime et recrée)
     * @param worldName nom du monde à régénérer
     * @return true si réussi
     */
    public boolean regenerateWorld(String worldName) {
        try {
            World world = Bukkit.getWorld(worldName);
            File worldFolder;
            
            if (world != null) {
                worldFolder = world.getWorldFolder();
                
                // Unload le monde
                if (!Bukkit.unloadWorld(world, false)) {
                    plugin.getLogger().severe("Failed to unload world: " + worldName);
                    return false;
                }
                plugin.getLogger().info("World unloaded: " + worldName);
            } else {
                // Le monde n'est pas chargé, trouver le dossier
                worldFolder = new File(Bukkit.getWorldContainer(), worldName);
            }

            // Supprimer le dossier du monde
            if (worldFolder.exists()) {
                deleteDirectory(worldFolder);
                plugin.getLogger().info("World folder deleted: " + worldFolder.getAbsolutePath());
            }

            // Recréer le monde avec WorldCreator (nouvelle seed)
            org.bukkit.WorldCreator creator = new org.bukkit.WorldCreator(worldName);
            World newWorld = creator.createWorld();
            
            if (newWorld != null) {
                plugin.getLogger().info("World regenerated with new seed: " + newWorld.getSeed());
                return true;
            } else {
                plugin.getLogger().severe("Failed to create new world: " + worldName);
                return false;
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Error regenerating world: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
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
