package ru.veltrix.core;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class VeltrixCore extends JavaPlugin {

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input == null ? "" : input);
    }

    private String message(String key) {
        String prefix = getConfig().getString("settings.prefix", "&8[&5VELTRIX&8] &r");
        String body = getConfig().getString("messages." + key, "&cMessage not configured: " + key);
        return color(prefix + body);
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("VeltrixCore enabled. VELTRIX Survival core is ready.");
    }

    @Override
    public void onDisable() {
        getLogger().info("VeltrixCore disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        switch (command.getName().toLowerCase()) {
            case "veltrix" -> {
                if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
                    String info = getConfig().getString("messages.info", "&7VeltrixCore %version%");
                    sender.sendMessage(color(getConfig().getString("settings.prefix", "") +
                            info.replace("%version%", getDescription().getVersion())));
                    return true;
                }
                if (args[0].equalsIgnoreCase("reload")) {
                    if (!sender.hasPermission("veltrix.admin")) {
                        sender.sendMessage(message("no-permission"));
                        return true;
                    }
                    reloadConfig();
                    sender.sendMessage(message("reloaded"));
                    return true;
                }
                sender.sendMessage(message("usage"));
                return true;
            }
            case "setspawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(message("player-only"));
                    return true;
                }
                if (!player.hasPermission("veltrix.admin")) {
                    player.sendMessage(message("no-permission"));
                    return true;
                }
                saveSpawn(player.getLocation());
                player.sendMessage(message("spawn-set"));
                return true;
            }
            case "spawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(message("player-only"));
                    return true;
                }
                if (!player.hasPermission("veltrix.spawn")) {
                    player.sendMessage(message("no-permission"));
                    return true;
                }
                Location spawn = loadSpawn();
                if (spawn == null) {
                    player.sendMessage(message("spawn-not-set"));
                    return true;
                }
                if (spawn.getWorld() == null) {
                    player.sendMessage(message("spawn-world-missing"));
                    return true;
                }
                player.teleport(spawn);
                player.sendMessage(message("teleported"));
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private void saveSpawn(Location location) {
        getConfig().set("settings.spawn.world", location.getWorld().getName());
        getConfig().set("settings.spawn.x", location.getX());
        getConfig().set("settings.spawn.y", location.getY());
        getConfig().set("settings.spawn.z", location.getZ());
        getConfig().set("settings.spawn.yaw", location.getYaw());
        getConfig().set("settings.spawn.pitch", location.getPitch());
        saveConfig();
    }

    private Location loadSpawn() {
        String worldName = getConfig().getString("settings.spawn.world", "");
        if (worldName == null || worldName.isBlank()) {
            return null;
        }
        World world = getServer().getWorld(worldName);
        if (world == null) {
            return new Location(null, 0, 0, 0);
        }
        return new Location(
                world,
                getConfig().getDouble("settings.spawn.x"),
                getConfig().getDouble("settings.spawn.y"),
                getConfig().getDouble("settings.spawn.z"),
                (float) getConfig().getDouble("settings.spawn.yaw"),
                (float) getConfig().getDouble("settings.spawn.pitch")
        );
    }
}
