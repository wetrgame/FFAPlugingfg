package com.example.ffa;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AdminCommand implements CommandExecutor {
    private final FFAPlugin plugin;

    public AdminCommand(FFAPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage(ChatColor.YELLOW + "Использование: /ffaplugin <reload|setspawn|info>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload":
                plugin.reloadConfig();
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                        plugin.getConfig().getString("messages.reloaded", "&aКонфигурация перезагружена.")));
                break;

            case "setspawn":
                if (sender instanceof Player) {
                    Player player = (Player) sender;
                    Location loc = player.getLocation();
                    plugin.getConfig().set("ffa-spawn.x", loc.getX());
                    plugin.getConfig().set("ffa-spawn.y", loc.getY());
                    plugin.getConfig().set("ffa-spawn.z", loc.getZ());
                    plugin.getConfig().set("ffa-spawn.yaw", loc.getYaw());
                    plugin.getConfig().set("ffa-spawn.pitch", loc.getPitch());
                    plugin.saveConfig();
                    sender.sendMessage(ChatColor.GREEN + "Точка спавна FFA установлена.");
                } else {
                    sender.sendMessage(ChatColor.RED + "Только для игроков.");
                }
                break;

            case "info":
                sender.sendMessage(ChatColor.YELLOW + "=== FFAPlugin ===");
                sender.sendMessage(ChatColor.YELLOW + "Мир FFA: " + plugin.getConfig().getString("ffa-world"));
                sender.sendMessage(ChatColor.YELLOW + "Длительность боя: " + plugin.getConfig().getLong("combat-duration") + " сек");
                break;

            default:
                sender.sendMessage(ChatColor.RED + "Неизвестная подкоманда.");
        }

        return true;
    }
}
