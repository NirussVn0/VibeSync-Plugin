package com.sabisync;

import com.sabisync.commands.SyncCommand;
import com.sabisync.core.service.GroupService;
import com.sabisync.core.service.SyncService;
import com.sabisync.infrastructure.repository.GroupRepository;
import com.sabisync.listeners.SyncListener;
import org.bukkit.plugin.java.JavaPlugin;

public class SabiSyncPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("Creator by Sabi Of Vibe Lab");
        
        // 1. Infrastructure
        GroupRepository groupRepository = new GroupRepository();
        
        // 2. Services
        GroupService groupService = new GroupService(groupRepository);
        SyncService syncService = new SyncService(this);
        
        // 3. Command Executors
        if (getCommand("sabisync") != null) {
            getCommand("sabisync").setExecutor(new SyncCommand(groupService));
        }

        // 4. Event Listeners
        getServer().getPluginManager().registerEvents(
            new SyncListener(this, groupService, syncService), this
        );
        
        getLogger().info("SabiSync has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("SabiSync has been disabled!");
    }
}
