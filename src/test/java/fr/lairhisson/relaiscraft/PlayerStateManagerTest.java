package fr.lairhisson.relaiscraft;

import fr.lairhisson.relaiscraft.models.PlayerState;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour le modèle PlayerState
 */
@DisplayName("Player State Model Tests")
class PlayerStateManagerTest {

    @Test
    @DisplayName("PlayerState doit stocker l'inventaire sérialisé")
    void playerStateShouldStoreInventory() {
        PlayerState state = new PlayerState();
        String[] inventory = new String[]{"item1_base64", "item2_base64", null, "item3_base64"};
        
        state.setInventoryContents(inventory);
        
        assertArrayEquals(inventory, state.getInventoryContents());
    }

    @Test
    @DisplayName("PlayerState doit stocker l'armure sérialisée")
    void playerStateShouldStoreArmor() {
        PlayerState state = new PlayerState();
        String[] armor = new String[]{"helmet", "chestplate", "leggings", "boots"};
        
        state.setArmorContents(armor);
        
        assertArrayEquals(armor, state.getArmorContents());
    }

    @Test
    @DisplayName("PlayerState doit stocker l'offhand")
    void playerStateShouldStoreOffhand() {
        PlayerState state = new PlayerState();
        String offhand = "shield_base64";
        
        state.setOffHandItem(offhand);
        
        assertEquals(offhand, state.getOffHandItem());
    }

    @Test
    @DisplayName("PlayerState doit stocker l'ender chest")
    void playerStateShouldStoreEnderChest() {
        PlayerState state = new PlayerState();
        String[] enderChest = new String[]{"item1", "item2", "item3"};
        
        state.setEnderChestContents(enderChest);
        
        assertArrayEquals(enderChest, state.getEnderChestContents());
    }

    @Test
    @DisplayName("PlayerState doit stocker les effets de potion")
    void playerStateShouldStorePotionEffects() {
        PlayerState state = new PlayerState();
        String[] effects = new String[]{"minecraft:speed;100;1;false;true;true"};
        
        state.setPotionEffects(effects);
        
        assertArrayEquals(effects, state.getPotionEffects());
    }

    @Test
    @DisplayName("PlayerState doit stocker fire ticks et air restant")
    void playerStateShouldStoreEnvironmentState() {
        PlayerState state = new PlayerState();
        
        state.setFireTicks(100);
        state.setRemainingAir(200);
        state.setFallDistance(5.5f);
        
        assertEquals(100, state.getFireTicks());
        assertEquals(200, state.getRemainingAir());
        assertEquals(5.5f, state.getFallDistance(), 0.01);
    }

    @Test
    @DisplayName("PlayerState sans spawn location doit retourner false")
    void playerStateWithoutSpawnShouldReturnFalse() {
        PlayerState state = new PlayerState();
        state.setHasSpawnLocation(false);
        
        assertFalse(state.hasSpawnLocation());
    }

    @Test
    @DisplayName("PlayerState avec spawn location doit retourner true")
    void playerStateWithSpawnShouldReturnTrue() {
        PlayerState state = new PlayerState();
        state.setHasSpawnLocation(true);
        state.setSpawnWorldName("world");
        state.setSpawnX(0);
        state.setSpawnY(64);
        state.setSpawnZ(0);
        
        assertTrue(state.hasSpawnLocation());
        assertEquals("world", state.getSpawnWorldName());
    }
}
