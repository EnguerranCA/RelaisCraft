package fr.lairhisson.relaiscraft.models;

/**
 * Représente l'état complet d'un joueur à sauvegarder/restaurer
 */
public class PlayerState {

    // Position et orientation
    private String worldName;
    private double x, y, z;
    private float yaw, pitch;

    // Inventaire
    private String[] inventoryContents;
    private String[] armorContents;
    private String offHandItem;
    private String[] enderChestContents;

    // Expérience
    private int expLevel;
    private float expProgress;
    private int totalExperience;

    // Vie et faim
    private double health;
    private double maxHealth;
    private int foodLevel;
    private float saturation;
    private float exhaustion;

    // Effets de potion
    private String[] potionEffects;

    // Autres états
    private int fireTicks;
    private int remainingAir;
    private float fallDistance;

    // Point de spawn (lit)
    private boolean hasSpawnLocation;
    private String spawnWorldName;
    private double spawnX;
    private double spawnY;
    private double spawnZ;

    // Métadonnées
    private long captureTime;

    // ==================== GETTERS & SETTERS ====================

    public String getWorldName() {
        return worldName;
    }

    public void setWorldName(String worldName) {
        this.worldName = worldName;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public String[] getInventoryContents() {
        return inventoryContents;
    }

    public void setInventoryContents(String[] inventoryContents) {
        this.inventoryContents = inventoryContents;
    }

    public String[] getArmorContents() {
        return armorContents;
    }

    public void setArmorContents(String[] armorContents) {
        this.armorContents = armorContents;
    }

    public String getOffHandItem() {
        return offHandItem;
    }

    public void setOffHandItem(String offHandItem) {
        this.offHandItem = offHandItem;
    }

    public String[] getEnderChestContents() {
        return enderChestContents;
    }

    public void setEnderChestContents(String[] enderChestContents) {
        this.enderChestContents = enderChestContents;
    }

    public int getExpLevel() {
        return expLevel;
    }

    public void setExpLevel(int expLevel) {
        this.expLevel = expLevel;
    }

    public float getExpProgress() {
        return expProgress;
    }

    public void setExpProgress(float expProgress) {
        this.expProgress = expProgress;
    }

    public int getTotalExperience() {
        return totalExperience;
    }

    public void setTotalExperience(int totalExperience) {
        this.totalExperience = totalExperience;
    }

    public double getHealth() {
        return health;
    }

    public void setHealth(double health) {
        this.health = health;
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(double maxHealth) {
        this.maxHealth = maxHealth;
    }

    public int getFoodLevel() {
        return foodLevel;
    }

    public void setFoodLevel(int foodLevel) {
        this.foodLevel = foodLevel;
    }

    public float getSaturation() {
        return saturation;
    }

    public void setSaturation(float saturation) {
        this.saturation = saturation;
    }

    public float getExhaustion() {
        return exhaustion;
    }

    public void setExhaustion(float exhaustion) {
        this.exhaustion = exhaustion;
    }

    public String[] getPotionEffects() {
        return potionEffects;
    }

    public void setPotionEffects(String[] potionEffects) {
        this.potionEffects = potionEffects;
    }

    public int getFireTicks() {
        return fireTicks;
    }

    public void setFireTicks(int fireTicks) {
        this.fireTicks = fireTicks;
    }

    public int getRemainingAir() {
        return remainingAir;
    }

    public void setRemainingAir(int remainingAir) {
        this.remainingAir = remainingAir;
    }

    public float getFallDistance() {
        return fallDistance;
    }

    public void setFallDistance(float fallDistance) {
        this.fallDistance = fallDistance;
    }

    public long getCaptureTime() {
        return captureTime;
    }

    public void setCaptureTime(long captureTime) {
        this.captureTime = captureTime;
    }

    public boolean hasSpawnLocation() {
        return hasSpawnLocation;
    }

    public void setHasSpawnLocation(boolean hasSpawnLocation) {
        this.hasSpawnLocation = hasSpawnLocation;
    }

    public String getSpawnWorldName() {
        return spawnWorldName;
    }

    public void setSpawnWorldName(String spawnWorldName) {
        this.spawnWorldName = spawnWorldName;
    }

    public double getSpawnX() {
        return spawnX;
    }

    public void setSpawnX(double spawnX) {
        this.spawnX = spawnX;
    }

    public double getSpawnY() {
        return spawnY;
    }

    public void setSpawnY(double spawnY) {
        this.spawnY = spawnY;
    }

    public double getSpawnZ() {
        return spawnZ;
    }

    public void setSpawnZ(double spawnZ) {
        this.spawnZ = spawnZ;
    }
}
