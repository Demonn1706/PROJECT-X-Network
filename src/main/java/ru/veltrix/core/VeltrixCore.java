package ru.veltrix.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class VeltrixCore extends JavaPlugin implements Listener {

    private EconomyManager economy;
    private GameplayManager gameplay;
    private ClaimManager claims;
    private ClanManager clans;
    private ShopManager shop;

    public EconomyManager getEconomyManager() { return economy; }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input == null ? "" : input);
    }

    private String message(String key, String... replacements) {
        String prefix = getConfig().getString("settings.prefix", "&8[&5VELTRIX&8] &r");
        String body = getConfig().getString("messages." + key, "&cMessage not configured: " + key);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            body = body.replace(replacements[i], replacements[i + 1]);
        }
        return color(prefix + body);
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        economy = new EconomyManager(this);
        gameplay = new GameplayManager(this);
        claims = new ClaimManager(this);
        clans = new ClanManager(this);
        shop = new ShopManager(this);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("VeltrixCore enabled. VELTRIX Survival core is ready.");
    }

    @Override
    public void onDisable() {
        getLogger().info("VeltrixCore disabled.");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        economy.ensureAccount(event.getPlayer());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        switch (command.getName().toLowerCase()) {
            case "veltrix" -> {
                if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
                    sender.sendMessage(message("info", "%version%", getDescription().getVersion()));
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
            case "money" -> {
                if (args.length == 0) {
                    if (!(sender instanceof Player player)) {
                        sender.sendMessage(message("player-only"));
                        return true;
                    }
                    economy.ensureAccount(player);
                    sender.sendMessage(message("money-self",
                            "%balance%", economy.format(economy.getBalance(player.getUniqueId()))));
                    return true;
                }
                if (args.length != 1 || !sender.hasPermission("veltrix.economy.view-others")) {
                    sender.sendMessage(message("no-permission"));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[0]);
                if (target == null) {
                    sender.sendMessage(message("player-not-found"));
                    return true;
                }
                economy.ensureAccount(target);
                sender.sendMessage(message("money-other",
                        "%player%", target.getName(),
                        "%balance%", economy.format(economy.getBalance(target.getUniqueId()))));
                return true;
            }
            case "pay" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(message("player-only"));
                    return true;
                }
                if (args.length != 2) {
                    player.sendMessage(message("pay-usage"));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[0]);
                if (target == null) {
                    player.sendMessage(message("player-not-found"));
                    return true;
                }
                BigDecimal amount = parseAmount(args[1]);
                if (amount == null) {
                    player.sendMessage(message("invalid-amount"));
                    return true;
                }
                if (player.getUniqueId().equals(target.getUniqueId())) {
                    player.sendMessage(message("pay-self"));
                    return true;
                }
                economy.ensureAccount(player);
                economy.ensureAccount(target);
                if (!economy.transfer(player.getUniqueId(), target.getUniqueId(), amount)) {
                    player.sendMessage(message("not-enough-money"));
                    return true;
                }
                String formatted = economy.format(amount);
                player.sendMessage(message("pay-sent", "%amount%", formatted, "%player%", target.getName()));
                target.sendMessage(message("pay-received", "%amount%", formatted, "%player%", player.getName()));
                return true;
            }
            case "eco" -> {
                if (!sender.hasPermission("veltrix.economy.admin")) {
                    sender.sendMessage(message("no-permission"));
                    return true;
                }
                if (args.length != 3) {
                    sender.sendMessage(message("eco-usage"));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage(message("player-not-found"));
                    return true;
                }
                BigDecimal amount = parseAmount(args[2]);
                if (amount == null) {
                    sender.sendMessage(message("invalid-amount"));
                    return true;
                }
                economy.ensureAccount(target);
                switch (args[0].toLowerCase()) {
                    case "give" -> economy.deposit(target.getUniqueId(), amount);
                    case "take" -> {
                        if (!economy.withdraw(target.getUniqueId(), amount)) {
                            sender.sendMessage(message("not-enough-money"));
                            return true;
                        }
                    }
                    case "set" -> economy.setBalance(target.getUniqueId(), amount);
                    default -> {
                        sender.sendMessage(message("eco-usage"));
                        return true;
                    }
                }
                sender.sendMessage(message("eco-done", "%player%", target.getName(),
                        "%balance%", economy.format(economy.getBalance(target.getUniqueId()))));
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private BigDecimal parseAmount(String input) {
        try {
            BigDecimal amount = new BigDecimal(input).setScale(2, RoundingMode.UNNECESSARY);
            return amount.signum() > 0 ? amount : null;
        } catch (NumberFormatException | ArithmeticException exception) {
            return null;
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
