package fr.lairhisson.relaiscraft.managers;

import fr.lairhisson.relaiscraft.RelaisCraft;
import fr.lairhisson.relaiscraft.models.PlayerState;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;

/**
 * Gère la capture et la restauration de l'état complet d'un joueur
 * Inclut: position, inventaire, ender chest, XP, vie, faim, effets, orientation
 */
public class PlayerStateManager {

    private final RelaisCraft plugin;

    public PlayerStateManager(RelaisCraft plugin) {
        this.plugin = plugin;
    }

    /**
     * Capture l'état complet d'un joueur
     */
    public PlayerState captureState(Player player) {
        PlayerState state = new PlayerState();

        // Position et orientation
        Location loc = player.getLocation();
        state.setWorldName(loc.getWorld().getName());
        state.setX(loc.getX());
        state.setY(loc.getY());
        state.setZ(loc.getZ());
        state.setYaw(loc.getYaw());
        state.setPitch(loc.getPitch());

        // Inventaire principal (slots 0-35)
        state.setInventoryContents(serializeInventory(player.getInventory().getContents()));

        // Armure (slots spéciaux)
        state.setArmorContents(serializeInventory(player.getInventory().getArmorContents()));

        // Offhand
        state.setOffHandItem(serializeItemStack(player.getInventory().getItemInOffHand()));

        // Ender Chest
        state.setEnderChestContents(serializeInventory(player.getEnderChest().getContents()));

        // XP
        state.setExpLevel(player.getLevel());
        state.setExpProgress(player.getExp());
        state.setTotalExperience(player.getTotalExperience());

        // Vie et faim
        state.setHealth(player.getHealth());
        state.setMaxHealth(player.getMaxHealth());
        state.setFoodLevel(player.getFoodLevel());
        state.setSaturation(player.getSaturation());
        state.setExhaustion(player.getExhaustion());

        // Effets de potion
        state.setPotionEffects(serializePotionEffects(player.getActivePotionEffects()));

        // Autres états
        state.setFireTicks(player.getFireTicks());
        state.setRemainingAir(player.getRemainingAir());
        state.setFallDistance(player.getFallDistance());

        // Point de spawn (lit)
        Location spawnLoc = player.getBedSpawnLocation();
        if (spawnLoc != null && spawnLoc.getWorld() != null) {
            state.setHasSpawnLocation(true);
            state.setSpawnWorldName(spawnLoc.getWorld().getName());
            state.setSpawnX(spawnLoc.getX());
            state.setSpawnY(spawnLoc.getY());
            state.setSpawnZ(spawnLoc.getZ());
        } else {
            state.setHasSpawnLocation(false);
        }

        // Timestamp de capture
        state.setCaptureTime(System.currentTimeMillis());

        plugin.getLogger().info("Captured state for player at " + 
            String.format("%.1f, %.1f, %.1f", loc.getX(), loc.getY(), loc.getZ()));

        return state;
    }

    /**
     * Applique un état sauvegardé à un joueur
     */
    public void applyState(Player player, PlayerState state) {
        if (state == null) {
            plugin.getLogger().warning("Cannot apply null state to player " + player.getName());
            return;
        }

        plugin.getLogger().info("Applying saved state to player " + player.getName());

        // Mettre en mode survie
        player.setGameMode(GameMode.SURVIVAL);

        // Téléporter à la position sauvegardée
        Location targetLoc = new Location(
                plugin.getServer().getWorld(state.getWorldName()),
                state.getX(),
                state.getY(),
                state.getZ(),
                state.getYaw(),
                state.getPitch()
        );

        if (targetLoc.getWorld() != null) {
            player.teleport(targetLoc);
        } else {
            plugin.getLogger().warning("World '" + state.getWorldName() + "' not found! Using player's current location.");
        }

        // Vider l'inventaire actuel avant de le remplir
        player.getInventory().clear();
        player.getEnderChest().clear();

        // Restaurer l'inventaire
        if (state.getInventoryContents() != null) {
            player.getInventory().setContents(deserializeInventory(state.getInventoryContents()));
        }

        // Restaurer l'armure
        if (state.getArmorContents() != null) {
            player.getInventory().setArmorContents(deserializeInventory(state.getArmorContents()));
        }

        // Restaurer offhand
        if (state.getOffHandItem() != null) {
            player.getInventory().setItemInOffHand(deserializeItemStack(state.getOffHandItem()));
        }

        // Restaurer Ender Chest
        if (state.getEnderChestContents() != null) {
            player.getEnderChest().setContents(deserializeInventory(state.getEnderChestContents()));
        }

        // Restaurer XP
        player.setLevel(state.getExpLevel());
        player.setExp(state.getExpProgress());
        player.setTotalExperience(state.getTotalExperience());

        // Restaurer vie et faim
        player.setHealth(Math.min(state.getHealth(), state.getMaxHealth()));
        player.setFoodLevel(state.getFoodLevel());
        player.setSaturation(state.getSaturation());
        player.setExhaustion(state.getExhaustion());

        // Effacer les effets actuels et appliquer les sauvegardés
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }

