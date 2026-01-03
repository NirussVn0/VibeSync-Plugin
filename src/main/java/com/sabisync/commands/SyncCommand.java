package com.sabisync.commands;

import com.sabisync.core.model.PlayerGroup;
import com.sabisync.core.model.GroupSettings;
import com.sabisync.core.service.GroupService;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.stream.Collectors;

public class SyncCommand implements CommandExecutor {
    private final GroupService groupService;

    public SyncCommand(GroupService groupService) {
        this.groupService = groupService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        try {
            switch (sub) {
                case "create" -> {
                    if (args.length < 2) {
                        player.sendMessage("§cUsage: /ss create <name>");
                        return true;
                    }
                    groupService.createGroup(args[1], player);
                    player.sendMessage("§aGroup " + args[1] + " created!");
                }
                case "join" -> {
                    if (args.length < 2) {
                        player.sendMessage("§cUsage: /ss join <group_name>");
                        return true;
                    }
                    groupService.joinGroup(player, args[1]);
                    player.sendMessage("§aJoined group " + args[1] + "!");
                }
                case "leave" -> {
                    groupService.leaveGroup(player);
                    player.sendMessage("§aYou left your group.");
                }
                case "invite" -> {
                     if (args.length < 2) {
                        player.sendMessage("§cUsage: /ss invite <player>");
                        return true;
                    }
                    Player target = Bukkit.getPlayer(args[1]);
                    if (target == null) {
                        player.sendMessage("§cPlayer not found.");
                        return true;
                    }
                    target.sendMessage("§e" + player.getName() + " invited you to join their Sync Group!");
                    target.sendMessage("§eType §7/ss join " + groupService.getGroup(player).getName() + " §eto accept.");
                    player.sendMessage("§aInvite sent to " + target.getName());
                }
                case "setting" -> handleSettings(player, args);
                
                case "team", "info" -> {
                    PlayerGroup group = groupService.getGroup(player);
                    if (group == null) {
                        player.sendMessage("§cYou are not in a group.");
                        return true;
                    }
                    
                    player.sendMessage("§8§m------------------------------");
                    player.sendMessage("§6§l TEAM INFO: §e" + group.getName());
                    player.sendMessage("");
                    
                    String members = group.getMembers().stream()
                        .map(uid -> {
                             Player p = Bukkit.getPlayer(uid);
                             return (p != null && p.isOnline() ? "§a" : "§7") + Bukkit.getOfflinePlayer(uid).getName();
                        })
                        .collect(Collectors.joining("§f, "));
                    player.sendMessage("§f Members: " + members);
                    player.sendMessage("");
                    player.sendMessage("§f Settings:");
                    GroupSettings s = group.getSettings();
                    player.sendMessage(formatSetting("Health", s.syncHealth()) + "  " + formatSetting("Food", s.syncFood()));
                    player.sendMessage(formatSetting("Death", s.syncDeath()) + "  " + formatSetting("Armor", s.syncArmor()));
                    player.sendMessage(formatSetting("Hotbar", s.syncHotbar()) + "  " + formatSetting("Storage", s.syncInventory()));
                    player.sendMessage("§8§m------------------------------");
                }
                case "kick" -> {
                    if (args.length < 2) {
                        player.sendMessage("§cUsage: /ss kick <player>");
                        return true;
                    }
                    PlayerGroup group = groupService.getGroup(player);
                    if (group == null) {
                        player.sendMessage("§cYou are not in a group.");
                        return true;
                    }
                    Player target = Bukkit.getPlayer(args[1]);
                    if (target == null) {
                         player.sendMessage("§cPlayer not found.");
                         return true;
                    }
                    if (!group.hasMember(target.getUniqueId())) {
                         player.sendMessage("§cPlayer is not in your group.");
                         return true;
                    }
                    groupService.leaveGroup(target);
                    target.sendMessage("§cYou were kicked from the group.");
                    player.sendMessage("§aKicked " + target.getName());
                }
                case "delete" -> {
                    PlayerGroup group = groupService.getGroup(player);
                    if (group == null) {
                        player.sendMessage("§cYou are not in a group.");
                        return true;
                    }
                     for (UUID memberId : group.getMembers()) {
                        Player p = Bukkit.getPlayer(memberId);
                        if (p != null) p.sendMessage("§c§lTeam deleted by " + player.getName());
                    }
                    for (UUID memberId : java.util.Set.copyOf(group.getMembers())) { 
                         Player p = Bukkit.getPlayer(memberId);
                         if(p!=null) groupService.leaveGroup(p);
                    }
                    player.sendMessage("§aTeam deleted.");
                }
                
                default -> sendHelp(player);
            }
        } catch (IllegalArgumentException e) {
            player.sendMessage("§cError: " + e.getMessage());
        }

        return true;
    }
    
    private String formatSetting(String name, boolean enabled) {
        return "§7" + name + ": " + (enabled ? "§aON" : "§cOFF");
    }
    
    private void handleSettings(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("§cUsage: /ss setting <feature> <true/false>");
            player.sendMessage("Features: health, death, food, armor, hotbar, inventory");
            return;
        }
        
        PlayerGroup group = groupService.getGroup(player);
        if (group == null) {
            player.sendMessage("§cYou are not in a group.");
            return;
        }
        
        String feature = args[1].toLowerCase();
        boolean value = Boolean.parseBoolean(args[2]);
        GroupSettings current = group.getSettings();
        GroupSettings next = switch(feature) {
            case "health" -> current.withSyncHealth(value);
            case "death" -> current.withSyncDeath(value);
            case "food" -> current.withSyncFood(value);
            case "armor" -> current.withSyncArmor(value);
            case "hotbar" -> current.withSyncHotbar(value);
            case "inventory" -> current.withSyncInventory(value);
            default -> null;
        };
        
        if (next == null) {
             player.sendMessage("§cUnknown feature: " + feature);
        } else {
            group.setSettings(next);
            player.sendMessage("§aSetting " + feature + " set to " + value);
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6--- SabiSync Help ---");
        player.sendMessage("§e/ss create <name> §7- Create a group");
        player.sendMessage("§e/ss join <name> §7- Join a group");
        player.sendMessage("§e/ss invite <player> §7- Invite a player");
        player.sendMessage("§e/ss leave §7- Leave group");
        player.sendMessage("§e/ss kick <player> §7- Kick member");
        player.sendMessage("§e/ss delete §7- Delete team");
        player.sendMessage("§e/ss team §7- View team info");
        player.sendMessage("§e/ss setting <feature> <value> §7- Toggle features");
    }
}
