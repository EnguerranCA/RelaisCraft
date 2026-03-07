package fr.lairhisson.relaiscraft;

import fr.lairhisson.relaiscraft.models.SessionData;
import org.junit.jupiter.api.*;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour le modèle SessionData
 */
@DisplayName("Session Data Model Tests")
class ConfigManagerTest {

    @Test
    @DisplayName("SessionData doit stocker le numéro de session")
    void sessionDataShouldStoreSessionNumber() {
        UUID uuid = UUID.randomUUID();
        SessionData data = new SessionData(5, uuid, "TestPlayer", System.currentTimeMillis());
        
        assertEquals(5, data.getSessionNumber());
    }

    @Test
    @DisplayName("SessionData doit stocker l'UUID du joueur")
    void sessionDataShouldStorePlayerUUID() {
        UUID uuid = UUID.randomUUID();
        SessionData data = new SessionData(1, uuid, "TestPlayer", System.currentTimeMillis());
        
        assertEquals(uuid, data.getPlayerUUID());
    }

    @Test
    @DisplayName("SessionData doit stocker le nom du joueur")
    void sessionDataShouldStorePlayerName() {
        UUID uuid = UUID.randomUUID();
        SessionData data = new SessionData(1, uuid, "TestPlayer", System.currentTimeMillis());
        
        assertEquals("TestPlayer", data.getPlayerName());
    }

    @Test
    @DisplayName("SessionData doit stocker le timestamp")
    void sessionDataShouldStoreTimestamp() {
        UUID uuid = UUID.randomUUID();
        long timestamp = System.currentTimeMillis();
        SessionData data = new SessionData(1, uuid, "TestPlayer", timestamp);
        
        assertEquals(timestamp, data.getEndTime());
    }

    @Test
    @DisplayName("Deux SessionData différents doivent être distinguables")
    void differentSessionDataShouldBeDifferent() {
        UUID uuid1 = UUID.randomUUID();
        UUID uuid2 = UUID.randomUUID();
        SessionData data1 = new SessionData(1, uuid1, "Player1", System.currentTimeMillis());
        SessionData data2 = new SessionData(2, uuid2, "Player2", System.currentTimeMillis());
        
        assertNotEquals(data1.getSessionNumber(), data2.getSessionNumber());
        assertNotEquals(data1.getPlayerName(), data2.getPlayerName());
    }
}
