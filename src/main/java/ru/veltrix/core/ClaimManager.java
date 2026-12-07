package ru.veltrix.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class ClaimManager implements Listener, CommandExecutor {
    private final VeltrixCore plugin;
    private final File file;
    private final YamlConfiguration data;
    private static final int MAX_CHUNKS = 5;

    public ClaimManager(VeltrixCore plugin) {
        this.plugin = plugin;
        file = new File(plugin.getDataFolder(), "claims.yml");
        data = YamlConfiguration.loadConfiguration(file);
        for (String cmd : List.of("claim", "unclaim", "claiminfo", "trust", "untrust")) {
            if (plugin.getCommand(cmd) != null) plugin.getCommand(cmd).setExecutor(this);
        }
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    private String color(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
    private void msg(CommandSender s, String m) { s.sendMessage(color("&8[&5VELTRIX&8] &r" + m)); }
    private String chunkKey(Location l) { return l.getWorld().getName() + ":" + l.getChunk().getX() + ":" + l.getChunk().getZ(); }
    private String owner(String key) { return data.getString("claims." + key + ".owner"); }
    private boolean trusted(String key, UUID id) {
        return data.getStringList("claims." + key + ".trusted").contains(id.toString());
    }
    private boolean canBuild(String key, UUID id) {
        String owner = owner(key);
        return owner == null || owner.equals(id.toString()) || trusted(key, id) || id.equals(plugin.getServer().getOfflinePlayer(owner).getUniqueId()) && false;
    }
    private void save() {
        try { plugin.getDataFolder().mkdirs(); data.save(file); }
        catch (IOException e) { plugin.getLogger().severe("Could not save claims: " + e.getMessage()); }
    }
    private int count(UUID id) {
        int n = 0;
        var section = data.getConfigurationSection("claims");
        if (section == null) return 0;
        for (String key : section.getKeys(false)) if (id.toString().equals(owner(key))) n++;
        return n;
    }
    private boolean protect(Player p, Location loc) {
        String key = chunkKey(loc);
        String owner = owner(key);
        if (owner == null || canBuild(key, p.getUniqueId())) return false;
        msg(p, "&cЭта территория принадлежит другому игроку.");
        return true;
    }

    @Override public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) { msg(sender, "&cКоманда доступна только игроку."); return true; }
        String name = cmd.getName().toLowerCase(Locale.ROOT);
        String key = chunkKey(p.getLocation());
        switch (name) {
            case "claim" -> {
                if (owner(key) != null) { msg(p, "&cЭтот чанк уже занят."); return true; }
                if (count(p.getUniqueId()) >= MAX_CHUNKS) { msg(p, "&cЛимит: " + MAX_CHUNKS + " чанков. Больше можно будет получить позже."); return true; }
                data.set("claims." + key + ".owner", p.getUniqueId().toString());
                data.set("claims." + key + ".ownerName", p.getName());
                data.set("claims." + key + ".trusted", new ArrayList<String>());
                save(); msg(p, "&aЧанк защищён! &7Координаты чанка: " + p.getLocation().getChunk().getX() + ", " + p.getLocation().getChunk().getZ());
            }
            case "unclaim" -> {
                if (!p.getUniqueId().toString().equals(owner(key)) && !p.hasPermission("veltrix.claims.admin")) { msg(p, "&cТы не владелец этого чанка."); return true; }
                if (owner(key) == null) { msg(p, "&cЭтот чанк не занят."); return true; }
                data.set("claims." + key, null); save(); msg(p, "&aЗащита чанка снята.");
            }
            case "claiminfo" -> {
                String own = owner(key);
                if (own == null) { msg(p, "&7Этот чанк свободен."); return true; }
                String ownerName = data.getString("claims." + key + ".ownerName", "неизвестно");
                msg(p, "&7Владелец: &f" + ownerName + " &8| &7Доверенных: &f" + data.getStringList("claims." + key + ".trusted").size());
            }
            case "trust", "untrust" -> {
                if (!p.getUniqueId().toString().equals(owner(key))) { msg(p, "&cУправлять доступом может только владелец чанка."); return true; }
                if (args.length != 1) { msg(p, "&eИспользование: /" + name + " <игрок>"); return true; }
                Player target = Bukkit.getPlayerExact(args[0]);
                if (target == null) { msg(p, "&cИгрок должен быть онлайн."); return true; }
                if (target.equals(p)) { msg(p, "&cНельзя добавить самого себя."); return true; }
                List<String> list = new ArrayList<>(data.getStringList("claims." + key + ".trusted"));
                if (name.equals("trust")) {
                    if (!list.contains(target.getUniqueId().toString())) list.add(target.getUniqueId().toString());
                    msg(p, "&aИгроку &f" + target.getName() + " &aвыдан доступ.");
                    msg(target, "&aТебе выдали доступ к территории игрока &f" + p.getName());
                } else {
                    list.remove(target.getUniqueId().toString());
                    msg(p, "&aДоступ игрока &f" + target.getName() + " &aотозван.");
                }
                data.set("claims." + key + ".trusted", list); save();
            }
        }
        return true;
    }

    @EventHandler public void onBreak(BlockBreakEvent e) { if (protect(e.getPlayer(), e.getBlock().getLocation())) e.setCancelled(true); }
    @EventHandler public void onPlace(BlockPlaceEvent e) { if (protect(e.getPlayer(), e.getBlock().getLocation())) e.setCancelled(true); }
    @EventHandler public void onInteract(PlayerInteractEvent e) {
        if (e.getClickedBlock() != null && protect(e.getPlayer(), e.getClickedBlock().getLocation())) e.setCancelled(true);
    }
    @EventHandler public void onBucketEmpty(PlayerBucketEmptyEvent e) { if (protect(e.getPlayer(), e.getBlock().getRelative(e.getBlockFace()).getLocation())) e.setCancelled(true); }
    @EventHandler public void onBucketFill(PlayerBucketFillEvent e) { if (protect(e.getPlayer(), e.getBlock().getLocation())) e.setCancelled(true); }
}
