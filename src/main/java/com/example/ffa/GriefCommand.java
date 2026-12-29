package com.example.ffa;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GriefCommand implements CommandExecutor {
    private final FFAPlugin plugin;

    public GriefCommand(FFAPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }
        Player player = (Player) sender;

        Location returnLoc = plugin.getReturnLocation(player);
        if (returnLoc != null) {
            plugin.stopCombat(player);
            plugin.setPendingAcceptance(player, false);

            player.teleport(returnLoc);
            plugin.clearReturnLocation(player);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.grief-teleported", "&aВы возвращены в исходную точку.")));
        } else {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.no-return-location", "&cИсходная точка не найдена.")));
        }

        return true;
    }
}