        if (state.getPotionEffects() != null) {
            for (PotionEffect effect : deserializePotionEffects(state.getPotionEffects())) {
                player.addPotionEffect(effect);
            }
        }

        // Restaurer autres états
        player.setFireTicks(state.getFireTicks());
        player.setRemainingAir(state.getRemainingAir());
        player.setFallDistance(state.getFallDistance());

        // Restaurer le point de spawn (lit)
        if (state.hasSpawnLocation()) {
            Location spawnLoc = new Location(
                    plugin.getServer().getWorld(state.getSpawnWorldName()),
                    state.getSpawnX(),
                    state.getSpawnY(),
                    state.getSpawnZ()
            );
            if (spawnLoc.getWorld() != null) {
                player.setBedSpawnLocation(spawnLoc, true);
                plugin.getLogger().info("Restored bed spawn location for " + player.getName());
            } else {
                plugin.getLogger().warning("Could not restore spawn location - world not found: " + state.getSpawnWorldName());
            }
        } else {
            // Réinitialiser le spawn si aucun n'était enregistré
            player.setBedSpawnLocation(null, true);
        }

        // Mettre à jour l'inventaire
        player.updateInventory();

        plugin.getLogger().info("State successfully applied to " + player.getName());
    }

    // ==================== SERIALIZATION HELPERS ====================

    /**
     * Sérialise un tableau d'ItemStack en tableau de bytes encodé Base64
     */
    private String[] serializeInventory(ItemStack[] items) {
        if (items == null) return null;

        String[] serialized = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            serialized[i] = serializeItemStack(items[i]);
        }
        return serialized;
    }

    /**
     * Désérialise un tableau de strings en tableau d'ItemStack
     */
    private ItemStack[] deserializeInventory(String[] serialized) {
        if (serialized == null) return new ItemStack[0];

        ItemStack[] items = new ItemStack[serialized.length];
        for (int i = 0; i < serialized.length; i++) {
            items[i] = deserializeItemStack(serialized[i]);
        }
        return items;
    }

    /**
     * Sérialise un ItemStack en String (utilise la sérialisation Bukkit)
     */
    private String serializeItemStack(ItemStack item) {
        if (item == null) return null;
        try {
            return java.util.Base64.getEncoder().encodeToString(item.serializeAsBytes());
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to serialize item: " + e.getMessage());
            return null;
        }
    }

    /**
     * Désérialise un String en ItemStack
     */
    private ItemStack deserializeItemStack(String serialized) {
        if (serialized == null || serialized.isEmpty()) return null;
        try {
            byte[] bytes = java.util.Base64.getDecoder().decode(serialized);
            return ItemStack.deserializeBytes(bytes);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to deserialize item: " + e.getMessage());
            return null;
        }
    }

    /**
     * Sérialise les effets de potion
     */
    private String[] serializePotionEffects(Collection<PotionEffect> effects) {
        if (effects == null || effects.isEmpty()) return new String[0];

        return effects.stream()
                .map(effect -> effect.getType().getKey().toString() + ";" +
                        effect.getDuration() + ";" +
                        effect.getAmplifier() + ";" +
                        effect.isAmbient() + ";" +
                        effect.hasParticles() + ";" +
                        effect.hasIcon())
                .toArray(String[]::new);
    }

    /**
     * Désérialise les effets de potion
     */
    private Collection<PotionEffect> deserializePotionEffects(String[] serialized) {
        Collection<PotionEffect> effects = new ArrayList<>();
        if (serialized == null) return effects;

        for (String s : serialized) {
            try {
                String[] parts = s.split(";");
                if (parts.length >= 6) {
                    org.bukkit.potion.PotionEffectType type = org.bukkit.Registry.EFFECT.get(
                            org.bukkit.NamespacedKey.fromString(parts[0])
                    );
                    if (type != null) {
                        effects.add(new PotionEffect(
                                type,
                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]),
                                Boolean.parseBoolean(parts[3]),
                                Boolean.parseBoolean(parts[4]),
                                Boolean.parseBoolean(parts[5])
                        ));
                    }
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to deserialize potion effect: " + e.getMessage());
            }
        }

        return effects;
    }

    // ==================== PLAYERDATA FILE MANAGEMENT ====================

    /**
     * Nom du fichier playerdata partagé (stocké dans le dossier du plugin)
     */
    private static final String SHARED_PLAYERDATA_FILE = "shared_playerdata.dat";

    /**
     * Sauvegarde le fichier playerdata du joueur vers le fichier partagé
     * Cette méthode capture TOUTES les données natives de Minecraft
     * @param player Le joueur dont on veut sauvegarder les données
     * @return true si la sauvegarde a réussi
     */
    public boolean savePlayerDataToShared(Player player) {
        try {
            // Forcer la sauvegarde des données du joueur par Minecraft
            player.saveData();

            // Trouver le fichier playerdata du joueur
            File playerDataFile = getPlayerDataFile(player);
            if (playerDataFile == null || !playerDataFile.exists()) {
                plugin.getLogger().warning("Could not find playerdata file for " + player.getName());
                return false;
            }

            // Destination: dossier du plugin
            File sharedFile = new File(plugin.getDataFolder(), SHARED_PLAYERDATA_FILE);
            plugin.getDataFolder().mkdirs();

            // Copier le fichier
            Files.copy(playerDataFile.toPath(), sharedFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            plugin.getLogger().info("Saved playerdata from " + player.getName() + " to shared file (" + 
                sharedFile.length() + " bytes)");
            return true;

        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save playerdata: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Charge le fichier playerdata partagé vers un joueur
     * Le joueur doit être déconnecté ou vient de se connecter
     * @param player Le joueur vers qui restaurer les données
     * @return true si la restauration a réussi
     */
    public boolean loadSharedPlayerDataTo(Player player) {
        try {
            File sharedFile = new File(plugin.getDataFolder(), SHARED_PLAYERDATA_FILE);
            if (!sharedFile.exists()) {
                plugin.getLogger().info("No shared playerdata file found - starting fresh");
                return false;
            }

            // Destination: fichier playerdata du joueur
            File playerDataFile = getPlayerDataFile(player);
            if (playerDataFile == null) {
                plugin.getLogger().warning("Could not determine playerdata path for " + player.getName());
                return false;
            }

            // Créer le dossier parent si nécessaire
            playerDataFile.getParentFile().mkdirs();

            // Copier le fichier partagé vers le joueur
            Files.copy(sharedFile.toPath(), playerDataFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            plugin.getLogger().info("Loaded shared playerdata to " + player.getName() + " (" + 
                sharedFile.length() + " bytes)");

            // Forcer Minecraft à recharger les données du joueur
            // Note: Cela ne fonctionne que si le joueur vient de se connecter ou va se reconnecter
            return true;

        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load playerdata: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Récupère le chemin du fichier playerdata d'un joueur
     * @param player Le joueur
     * @return Le fichier .dat du joueur, ou null si non trouvé
     */
    private File getPlayerDataFile(Player player) {
        World mainWorld = Bukkit.getWorlds().get(0);
        File worldFolder = mainWorld.getWorldFolder();
        File playerDataFolder = new File(worldFolder, "playerdata");
        return new File(playerDataFolder, player.getUniqueId().toString() + ".dat");
    }

    /**
     * Vérifie si un fichier playerdata partagé existe
     * @return true si le fichier existe
     */
    public boolean hasSharedPlayerData() {
        File sharedFile = new File(plugin.getDataFolder(), SHARED_PLAYERDATA_FILE);
        return sharedFile.exists();
    }
}
