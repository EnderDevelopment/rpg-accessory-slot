package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class Main extends JavaPlugin {

    public static final NamespacedKey ACCESSORY_KEY = new NamespacedKey("rpgaccessory", "accessory_type");

    private AccessoryManager accessoryManager;
    private BukkitTask charmTask;

    @Override
    public void onEnable() {
        accessoryManager = new AccessoryManager(this);
        Bukkit.getPluginManager().registerEvents(new AccessoryListener(this, accessoryManager), this);
        AccessoryCommand cmd = new AccessoryCommand(accessoryManager);
        getCommand("accessory").setExecutor(cmd);
        getCommand("accessory").setTabCompleter(cmd);
        // Keep the Miner charm's Haste II active (potion effects can be drunk away / expired)
        charmTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                accessoryManager.tickMinerCharm(p);
            }
        }, 40L, 40L);
        getLogger().info("RPG Accessory slot enabled. No crafting recipes: quest rewards only.");
    }

    @Override
    public void onDisable() {
        if (charmTask != null) charmTask.cancel();
        for (Player p : Bukkit.getOnlinePlayers()) {
            accessoryManager.clearEffects(p);
        }
    }
}
