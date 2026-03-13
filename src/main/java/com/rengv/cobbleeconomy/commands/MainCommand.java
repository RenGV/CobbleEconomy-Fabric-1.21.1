package com.rengv.cobbleeconomy.commands;

import com.rengv.cobbleeconomy.CobbleEconomy;
import com.rengv.cobbleeconomy.Utils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class MainCommand implements CommandExecutor {

    private final CobbleEconomy plugin;

    public MainCommand(CobbleEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Utils.format("&6=== &8&lCobble&4&lEconomy&r &6==="));
            sender.sendMessage(Utils.format("&e/cobbleeconomy reload &7- Reload configuration"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload":
                if(sender.hasPermission("cobbleeconomy.reload")){
                    reloadConfig();
                    sender.sendMessage(Utils.format("&aCobbleEconomy reloaded!"));
                } else {
                    sender.sendMessage(Utils.format("&aYou don't have permission for this command!"));
                }
                break;
            default:
                sender.sendMessage(Utils.format("&cThat command does not exist"));
                break;
        }
        return true;
    }

    private void reloadConfig() {
        plugin.reloadConfig();
    }
}
