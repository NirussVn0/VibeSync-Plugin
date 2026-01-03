package com.sabisync.core.model;

/**
 * Immutable record holding settings for a synchronization group.
 *
 * @param syncHealth    Whether to synchronize health.
 * @param syncDeath     Whether one player's death kills the entire group.
 * @param syncFood      Whether to synchronize food levels.
 * @param syncArmor     Whether to synchronize armor slots.
 * @param syncHotbar    Whether to synchronize slots 0-8 and off-hand.
 * @param syncInventory Whether to synchronize the main storage (9-35).
 */
public record GroupSettings(
    boolean syncHealth,
    boolean syncDeath,
    boolean syncFood,
    boolean syncArmor,
    boolean syncHotbar,
    boolean syncInventory
) {
    public static GroupSettings DEFAULT = new GroupSettings(true, true, true, true, true, true);

    public GroupSettings withSyncHealth(boolean value) {
        return new GroupSettings(value, syncDeath, syncFood, syncArmor, syncHotbar, syncInventory);
    }
    
    public GroupSettings withSyncDeath(boolean value) {
        return new GroupSettings(syncHealth, value, syncFood, syncArmor, syncHotbar, syncInventory);
    }
    
    public GroupSettings withSyncFood(boolean value) {
        return new GroupSettings(syncHealth, syncDeath, value, syncArmor, syncHotbar, syncInventory);
    }
    
    public GroupSettings withSyncArmor(boolean value) {
        return new GroupSettings(syncHealth, syncDeath, syncFood, value, syncHotbar, syncInventory);
    }
    
    public GroupSettings withSyncHotbar(boolean value) {
        return new GroupSettings(syncHealth, syncDeath, syncFood, syncArmor, value, syncInventory);
    }
    
    public GroupSettings withSyncInventory(boolean value) {
        return new GroupSettings(syncHealth, syncDeath, syncFood, syncArmor, syncHotbar, value);
    }
}
