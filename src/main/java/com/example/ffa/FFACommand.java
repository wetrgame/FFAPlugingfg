package com.example.ffa;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class FFACommand implements CommandExecutor {
    private final FFAPlugin plugin;

    public FFACommand(FFAPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }
        Player player = (Player) sender;

        if (args.length > 0) {
            if (args[0].equalsIgnoreCase("accept")) {
                if (plugin.isPendingAcceptance(player)) {
                    plugin.setPendingAcceptance(player, false);
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                            plugin.getConfig().getString("messages.accept-success", "&aВы согласились с правилами.")));
                }
                return true;
            }
            if (args[0].equalsIgnoreCase("decline")) {
                if (plugin.isPendingAcceptance(player)) {
                    plugin.setPendingAcceptance(player, false);
                    plugin.stopCombat(player);
                    Location returnLoc = plugin.getReturnLocation(player);
                    if (returnLoc != null) {
                        player.teleport(returnLoc);
                        plugin.clearReturnLocation(player);
                    }
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                            plugin.getConfig().getString("messages.decline-success", "&cВы отказались от участия в FFA.")));
                }
                return true;
            }
        }

        if (plugin.isInCombat(player)) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.combat-blocked", "&cВы не можете использовать команды во время боя!")));
            return true;
        }

        World ffaWorld = plugin.getFFAWorld();
        if (ffaWorld == null) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.no-ffa-world", "&cМир FFA не найден!")));
            return true;
        }

        plugin.setReturnLocation(player, player.getLocation());

        Location spawn = plugin.getFFASpawn();
        if (spawn != null) {
            player.teleport(spawn);
        } else {
            player.teleport(ffaWorld.getSpawnLocation());
        }

        plugin.giveKit(player);
        plugin.setPendingAcceptance(player, true);
        sendRules(player);

        return true;
    }

    private void sendRules(Player player) {
        for (String line : plugin.getConfig().getStringList("messages.ffa-rules")) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', line));
        }

        String acceptText = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("messages.accept-button", "&a[СОГЛАСИТЬСЯ]"));
        String declineText = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("messages.decline-button", "&c[ОТКАЗАТЬСЯ]"));

        TextComponent accept = new TextComponent(acceptText);
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/ffa accept"));

        TextComponent decline = new TextComponent(declineText);
        decline.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/ffa decline"));

        TextComponent separator = new TextComponent("  ");

        player.spigot().sendMessage(accept, separator, decline);
    }
}
