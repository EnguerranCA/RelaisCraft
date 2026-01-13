package fr.lairhisson.relaiscraft.models;

import java.util.UUID;

/**
 * Représente les données d'une session terminée (historique)
 */
public class SessionData {

    private final int sessionNumber;
    private final UUID playerUUID;
    private final String playerName;
    private final long endTime;

    public SessionData(int sessionNumber, UUID playerUUID, String playerName, long endTime) {
        this.sessionNumber = sessionNumber;
        this.playerUUID = playerUUID;
        this.playerName = playerName;
        this.endTime = endTime;
    }

    public int getSessionNumber() {
        return sessionNumber;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public String getPlayerName() {
        return playerName;
    }

    public long getEndTime() {
        return endTime;
    }
}
