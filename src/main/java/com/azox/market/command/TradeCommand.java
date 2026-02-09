package com.azox.market.command;

import com.azox.market.service.TradeService;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor
public class TradeCommand implements CommandExecutor, TabCompleter {

    private final TradeService tradeService;

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] arguments) {
        if (!(sender instanceof final Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        if (arguments.length < 1) {
            player.sendMessage("§eUsage: /trade <player>");
            return true;
        }
        final Player targetPlayer = Bukkit.getPlayerExact(arguments[0]);
        if (targetPlayer == null) {
            player.sendMessage("§cPlayer not found.");
            return true;
        }
        if (targetPlayer.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage("§cYou cannot trade yourself.");
            return true;
        }
        this.tradeService.handleTradeCommand(player, targetPlayer);
        return true;
    }

    @Override
    public List<String> onTabComplete(final CommandSender sender, final Command command, final String label, final String[] arguments) {
        if (arguments.length == 1) {
            final List<String> names = new ArrayList<>();
            for (final Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                names.add(onlinePlayer.getName());
            }
            return names;
        }
        return Collections.emptyList();
    }
}
