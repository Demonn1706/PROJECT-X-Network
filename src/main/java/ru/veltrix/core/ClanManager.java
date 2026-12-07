package ru.veltrix.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class ClanManager implements CommandExecutor {
    private final File file;
    private final YamlConfiguration data;

    public ClanManager(VeltrixCore plugin) {
        file = new File(plugin.getDataFolder(), "clans.yml");
        data = YamlConfiguration.loadConfiguration(file);
        if (plugin.getCommand("clan") != null) plugin.getCommand("clan").setExecutor(this);
    }

    private void msg(CommandSender s, String m) { s.sendMessage(ChatColor.translateAlternateColorCodes('&', "&8[&5VELTRIX&8] &r" + m)); }
    private void save() {
        try { file.getParentFile().mkdirs(); data.save(file); }
        catch (IOException e) { Bukkit.getLogger().severe("Could not save clans: " + e.getMessage()); }
    }
    private String clanOf(UUID id) { return data.getString("players." + id); }
    private String path(String id) { return "clans." + id; }
    private boolean leader(String clan, UUID id) { return id.toString().equals(data.getString(path(clan) + ".leader")); }
    private List<String> members(String clan) { return new ArrayList<>(data.getStringList(path(clan) + ".members")); }
    private void notifyMembers(String clan, String message) {
        for (String id : members(clan)) {
            Player p = Bukkit.getPlayer(UUID.fromString(id));
            if (p != null) msg(p, message);
        }
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] a) {
        if (!(sender instanceof Player p)) { msg(sender, "&cКоманда доступна только игроку."); return true; }
        if (a.length == 0) { help(p); return true; }
        String sub = a[0].toLowerCase(Locale.ROOT);
        String current = clanOf(p.getUniqueId());
        switch (sub) {
            case "create" -> {
                if (current != null) { msg(p, "&cТы уже состоишь в клане."); return true; }
                if (a.length < 2) { msg(p, "&e/clan create <название>"); return true; }
                String name = a[1];
                if (!name.matches("[A-Za-z0-9_]{3,16}")) { msg(p, "&cНазвание: 3–16 символов, латиница, цифры и _."); return true; }
                String id = name.toLowerCase(Locale.ROOT);
                if (data.contains(path(id))) { msg(p, "&cКлан с таким названием уже существует."); return true; }
                data.set(path(id) + ".name", name);
                data.set(path(id) + ".tag", name.substring(0, Math.min(4, name.length())).toUpperCase(Locale.ROOT));
                data.set(path(id) + ".leader", p.getUniqueId().toString());
                data.set(path(id) + ".members", List.of(p.getUniqueId().toString()));
                data.set("players." + p.getUniqueId(), id);
                save(); msg(p, "&aКлан &f" + name + " &aсоздан!");
            }
            case "invite" -> {
                if (current == null || !leader(current, p.getUniqueId())) { msg(p, "&cПриглашать может только лидер клана."); return true; }
                if (a.length != 2) { msg(p, "&e/clan invite <игрок>"); return true; }
                Player target = Bukkit.getPlayerExact(a[1]);
                if (target == null) { msg(p, "&cИгрок должен быть онлайн."); return true; }
                if (clanOf(target.getUniqueId()) != null) { msg(p, "&cИгрок уже состоит в клане."); return true; }
                List<String> invites = new ArrayList<>(data.getStringList(path(current) + ".invites"));
                if (!invites.contains(target.getUniqueId().toString())) invites.add(target.getUniqueId().toString());
                data.set(path(current) + ".invites", invites); save();
                msg(p, "&aПриглашение отправлено игроку &f" + target.getName());
                msg(target, "&aТебя пригласили в клан &f" + data.getString(path(current) + ".name") + "&a. Напиши &f/clan accept");
            }
            case "accept" -> {
                if (current != null) { msg(p, "&cТы уже состоишь в клане."); return true; }
                String found = null;
                var section = data.getConfigurationSection("clans");
                if (section != null) for (String id : section.getKeys(false)) {
                    if (data.getStringList(path(id) + ".invites").contains(p.getUniqueId().toString())) { found = id; break; }
                }
                if (found == null) { msg(p, "&cУ тебя нет приглашений в клан."); return true; }
                List<String> invites = new ArrayList<>(data.getStringList(path(found) + ".invites"));
                invites.remove(p.getUniqueId().toString());
                List<String> ms = members(found); ms.add(p.getUniqueId().toString());
                data.set(path(found) + ".invites", invites); data.set(path(found) + ".members", ms);
                data.set("players." + p.getUniqueId(), found); save();
                notifyMembers(found, "&aИгрок &f" + p.getName() + " &aвступил в клан.");
            }
            case "leave" -> {
                if (current == null) { msg(p, "&cТы не состоишь в клане."); return true; }
                if (leader(current, p.getUniqueId())) { msg(p, "&cЛидер не может покинуть клан. Передай лидерство или распусти клан: /clan disband"); return true; }
                List<String> ms = members(current); ms.remove(p.getUniqueId().toString());
                data.set(path(current) + ".members", ms); data.set("players." + p.getUniqueId(), null); save();
                notifyMembers(current, "&eИгрок &f" + p.getName() + " &eпокинул клан.");
                msg(p, "&aТы покинул клан.");
            }
            case "kick" -> {
                if (current == null || !leader(current, p.getUniqueId())) { msg(p, "&cТолько лидер может исключать участников."); return true; }
                if (a.length != 2) { msg(p, "&e/clan kick <игрок>"); return true; }
                OfflinePlayer target = Bukkit.getOfflinePlayer(a[1]);
                String targetId = target.getUniqueId().toString();
                if (targetId.equals(p.getUniqueId().toString())) { msg(p, "&cНельзя исключить себя."); return true; }
                if (!current.equals(clanOf(target.getUniqueId()))) { msg(p, "&cЭтот игрок не в твоём клане."); return true; }
                List<String> ms = members(current); ms.remove(targetId);
                data.set(path(current) + ".members", ms); data.set("players." + targetId, null); save();
                msg(p, "&aИгрок исключён из клана.");
                if (target.isOnline() && target.getPlayer() != null) msg(target.getPlayer(), "&cТебя исключили из клана.");
                notifyMembers(current, "&eИгрок &f" + target.getName() + " &eисключён из клана.");
            }
            case "disband" -> {
                if (current == null || !leader(current, p.getUniqueId())) { msg(p, "&cТолько лидер может распустить клан."); return true; }
                for (String id : members(current)) data.set("players." + id, null);
                String clanName = data.getString(path(current) + ".name", current);
                data.set(path(current), null); save(); msg(p, "&cКлан &f" + clanName + " &cраспущен.");
            }
            case "info" -> {
                if (current == null) { msg(p, "&7Ты не состоишь в клане."); return true; }
                msg(p, "&dКлан: &f" + data.getString(path(current) + ".name") + " &8| &dТег: &f[" + data.getString(path(current) + ".tag") + "]");
                msg(p, "&7Участников: &f" + members(current).size() + " &8| &7Лидер: &f" + Bukkit.getOfflinePlayer(UUID.fromString(data.getString(path(current) + ".leader"))).getName());
            }
            default -> help(p);
        }
        return true;
    }

    private void help(Player p) {
        msg(p, "&dКоманды кланов:");
        msg(p, "&f/clan create <название> &7— создать клан");
        msg(p, "&f/clan invite <игрок> &7— пригласить");
        msg(p, "&f/clan accept &7— принять приглашение");
        msg(p, "&f/clan info &7— информация");
        msg(p, "&f/clan leave &7— выйти");
        msg(p, "&f/clan kick <игрок> &7— исключить (лидер)");
        msg(p, "&f/clan disband &7— распустить (лидер)");
    }
}
