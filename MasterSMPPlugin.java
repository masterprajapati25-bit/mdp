package com.starlorh.mastersmp;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class MasterSMPPlugin extends JavaPlugin {
    private boolean started;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        started = getConfig().getBoolean("smp-started", false);
        getLogger().info("MasterSMP enabled. Started: " + started);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("smpstart")) return false;
        if (!sender.hasPermission("mastersmp.admin")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission.");
            return true;
        }
        if (started) {
            sender.sendMessage(ChatColor.RED + "The SMP has already started.");
            return true;
        }
        started = true;
        getConfig().set("smp-started", true);
        saveConfig();
        sender.sendMessage(ChatColor.GREEN + "The SMP has started!");
        getServer().broadcastMessage(ChatColor.GREEN + "The SMP has officially started!");
        return true;
    }
}
