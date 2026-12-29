package com.example.ffa;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerListener implements Listener {
    private final FFAPlugin plugin;

    public PlayerListener(FFAPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        event.getDrops().clear();
        event.setDroppedExp(0);
        event.setKeepInventory(true);
        event.setKeepLevel(true);

        plugin.stopCombat(player);

        if (player.getKiller() != null) {
            Player killer = player.getKiller();
            killer.setHealth(killer.getMaxHealth());
            killer.setFoodLevel(20);
            killer.setSaturation(20);
            plugin.stopCombat(killer);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Location ffaSpawn = plugin.getFFASpawn();
        if (ffaSpawn != null) {
            event.setRespawnLocation(ffaSpawn);
        }
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            plugin.giveKit(player);
            plugin.setPendingAcceptance(player, false);
        }, 1L);
    }
}
