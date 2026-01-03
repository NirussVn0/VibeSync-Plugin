package com.sabisync.listeners;

import com.sabisync.core.model.PlayerGroup;
import com.sabisync.core.service.GroupService;
import com.sabisync.core.service.SyncService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class SyncListener implements Listener {
    private final GroupService groupService;
    private final SyncService syncService;
    private final JavaPlugin plugin;

    public SyncListener(JavaPlugin plugin, GroupService groupService, SyncService syncService) {
        this.plugin = plugin;
        this.groupService = groupService;
        this.syncService = syncService;
    }

    private boolean shouldIgnore(Player p) {
        return p.hasMetadata("SABISYNC_IGNORE");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (shouldIgnore(player)) return;
        PlayerGroup group = groupService.getGroup(player);
        if (group != null) syncService.syncHealth(group, player.getHealth() - event.getFinalDamage());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onRegainHealth(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (shouldIgnore(player)) return;
        PlayerGroup group = groupService.getGroup(player);
        if (group != null) syncService.syncHealth(group, player.getHealth() + event.getAmount());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFoodChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (shouldIgnore(player)) return;
        PlayerGroup group = groupService.getGroup(player);
        if (group != null) syncService.syncFood(group, event.getFoodLevel());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        PlayerGroup group = groupService.getGroup(player);
        if (group != null) syncService.propagateDeath(group, player);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (shouldIgnore(player)) return;
        PlayerGroup group = groupService.getGroup(player);
        if (group == null) return;
        
        plugin.getServer().getScheduler().runTask(plugin, () -> syncService.syncInventory(group, player));
    }
    
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDropAndPickup(PlayerDropItemEvent event) {
         if (shouldIgnore(event.getPlayer())) return;
         PlayerGroup group = groupService.getGroup(event.getPlayer());
         if (group != null) {
             plugin.getServer().getScheduler().runTask(plugin, () -> syncService.syncInventory(group, event.getPlayer()));
         }
    }
    
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemHeldChange(PlayerItemHeldEvent event) {
        // Hotbar scroll sync?
    }
    
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSwapHandItems(PlayerSwapHandItemsEvent event) {
        if (shouldIgnore(event.getPlayer())) return;
        PlayerGroup group = groupService.getGroup(event.getPlayer());
        if (group != null && group.getSettings().syncHotbar()) {
            plugin.getServer().getScheduler().runTask(plugin, () -> syncService.syncInventory(group, event.getPlayer()));
        }
    }
}
