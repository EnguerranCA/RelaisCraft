package fr.lairhisson.relaiscraft.managers;

import fr.lairhisson.relaiscraft.RelaisCraft;
import fr.lairhisson.relaiscraft.models.PlayerState;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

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
}
