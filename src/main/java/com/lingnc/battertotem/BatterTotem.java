package com.lingnc.battertotem;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class BatterTotem extends JavaPlugin implements CommandExecutor {
    private boolean featureEnabled;
    private boolean allowInnerInventory;
    private boolean priorityHotbar;
    private boolean playSound;
    private boolean playParticles;
    private boolean applyPotionEffects;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadSettings();
        getServer().getPluginManager().registerEvents(new TotemListener(this), this);

        if (getCommand("battertotem") != null) {
            getCommand("battertotem").setExecutor(this);
        }
    }

    public void reloadSettings() {
        reloadConfig();
        featureEnabled = getConfig().getBoolean("enabled", true);
        allowInnerInventory = getConfig().getBoolean("settings.allow-inner-inventory", true);
        priorityHotbar = getConfig().getBoolean("settings.priority-hotbar", true);
        playSound = getConfig().getBoolean("effects.play-sound", true);
        playParticles = getConfig().getBoolean("effects.play-particles", true);
        applyPotionEffects = getConfig().getBoolean("effects.apply-potion-effects", true);
    }

    public boolean isFeatureEnabled() {
        return featureEnabled;
    }

    public boolean isAllowInnerInventory() {
        return allowInnerInventory;
    }

    public boolean isPriorityHotbar() {
        return priorityHotbar;
    }

    public boolean shouldPlaySound() {
        return playSound;
    }

    public boolean shouldPlayParticles() {
        return playParticles;
    }

    public boolean shouldApplyPotionEffects() {
        return applyPotionEffects;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("battertotem.admin")) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to do that.");
                return true;
            }
            reloadSettings();
            sender.sendMessage(ChatColor.GREEN + "BatterTotem configuration reloaded.");
            return true;
        }

        sender.sendMessage(ChatColor.YELLOW + "BatterTotem v" + getDescription().getVersion());
        sender.sendMessage(ChatColor.YELLOW + "/battertotem reload - reload configuration");
        return true;
    }
}
