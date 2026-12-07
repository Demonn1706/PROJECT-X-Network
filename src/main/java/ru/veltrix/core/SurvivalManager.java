package ru.veltrix.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public final class SurvivalManager implements Listener, CommandExecutor {
    private static final String PREFIX = "&8[&5VELTRIX&8] &r";
    private final VeltrixCore plugin;
    private final File questFile;
    private final File arenaFile;
    private final File moderationFile;
    private final YamlConfiguration quests;
    private final YamlConfiguration arenas;
    private final YamlConfiguration moderation;
    private final Set<UUID> frozen = new HashSet<>();

    public SurvivalManager(VeltrixCore plugin) {
        this.plugin = plugin;
        questFile = new File(plugin.getDataFolder(), "quests.yml");
        arenaFile = new File(plugin.getDataFolder(), "arenas.yml");
        moderationFile = new File(plugin.getDataFolder(), "moderation.yml");
        quests = YamlConfiguration.loadConfiguration(questFile);
        arenas = YamlConfiguration.loadConfiguration(arenaFile);
        moderation = YamlConfiguration.loadConfiguration(moderationFile);
        for (String name : List.of("quest", "arena", "report", "warn", "freeze", "unfreeze", "staffchat")) {
            if (plugin.getCommand(name) != null) plugin.getCommand(name).setExecutor(this);
        }
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> save(quests, questFile), 1200L, 1200L);
    }

    public void flush() {
        save(quests, questFile);
        save(arenas, arenaFile);
        save(moderation, moderationFile);
    }

    private String c(String value) { return ChatColor.translateAlternateColorCodes('&', value); }
    private void msg(CommandSender sender, String value) { sender.sendMessage(c(PREFIX + value)); }
    private String id(UUID uuid) { return uuid.toString(); }

    private void save(YamlConfiguration config, File file) {
        try {
            plugin.getDataFolder().mkdirs();
            config.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Could not save " + file.getName() + ": " + ex.getMessage());
        }
    }

    private void log(String type, String actor, String target, String reason) {
        long stamp = System.currentTimeMillis();
        String path = "logs." + stamp;
        moderation.set(path + ".type", type);
        moderation.set(path + ".actor", actor);
        moderation.set(path + ".target", target);
        moderation.set(path + ".reason", reason);
        moderation.set(path + ".time", Instant.ofEpochMilli(stamp).toString());
        save(moderation, moderationFile);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return switch (command.getName().toLowerCase(Locale.ROOT)) {
            case "quest" -> quest(sender, args);
            case "arena" -> arena(sender, args);
            case "report" -> report(sender, args);
            case "warn" -> warn(sender, args);
            case "freeze" -> freeze(sender, args, true);
            case "unfreeze" -> freeze(sender, args, false);
            case "staffchat" -> staffChat(sender, args);
            default -> false;
        };
    }

    private boolean quest(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) { msg(sender, "&cКоманда доступна только игроку."); return true; }
        msg(player, "&dЕжедневные задания VELTRIX:");
        questLine(player, "miner", "Шахтёр", "Добудь 64 блока камня", 64, 250);
        questLine(player, "hunter", "Охотник", "Убей 10 зомби", 10, 350);
        if (args.length == 0 || args[0].equalsIgnoreCase("list") || args[0].equalsIgnoreCase("progress")) {
            msg(player, "&7Забрать награду: &f/quest claim <miner|hunter>");
            return true;
        }
        if (args[0].equalsIgnoreCase("claim")) {
            if (args.length != 2) { msg(player, "&e/quest claim <miner|hunter>"); return true; }
            String quest = args[1].toLowerCase(Locale.ROOT);
            int target = quest.equals("miner") ? 64 : quest.equals("hunter") ? 10 : -1;
            BigDecimal reward = quest.equals("miner") ? new BigDecimal("250.00") : quest.equals("hunter") ? new BigDecimal("350.00") : BigDecimal.ZERO;
            if (target < 0) { msg(player, "&cНеизвестное задание."); return true; }
            String base = "players." + id(player.getUniqueId()) + "." + quest;
            if (quests.getBoolean(base + ".claimed")) { msg(player, "&cНаграда за это задание уже получена."); return true; }
            if (quests.getInt(base + ".progress") < target) { msg(player, "&cЗадание ещё не выполнено."); return true; }
            quests.set(base + ".claimed", true);
            save(quests, questFile);
            plugin.getEconomyManager().deposit(player.getUniqueId(), reward);
            msg(player, "&aНаграда получена: &e" + plugin.getEconomyManager().format(reward) + " ⛃&a.");
            return true;
        }
        msg(player, "&7Использование: &f/quest [list|progress|claim <id>]");
        return true;
    }

    private void questLine(Player player, String id, String title, String description, int target, int reward) {
        String base = "players." + id(player.getUniqueId()) + "." + id;
        int progress = Math.min(target, quests.getInt(base + ".progress"));
        boolean claimed = quests.getBoolean(base + ".claimed");
        msg(player, "&f" + title + " &8— &7" + description + "&8: &e" + progress + "/" + target
                + (claimed ? " &a[получено]" : progress >= target ? " &a[готово]" : "")
                + " &8| &6Награда: " + reward + " ⛃");
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != org.bukkit.Material.STONE) return;
        Player player = event.getPlayer();
        String path = "players." + id(player.getUniqueId()) + ".miner.progress";
        if (!quests.getBoolean("players." + id(player.getUniqueId()) + ".miner.claimed")) {
            quests.set(path, Math.min(64, quests.getInt(path) + 1));
        }
    }

    @EventHandler
    public void onMobKill(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null || event.getEntity().getType() != EntityType.ZOMBIE) return;
        String base = "players." + id(killer.getUniqueId()) + ".hunter";
        if (!quests.getBoolean(base + ".claimed")) {
            quests.set(base + ".progress", Math.min(10, quests.getInt(base + ".progress") + 1));
        }
    }

    private boolean arena(CommandSender sender, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            var section = arenas.getConfigurationSection("arenas");
            msg(sender, "&dАрены VELTRIX:");
            if (section == null || section.getKeys(false).isEmpty()) msg(sender, "&7Арены пока не настроены.");
            else for (String name : section.getKeys(false)) msg(sender, "&f" + name);
            if (sender.hasPermission("veltrix.arena.admin")) msg(sender, "&7Создать точку: &f/arena set <имя>");
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("set") || action.equals("remove")) {
            if (!sender.hasPermission("veltrix.arena.admin")) { msg(sender, "&cНедостаточно прав."); return true; }
            if (args.length != 2 || !args[1].matches("[a-zA-Z0-9_-]{2,20}")) { msg(sender, "&e/arena set <имя> | /arena remove <имя>"); return true; }
            String path = "arenas." + args[1].toLowerCase(Locale.ROOT);
            if (action.equals("remove")) {
                if (!arenas.contains(path)) msg(sender, "&cТакая арена не найдена.");
                else { arenas.set(path, null); save(arenas, arenaFile); msg(sender, "&aАрена удалена."); }
                return true;
            }
            if (!(sender instanceof Player player)) { msg(sender, "&cТочку арены может установить только игрок."); return true; }
            Location loc = player.getLocation();
            arenas.set(path + ".world", loc.getWorld().getName());
            arenas.set(path + ".x", loc.getX()); arenas.set(path + ".y", loc.getY()); arenas.set(path + ".z", loc.getZ());
            arenas.set(path + ".yaw", loc.getYaw()); arenas.set(path + ".pitch", loc.getPitch());
            save(arenas, arenaFile); msg(player, "&aТочка арены &f" + args[1] + " &aсохранена.");
            return true;
        }
        if (!(sender instanceof Player player)) { msg(sender, "&cКоманда доступна только игроку."); return true; }
        String path = "arenas." + args[0].toLowerCase(Locale.ROOT);
        String worldName = arenas.getString(path + ".world");
        if (worldName == null) { msg(player, "&cАрена не найдена. Список: /arena list"); return true; }
        World world = Bukkit.getWorld(worldName);
        if (world == null) { msg(player, "&cМир арены не загружен."); return true; }
        Location destination = new Location(world, arenas.getDouble(path + ".x"), arenas.getDouble(path + ".y"),
                arenas.getDouble(path + ".z"), (float) arenas.getDouble(path + ".yaw"), (float) arenas.getDouble(path + ".pitch"));
        player.teleport(destination);
        msg(player, "&aТы телепортирован на арену &f" + args[0] + "&a.");
        return true;
    }

    private boolean report(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) { msg(sender, "&cКоманда доступна только игроку."); return true; }
        if (args.length < 2) { msg(player, "&e/report <игрок> <причина>"); return true; }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) { msg(player, "&cИгрок должен быть онлайн."); return true; }
        if (target.equals(player)) { msg(player, "&cНельзя отправить жалобу на себя."); return true; }
        String reason = cleanReason(String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
        log("REPORT", player.getName(), target.getName(), reason);
        msg(player, "&aЖалоба на &f" + target.getName() + " &aпередана модерации.");
        for (Player staff : Bukkit.getOnlinePlayers()) if (staff.hasPermission("veltrix.moderation.notify")) {
            msg(staff, "&cЖалоба: &f" + player.getName() + " &7на &f" + target.getName() + "&7: " + reason);
        }
        return true;
    }

    private boolean warn(CommandSender sender, String[] args) {
        if (!sender.hasPermission("veltrix.moderation.warn")) { msg(sender, "&cНедостаточно прав."); return true; }
        if (args.length < 2) { msg(sender, "&e/warn <игрок> <причина>"); return true; }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) { msg(sender, "&cИгрок должен быть онлайн."); return true; }
        String reason = cleanReason(String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
        log("WARN", sender.getName(), target.getName(), reason);
        msg(sender, "&aПредупреждение выдано игроку &f" + target.getName() + "&a.");
        msg(target, "&cТебе выдано предупреждение администрацией. &7Причина: &f" + reason);
        return true;
    }

    private boolean freeze(CommandSender sender, String[] args, boolean freeze) {
        if (!sender.hasPermission("veltrix.moderation.freeze")) { msg(sender, "&cНедостаточно прав."); return true; }
        if (args.length != 1) { msg(sender, freeze ? "&e/freeze <игрок>" : "&e/unfreeze <игрок>"); return true; }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) { msg(sender, "&cИгрок должен быть онлайн."); return true; }
        if (freeze) frozen.add(target.getUniqueId()); else frozen.remove(target.getUniqueId());
        log(freeze ? "FREEZE" : "UNFREEZE", sender.getName(), target.getName(), "");
        msg(sender, freeze ? "&aИгрок заморожен." : "&aИгрок разморожен.");
        msg(target, freeze ? "&cТвоё передвижение временно ограничено модератором." : "&aОграничение передвижения снято.");
        return true;
    }

    @EventHandler
    public void onFrozenMove(PlayerMoveEvent event) {
        if (!frozen.contains(event.getPlayer().getUniqueId()) || event.getTo() == null) return;
        Location from = event.getFrom();
        Location to = event.getTo();
        if (from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ()) {
            Location fixed = from.clone();
            fixed.setYaw(to.getYaw()); fixed.setPitch(to.getPitch());
            event.setTo(fixed);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) { frozen.remove(event.getPlayer().getUniqueId()); }

    private boolean staffChat(CommandSender sender, String[] args) {
        if (!sender.hasPermission("veltrix.staffchat")) { msg(sender, "&cНедостаточно прав."); return true; }
        if (args.length == 0) { msg(sender, "&e/staffchat <сообщение>"); return true; }
        String text = cleanReason(String.join(" ", args));
        String line = c("&8[&cSTAFF&8] &f" + sender.getName() + "&8: &7" + text);
        for (Player player : Bukkit.getOnlinePlayers()) if (player.hasPermission("veltrix.staffchat")) player.sendMessage(line);
        if (!(sender instanceof Player)) sender.sendMessage(line);
        return true;
    }

    private String cleanReason(String input) {
        String clean = ChatColor.stripColor(input.replace('&', '§')).replaceAll("[\\r\\n]", " ").trim();
        if (clean.length() > 180) clean = clean.substring(0, 180);
        return clean.isBlank() ? "Причина не указана" : clean;
    }
}
