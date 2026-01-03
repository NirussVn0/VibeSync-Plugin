package com.sabisync.core.service;

import com.sabisync.core.model.PlayerGroup;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class SyncService {
    private final JavaPlugin plugin;
    
    public SyncService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private void runSync(Player target, Runnable action) {
        target.setMetadata("SABISYNC_IGNORE", new org.bukkit.metadata.FixedMetadataValue(plugin, true));
        try {
            action.run();
        } finally {
            target.removeMetadata("SABISYNC_IGNORE", plugin);
        }
    }

    public void syncHealth(PlayerGroup group, double newHealth) {
        if (!group.getSettings().syncHealth()) return;
        double safeHealth = Math.max(0, Math.min(newHealth, 20.0));
        
        for (UUID memberId : group.getMembers()) {
            Player p = Bukkit.getPlayer(memberId);
            if (p != null && p.isValid()) {
                double maxH = p.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
                double finalH = Math.min(safeHealth, maxH);
                if (Math.abs(p.getHealth() - finalH) > 0.01) {
                    runSync(p, () -> p.setHealth(finalH));
                }
            }
        }
    }

    public void propagateDeath(PlayerGroup group, Player originalVictim) {
        if (!group.getSettings().syncDeath()) return;
        
        for (UUID memberId : group.getMembers()) {
            if (memberId.equals(originalVictim.getUniqueId())) continue;
            Player p = Bukkit.getPlayer(memberId);
            if (p != null && !p.isDead()) {
                runSync(p, () -> {
                    p.setHealth(0);
                    p.sendMessage("§cLinked Death: §f" + originalVictim.getName() + " died!");
                });
            }
        }
    }

    public void syncFood(PlayerGroup group, int foodLevel) {
        if (!group.getSettings().syncFood()) return;
        for (UUID memberId : group.getMembers()) {
            Player p = Bukkit.getPlayer(memberId);
            if (p != null && p.isValid() && p.getFoodLevel() != foodLevel) {
                runSync(p, () -> p.setFoodLevel(foodLevel));
            }
        }
    }
    
    public void syncInventory(PlayerGroup group, Player source) {
        ItemStack[] contents = source.getInventory().getContents();
        ItemStack[] armor = source.getInventory().getArmorContents();
        
        for (UUID memberId : group.getMembers()) {
            if (memberId.equals(source.getUniqueId())) continue;
            
            Player target = Bukkit.getPlayer(memberId);
            if (target != null && target.isValid()) {
               runSync(target, () -> {
                   if (group.getSettings().syncArmor()) {
                       target.getInventory().setArmorContents(armor);
                   }
                   if (group.getSettings().syncHotbar()) {
                       for (int i = 0; i < 9; i++) {
                           target.getInventory().setItem(i, contents[i]);
                       }
                       target.getInventory().setItemInOffHand(source.getInventory().getItemInOffHand());
                   }
                   if (group.getSettings().syncInventory()) {
                       for (int i = 9; i < 36; i++) {
                           target.getInventory().setItem(i, contents[i]);
                       }
                   }
               });
            }
        }
    }
}
