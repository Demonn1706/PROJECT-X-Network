package ru.veltrix.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class GameplayManager implements Listener, CommandExecutor {
    private static final int MAX_HOMES = 3;
    private final VeltrixCore plugin;
    private final File file;
    private final YamlConfiguration data;
    private final Map<UUID, UUID> teleportRequests = new HashMap<>();
    private final Map<UUID, Long> lastTeleport = new HashMap<>();
    private final Map<UUID, Long> lastDaily = new HashMap<>();
    private final Map<UUID, Location> lastLocations = new HashMap<>();

    public GameplayManager(VeltrixCore plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "gameplay.yml");
        this.data = YamlConfiguration.loadConfiguration(file);
        String[] commands = {"home","sethome","delhome","tpa","tpaccept","tpdeny","msg","r","kit","daily","menu","back","rules"};
        for (String name : commands) {
            if (plugin.getCommand(name) != null) plugin.getCommand(name).setExecutor(this);
        }
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    private String c(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
    private void send(CommandSender s, String m) { s.sendMessage(c("&8[&5VELTRIX&8] &r" + m)); }
    private void save() {
        try { plugin.getDataFolder().mkdirs(); data.save(file); }
        catch (IOException e) { plugin.getLogger().severe("Cannot save gameplay data: " + e.getMessage()); }
    }
    private Player player(CommandSender sender) {
        if (sender instanceof Player p) return p;
        send(sender, "&cЭта команда доступна только игроку."); return null;
    }
    private String key(Player p) { return p.getUniqueId().toString(); }
    private void saveLocation(String path, Location l) {
        data.set(path + ".world", l.getWorld().getName());
        data.set(path + ".x", l.getX()); data.set(path + ".y", l.getY()); data.set(path + ".z", l.getZ());
        data.set(path + ".yaw", l.getYaw()); data.set(path + ".pitch", l.getPitch());
    }
    private Location readLocation(String path) {
        String wn = data.getString(path + ".world");
        if (wn == null) return null;
        World w = Bukkit.getWorld(wn); if (w == null) return null;
        return new Location(w, data.getDouble(path + ".x"), data.getDouble(path + ".y"), data.getDouble(path + ".z"),
                (float)data.getDouble(path + ".yaw"), (float)data.getDouble(path + ".pitch"));
    }
    private void openMenu(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, c("&5&lVELTRIX &8| &fМеню"));
        put(inv, 10, Material.COMPASS, "&aСпавн", "&7Вернуться на точку спавна");
        put(inv, 11, Material.RED_BED, "&eДом", "&7Телепортация домой");
        put(inv, 12, Material.ENDER_PEARL, "&bТелепортация", "&7Запросить телепортацию: /tpa");
        put(inv, 13, Material.EMERALD, "&6Баланс", "&7Посмотреть деньги: /money");
        put(inv, 14, Material.CHEST, "&dНабор", "&7Стартовый набор: /kit starter");
        put(inv, 15, Material.GOLD_INGOT, "&6Ежедневная награда", "&7Получить: /daily");
        put(inv, 16, Material.BOOK, "&fПравила", "&7Основные правила сервера");
        put(inv, 17, Material.EMERALD_BLOCK, "&aМагазин", "&7Открыть /shop");
        p.openInventory(inv);
    }
    private void put(Inventory inv, int slot, Material material, String name, String lore) {
        ItemStack item = new ItemStack(material); ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(c(name)); meta.setLore(List.of(c(lore))); item.setItemMeta(meta); inv.setItem(slot, item);
    }
    @EventHandler public void onMenuClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p) || !e.getView().getTitle().equals(c("&5&lVELTRIX &8| &fМеню"))) return;
        e.setCancelled(true); if (e.getCurrentItem() == null) return;
        switch (e.getRawSlot()) {
            case 10 -> { p.closeInventory(); p.performCommand("spawn"); }
            case 11 -> { p.closeInventory(); p.performCommand("home"); }
            case 12 -> { p.closeInventory(); send(p, "&7Используй &f/tpa <игрок>"); }
            case 13 -> { p.closeInventory(); p.performCommand("money"); }
            case 14 -> { p.closeInventory(); p.performCommand("kit starter"); }
            case 15 -> { p.closeInventory(); p.performCommand("daily"); }
            case 16 -> { p.closeInventory(); p.performCommand("rules"); }
            case 17 -> { p.closeInventory(); p.performCommand("shop"); }
            default -> {}
        }
    }

    @Override public boolean onCommand(CommandSender sender, Command cmd, String label, String[] a) {
        String name = cmd.getName().toLowerCase(Locale.ROOT);
        Player p = player(sender); if (p == null) return true;
        switch (name) {
            case "menu" -> openMenu(p);
            case "rules" -> { send(p, "&dПравила VELTRIX:"); send(p, "&71. Запрещены читы, X-Ray и использование багов."); send(p, "&72. Запрещены оскорбления, спам и токсичное поведение."); send(p, "&73. Не мешай игре других игроков и уважай их постройки."); send(p, "&74. Запрещены дюпы, обман и вред серверу."); send(p, "&7Полный свод правил публикуется администрацией."); }
            case "sethome" -> {
                String home = a.length == 0 ? "home" : a[0].toLowerCase(Locale.ROOT);
                if (!home.matches("[a-z0-9_-]{1,16}")) { send(p, "&cИмя дома: 1–16 символов (латиница/цифры)."); return true; }
                String base = "homes." + key(p) + "." + home;
                if (!data.contains(base) && data.getConfigurationSection("homes." + key(p)) != null &&
                        data.getConfigurationSection("homes." + key(p)).getKeys(false).size() >= MAX_HOMES) {
                    send(p, "&cМожно создать максимум 3 дома."); return true;
                }
                saveLocation(base, p.getLocation()); save(); send(p, "&aДом &f" + home + " &aсохранён.");
            }
            case "home" -> {
                String home = a.length == 0 ? "home" : a[0].toLowerCase(Locale.ROOT);
                Location loc = readLocation("homes." + key(p) + "." + home);
                if (loc == null) { send(p, "&cДом не найден. Создай его: /sethome"); return true; }
                lastLocations.put(p.getUniqueId(), p.getLocation().clone());
                p.teleport(loc); send(p, "&aТы дома.");
            }
            case "delhome" -> {
                if (a.length != 1) { send(p, "&eИспользование: /delhome <имя>"); return true; }
                String path = "homes." + key(p) + "." + a[0].toLowerCase(Locale.ROOT);
                if (!data.contains(path)) send(p, "&cТакого дома нет.");
                else { data.set(path, null); save(); send(p, "&aДом удалён."); }
            }
            case "tpa" -> {
                if (a.length != 1) { send(p, "&eИспользование: /tpa <игрок>"); return true; }
                Player target = Bukkit.getPlayerExact(a[0]);
                if (target == null) { send(p, "&cИгрок не найден или не в сети."); return true; }
                if (target.equals(p)) { send(p, "&cНельзя отправить запрос самому себе."); return true; }
                teleportRequests.put(target.getUniqueId(), p.getUniqueId());
                send(p, "&aЗапрос отправлен игроку &f" + target.getName());
                send(target, "&f" + p.getName() + " &7хочет телепортироваться к тебе. &a/tpaccept &7или &c/tpdeny");
            }
            case "tpaccept", "tpdeny" -> {
                UUID requesterId = teleportRequests.remove(p.getUniqueId());
                if (requesterId == null) { send(p, "&cУ тебя нет активных запросов."); return true; }
                Player requester = Bukkit.getPlayer(requesterId);
                if (requester == null) { send(p, "&cИгрок уже вышел."); return true; }
                if (name.equals("tpdeny")) { send(p, "&aЗапрос отклонён."); send(requester, "&c" + p.getName() + " отклонил запрос."); }
                else {
                    long now = System.currentTimeMillis(), prev = lastTeleport.getOrDefault(requesterId, 0L);
                    if (now - prev < 5000) { send(p, "&cПодожди немного перед следующей телепортацией."); teleportRequests.put(p.getUniqueId(), requesterId); return true; }
                    lastLocations.put(requesterId, requester.getLocation().clone());
                    requester.teleport(p.getLocation()); lastTeleport.put(requesterId, now);
                    send(p, "&aИгрок телепортирован к тебе."); send(requester, "&aТы телепортирован к &f" + p.getName());
                }
            }
            case "msg" -> {
                if (a.length < 2) { send(p, "&eИспользование: /msg <игрок> <сообщение>"); return true; }
                Player target = Bukkit.getPlayerExact(a[0]);
                if (target == null) { send(p, "&cИгрок не найден."); return true; }
                String message = String.join(" ", Arrays.copyOfRange(a, 1, a.length));
                send(p, "&dТы &7-> &f" + target.getName() + "&8: &f" + message);
                send(target, "&d" + p.getName() + " &7-> &fты&8: &f" + message);
                data.set("reply." + target.getUniqueId(), p.getUniqueId().toString()); save();
            }
            case "r" -> {
                if (a.length == 0) { send(p, "&eИспользование: /r <сообщение>"); return true; }
                String id = data.getString("reply." + p.getUniqueId());
                Player target = id == null ? null : Bukkit.getPlayer(UUID.fromString(id));
                if (target == null) { send(p, "&cНекому отвечать."); return true; }
                String message = String.join(" ", a);
                send(p, "&dТы &7-> &f" + target.getName() + "&8: &f" + message);
                send(target, "&d" + p.getName() + " &7-> &fты&8: &f" + message);
                data.set("reply." + target.getUniqueId(), p.getUniqueId().toString()); save();
            }
            case "kit" -> {
                if (a.length != 1 || !a[0].equalsIgnoreCase("starter")) { send(p, "&eИспользование: /kit starter"); return true; }
                String path = "kits.starter." + key(p);
                if (data.getBoolean(path)) { send(p, "&cСтартовый набор уже получен."); return true; }
                int freeSlots = 0;
                for (ItemStack content : p.getInventory().getStorageContents()) if (content == null || content.getType().isAir()) freeSlots++;
                if (freeSlots < 6) { send(p, "&cОсвободи минимум 6 слотов инвентаря."); return true; }
                Map<Integer, ItemStack> items = new HashMap<>();
                items.put(0, new ItemStack(Material.STONE_SWORD)); items.put(1, new ItemStack(Material.STONE_PICKAXE));
                items.put(2, new ItemStack(Material.STONE_AXE)); items.put(3, new ItemStack(Material.STONE_SHOVEL));
                items.put(4, new ItemStack(Material.BREAD, 16)); items.put(5, new ItemStack(Material.TORCH, 32));
                items.values().forEach(item -> p.getInventory().addItem(item));
                data.set(path, true); save(); send(p, "&aСтартовый набор получен!");
            }
            case "daily" -> {
                long now = System.currentTimeMillis(), last = data.getLong("daily." + key(p));
                long wait = 86_400_000L - (now - last);
                if (wait > 0) { send(p, "&cНаграда будет доступна через &f" + (wait / 3_600_000) + " ч. " + ((wait / 60_000) % 60) + " мин."); return true; }
                plugin.getEconomyManager().deposit(p.getUniqueId(), new java.math.BigDecimal("250.00"));
                data.set("daily." + key(p), now); save(); send(p, "&aЕжедневная награда: &e250 ⛃");
            }
            case "back" -> {
                Location loc = lastLocations.remove(p.getUniqueId());
                if (loc == null || loc.getWorld() == null) { send(p, "&cНет сохранённой предыдущей позиции."); return true; }
                p.teleport(loc); send(p, "&aТы вернулся на предыдущую позицию.");
            }
            default -> { return false; }
        }
        return true;
    }
}
