package ru.veltrix.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public final class ExtrasManager implements CommandExecutor, Listener {
    private final VeltrixCore plugin;
    private final File file;
    private final YamlConfiguration data;
    private final Random random = new Random();

    private static final Map<String, String> RANKS = Map.of(
            "default", "&7Игрок", "vip", "&aVIP", "mvp", "&bMVP", "legend", "&dLEGEND"
    );

    public ExtrasManager(VeltrixCore plugin) {
        this.plugin = plugin;
        file = new File(plugin.getDataFolder(), "extras.yml");
        data = YamlConfiguration.loadConfiguration(file);
        for (String command : List.of("ah", "auction", "crate", "rank", "pvp")) {
            if (plugin.getCommand(command) != null) plugin.getCommand(command).setExecutor(this);
        }
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        for (Player player : Bukkit.getOnlinePlayers()) applyRank(player);
    }

    private String c(String text) { return ChatColor.translateAlternateColorCodes('&', text); }
    private void msg(CommandSender sender, String text) { sender.sendMessage(c("&8[&5VELTRIX&8] &r" + text)); }
    private void save() {
        try { plugin.getDataFolder().mkdirs(); data.save(file); }
        catch (IOException ex) { plugin.getLogger().severe("Could not save extras.yml: " + ex.getMessage()); }
    }
    private String id(UUID uuid) { return uuid.toString(); }
    private BigDecimal amount(String raw) {
        try {
            BigDecimal value = new BigDecimal(raw).setScale(2, RoundingMode.UNNECESSARY);
            return value.signum() > 0 ? value : null;
        } catch (NumberFormatException | ArithmeticException ex) { return null; }
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return switch (command.getName().toLowerCase(Locale.ROOT)) {
            case "ah", "auction" -> auction(sender, args);
            case "crate" -> crate(sender, args);
            case "rank" -> rank(sender, args);
            case "pvp" -> pvp(sender, args);
            default -> false;
        };
    }

    private boolean auction(CommandSender sender, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            var section = data.getConfigurationSection("auction");
            msg(sender, "&dАукцион VELTRIX &8— &7активные лоты:");
            if (section == null || section.getKeys(false).isEmpty()) { msg(sender, "&7Пока нет активных лотов."); return true; }
            int shown = 0;
            for (String lot : section.getKeys(false)) {
                if (shown++ >= 10) break;
                ItemStack item = data.getItemStack("auction." + lot + ".item");
                String seller = data.getString("auction." + lot + ".sellerName", "неизвестно");
                String price = data.getString("auction." + lot + ".price", "0.00");
                msg(sender, "&e#" + lot + " &f" + (item == null ? "Предмет" : item.getAmount() + "x " + item.getType().name())
                        + " &7— &6" + price + " ⛃ &8(продавец: " + seller + ")");
            }
            msg(sender, "&7Продать: &f/ah sell <цена> &8| &7Купить: &f/ah buy <id>");
            return true;
        }
        if (!(sender instanceof Player player)) { msg(sender, "&cКоманда доступна только игроку."); return true; }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "sell" -> {
                if (args.length != 2) { msg(player, "&eИспользование: /ah sell <цена>"); return true; }
                ItemStack hand = player.getInventory().getItemInMainHand();
                if (hand.getType().isAir()) { msg(player, "&cВозьми предмет в основную руку."); return true; }
                BigDecimal price = amount(args[1]);
                if (price == null || price.compareTo(new BigDecimal("1000000000.00")) > 0) { msg(player, "&cЦена должна быть положительной (до 1 000 000 000)."); return true; }
                int next = data.getInt("auction-next-id", 1);
                String path = "auction." + next;
                data.set(path + ".seller", id(player.getUniqueId()));
                data.set(path + ".sellerName", player.getName());
                data.set(path + ".price", price.toPlainString());
                data.set(path + ".item", hand.clone());
                data.set("auction-next-id", next + 1);
                player.getInventory().setItemInMainHand(null);
                save();
                msg(player, "&aЛот &f#" + next + " &aвыставлен за &e" + price.toPlainString() + " ⛃&a.");
            }
            case "buy" -> {
                if (args.length != 2) { msg(player, "&eИспользование: /ah buy <id>"); return true; }
                String path = "auction." + args[1];
                if (!data.contains(path)) { msg(player, "&cЛот не найден или уже продан."); return true; }
                String sellerId = data.getString(path + ".seller", "");
                if (sellerId.equals(id(player.getUniqueId()))) { msg(player, "&cНельзя купить собственный лот."); return true; }
                ItemStack item = data.getItemStack(path + ".item");
                if (item == null || item.getType().isAir()) { data.set(path, null); save(); msg(player, "&cЛот повреждён и удалён."); return true; }
                if (player.getInventory().firstEmpty() == -1) { msg(player, "&cОсвободи слот инвентаря."); return true; }
                BigDecimal price = amount(data.getString(path + ".price", ""));
                if (price == null || !plugin.getEconomyManager().withdraw(player.getUniqueId(), price)) { msg(player, "&cНедостаточно средств."); return true; }
                Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item.clone());
                if (!leftovers.isEmpty()) {
                    plugin.getEconomyManager().deposit(player.getUniqueId(), price);
                    msg(player, "&cНе удалось поместить предмет в инвентарь. Деньги возвращены."); return true;
                }
                try {
                    plugin.getEconomyManager().deposit(UUID.fromString(sellerId), price);
                } catch (IllegalArgumentException ex) {
                    plugin.getEconomyManager().deposit(player.getUniqueId(), price);
                    player.getInventory().removeItem(item);
                    msg(player, "&cНе удалось определить продавца. Покупка отменена."); return true;
                }
                String sellerName = data.getString(path + ".sellerName", "продавец");
                data.set(path, null); save();
                msg(player, "&aТы купил &f" + item.getAmount() + "x " + item.getType().name() + " &aза &e" + price + " ⛃&a.");
                Player seller = Bukkit.getPlayer(UUID.fromString(sellerId));
                if (seller != null) msg(seller, "&aТвой лот #" + args[1] + " куплен игроком &f" + player.getName() + "&a. Получено: &e" + price + " ⛃");
            }
            case "cancel" -> {
                if (args.length != 2) { msg(player, "&eИспользование: /ah cancel <id>"); return true; }
                String path = "auction." + args[1];
                if (!data.contains(path)) { msg(player, "&cЛот не найден."); return true; }
                if (!id(player.getUniqueId()).equals(data.getString(path + ".seller"))
                        && !player.hasPermission("veltrix.auction.admin")) { msg(player, "&cЭто не твой лот."); return true; }
                ItemStack item = data.getItemStack(path + ".item");
                if (item == null) { msg(player, "&cПредмет лота не найден."); return true; }
                Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item);
                leftovers.values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
                data.set(path, null); save(); msg(player, "&aЛот снят с продажи, предмет возвращён.");
            }
            default -> msg(player, "&7Команды: &f/ah &8| &f/ah sell <цена> &8| &f/ah buy <id> &8| &f/ah cancel <id>");
        }
        return true;
    }

    private boolean crate(CommandSender sender, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("key")) {
            if (!(sender instanceof Player p)) { msg(sender, "&cКоманда доступна только игроку."); return true; }
            msg(p, "&dТвои ключи: &f" + data.getInt("keys." + id(p.getUniqueId()), 0));
            msg(p, "&7Открыть кейс: &f/crate open");
            return true;
        }
        if (args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("veltrix.crate.admin")) { msg(sender, "&cНедостаточно прав."); return true; }
            if (args.length < 2 || args.length > 3) { msg(sender, "&e/crate give <игрок> [количество]"); return true; }
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) { msg(sender, "&cИгрок должен быть онлайн."); return true; }
            int count = 1;
            try { if (args.length == 3) count = Integer.parseInt(args[2]); } catch (NumberFormatException ex) { count = -1; }
            if (count < 1 || count > 64) { msg(sender, "&cКоличество: от 1 до 64."); return true; }
            String key = "keys." + id(target.getUniqueId());
            data.set(key, data.getInt(key) + count); save();
            msg(sender, "&aВыдано ключей: " + count + " игроку " + target.getName());
            msg(target, "&dТы получил ключей кейса: &f" + count);
            return true;
        }
        if (args[0].equalsIgnoreCase("open")) {
            if (!(sender instanceof Player p)) { msg(sender, "&cКоманда доступна только игроку."); return true; }
            String key = "keys." + id(p.getUniqueId());
            int count = data.getInt(key);
            if (count < 1) { msg(p, "&cУ тебя нет ключей. Получить: /crate key"); return true; }
            Material[] rewards = {Material.IRON_INGOT, Material.GOLD_INGOT, Material.DIAMOND, Material.GOLDEN_APPLE, Material.EXPERIENCE_BOTTLE};
            int roll = random.nextInt(100);
            Material reward = roll < 40 ? rewards[0] : roll < 65 ? rewards[1] : roll < 85 ? rewards[2] : roll < 95 ? rewards[3] : rewards[4];
            int quantity = reward == Material.IRON_INGOT ? 16 : reward == Material.GOLD_INGOT ? 8 : reward == Material.DIAMOND ? 3 : reward == Material.GOLDEN_APPLE ? 2 : 12;
            ItemStack prize = new ItemStack(reward, quantity);
            if (p.getInventory().firstEmpty() == -1) { msg(p, "&cОсвободи слот инвентаря перед открытием кейса."); return true; }
            data.set(key, count - 1); save();
            Map<Integer, ItemStack> leftovers = p.getInventory().addItem(prize);
            if (!leftovers.isEmpty()) {
                data.set(key, count); save(); msg(p, "&cИнвентарь заполнен. Ключ возвращён."); return true;
            }
            msg(p, "&dКейс открыт! Выпало: &f" + quantity + "x " + reward.name() + "&d.");
            return true;
        }
        msg(sender, "&7Команды: &f/crate key &8| &f/crate open &8| &f/crate give <игрок> [кол-во]");
        return true;
    }

    private boolean rank(CommandSender sender, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            msg(sender, "&dРанги VELTRIX: &7Игрок, &aVIP, &bMVP, &dLEGEND");
            if (sender instanceof Player p) msg(p, "&7Твой ранг: " + c(RANKS.getOrDefault(data.getString("ranks." + id(p.getUniqueId()), "default"), "&7Игрок")));
            msg(sender, "&8Назначение ранга выполняет администрация: /rank set <игрок> <ранг>");
            return true;
        }
        if (args[0].equalsIgnoreCase("set")) {
            if (!sender.hasPermission("veltrix.rank.admin")) { msg(sender, "&cНедостаточно прав."); return true; }
            if (args.length != 3) { msg(sender, "&e/rank set <игрок> <default|vip|mvp|legend>"); return true; }
            String rank = args[2].toLowerCase(Locale.ROOT);
            if (!RANKS.containsKey(rank)) { msg(sender, "&cНеизвестный ранг."); return true; }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            data.set("ranks." + id(target.getUniqueId()), rank); save();
            if (target.isOnline() && target.getPlayer() != null) applyRank(target.getPlayer());
            msg(sender, "&aРанг игрока &f" + args[1] + " &aизменён на " + c(RANKS.get(rank)) + "&a.");
            return true;
        }
        msg(sender, "&7Команды: &f/rank &8| &f/rank list &8| &f/rank set <игрок> <ранг>");
        return true;
    }

    private boolean pvp(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) { msg(sender, "&cКоманда доступна только игроку."); return true; }
        if (args.length > 1) { msg(p, "&eИспользование: /pvp [on|off]"); return true; }
        String path = "pvp." + id(p.getUniqueId());
        boolean enabled = data.getBoolean(path, true);
        if (args.length == 1) {
            if (!args[0].equalsIgnoreCase("on") && !args[0].equalsIgnoreCase("off")) { msg(p, "&eИспользование: /pvp [on|off]"); return true; }
            enabled = args[0].equalsIgnoreCase("on");
        } else enabled = !enabled;
        data.set(path, enabled); save();
        msg(p, "&7PvP для тебя: " + (enabled ? "&aвключено" : "&cвыключено") + "&7. Урон между игроками блокируется, если PvP выключено хотя бы у одного.");
        return true;
    }

    private boolean pvpEnabled(Player player) { return data.getBoolean("pvp." + id(player.getUniqueId()), true); }

    @EventHandler public void onPlayerJoin(PlayerJoinEvent event) { applyRank(event.getPlayer()); }
    private void applyRank(Player player) {
        String rank = data.getString("ranks." + id(player.getUniqueId()), "default");
        player.setPlayerListName(c(RANKS.getOrDefault(rank, "&7Игрок")) + " &8| &f" + player.getName());
    }

    private Player resolvePlayerAttacker(org.bukkit.entity.Entity damager) {
        if (damager instanceof Player player) return player;
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player player) return player;
        return null;
    }

    @EventHandler public void onPlayerDamage(EntityDamageByEntityEvent event) {
        Player attacker = resolvePlayerAttacker(event.getDamager());
        Player victim = event.getEntity() instanceof Player player ? player : null;
        if (attacker != null && victim != null && (!pvpEnabled(attacker) || !pvpEnabled(victim))) {
            event.setCancelled(true);
        }
    }
}
