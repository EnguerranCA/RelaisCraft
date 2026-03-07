package fr.lairhisson.relaiscraft;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de base pour les modèles de données RelaisCraft
 */
@DisplayName("RelaisCraft Model Tests")
class RelaisCraftTest {

    @Test
    @DisplayName("PlayerState doit pouvoir stocker et récupérer la position")
    void playerStateShouldStorePosition() {
        fr.lairhisson.relaiscraft.models.PlayerState state = new fr.lairhisson.relaiscraft.models.PlayerState();
        
        state.setX(100.5);
        state.setY(64.0);
        state.setZ(-200.3);
        state.setYaw(45.0f);
        state.setPitch(-10.0f);
        state.setWorldName("world");
        
        assertEquals(100.5, state.getX(), 0.01);
        assertEquals(64.0, state.getY(), 0.01);
        assertEquals(-200.3, state.getZ(), 0.01);
        assertEquals(45.0f, state.getYaw(), 0.01);
        assertEquals(-10.0f, state.getPitch(), 0.01);
        assertEquals("world", state.getWorldName());
    }

    @Test
    @DisplayName("PlayerState doit pouvoir stocker la vie et la faim")
    void playerStateShouldStoreHealthAndFood() {
        fr.lairhisson.relaiscraft.models.PlayerState state = new fr.lairhisson.relaiscraft.models.PlayerState();
        
        state.setHealth(15.0);
        state.setMaxHealth(20.0);
        state.setFoodLevel(18);
        state.setSaturation(4.5f);
        state.setExhaustion(0.5f);
        
        assertEquals(15.0, state.getHealth(), 0.01);
        assertEquals(20.0, state.getMaxHealth(), 0.01);
        assertEquals(18, state.getFoodLevel());
        assertEquals(4.5f, state.getSaturation(), 0.01);
        assertEquals(0.5f, state.getExhaustion(), 0.01);
    }

    @Test
    @DisplayName("PlayerState doit pouvoir stocker l'XP")
    void playerStateShouldStoreExperience() {
        fr.lairhisson.relaiscraft.models.PlayerState state = new fr.lairhisson.relaiscraft.models.PlayerState();
        
        state.setExpLevel(25);
        state.setExpProgress(0.75f);
        state.setTotalExperience(1000);
        
        assertEquals(25, state.getExpLevel());
        assertEquals(0.75f, state.getExpProgress(), 0.01);
        assertEquals(1000, state.getTotalExperience());
    }

    @Test
    @DisplayName("PlayerState doit pouvoir stocker le spawn location")
    void playerStateShouldStoreSpawnLocation() {
        fr.lairhisson.relaiscraft.models.PlayerState state = new fr.lairhisson.relaiscraft.models.PlayerState();
        
        state.setHasSpawnLocation(true);
        state.setSpawnWorldName("world");
        state.setSpawnX(50.0);
        state.setSpawnY(65.0);
        state.setSpawnZ(50.0);
        
        assertTrue(state.hasSpawnLocation());
        assertEquals("world", state.getSpawnWorldName());
        assertEquals(50.0, state.getSpawnX(), 0.01);
        assertEquals(65.0, state.getSpawnY(), 0.01);
        assertEquals(50.0, state.getSpawnZ(), 0.01);
    }

    @Test
    @DisplayName("PlayerState doit stocker le timestamp de capture")
    void playerStateShouldStoreCaptureTime() {
        fr.lairhisson.relaiscraft.models.PlayerState state = new fr.lairhisson.relaiscraft.models.PlayerState();
        long now = System.currentTimeMillis();
        
        state.setCaptureTime(now);
        
        assertEquals(now, state.getCaptureTime());
    }
}
