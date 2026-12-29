package com.example.ffa;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class IgnorePvPCommand implements CommandExecutor {
    private final FFAPlugin plugin;

    public IgnorePvPCommand(FFAPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }
        Player player = (Player) sender;

        if (args.length < 1) {
            player.sendMessage(ChatColor.RED + "Использование: /ignorepvp <ник>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            player.sendMessage(ChatColor.RED + "Игрок не найден.");
            return true;
        }

        if (plugin.isPvPDisabled(player, target)) {
            plugin.removeIgnorePvP(player, target);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.ignorepvp-removed", "&aPvP с игроком %player% разрешено.")
                            .replace("%player%", target.getName())));
        } else {
            plugin.addIgnorePvP(player, target);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.ignorepvp-added", "&aPvP с игроком %player% запрещено.")
                            .replace("%player%", target.getName())));
        }

        return true;
    }
}
