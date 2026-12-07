package ru.veltrix.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public final class ShopManager implements Listener, CommandExecutor {
    private final VeltrixCore plugin;
    private static final String TITLE = ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "VELTRIX " + ChatColor.DARK_GRAY + "| " + ChatColor.WHITE + "Магазин";
    private final Material[] goods = {Material.BREAD, Material.TORCH, Material.IRON_INGOT, Material.GOLDEN_APPLE, Material.DIAMOND, Material.COOKED_BEEF};
    private final double[] prices = {10, 3, 30, 150, 250, 18};
    private final int[] amounts = {8, 16, 1, 1, 1, 8};

    public ShopManager(VeltrixCore plugin) {
        this.plugin = plugin;
        if (plugin.getCommand("shop") != null) plugin.getCommand("shop").setExecutor(this);
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    private void msg(Player p, String m) { p.sendMessage(ChatColor.translateAlternateColorCodes('&', "&8[&5VELTRIX&8] &r" + m)); }
    private void open(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, TITLE);
        for (int i = 0; i < goods.length; i++) {
            ItemStack item = new ItemStack(goods[i], amounts[i]);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.GREEN + goods[i].name());
            meta.setLore(List.of(ChatColor.GRAY + "Цена: " + ChatColor.GOLD + prices[i] + " ⛃", ChatColor.YELLOW + "Нажми, чтобы купить"));
            item.setItemMeta(meta); inv.setItem(10 + i, item);
        }
        p.openInventory(inv);
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendMessage("Only players can use this command."); return true; }
        open(p); return true;
    }

    @EventHandler public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p) || !TITLE.equals(e.getView().getTitle())) return;
        e.setCancelled(true);
        int slot = e.getRawSlot() - 10;
        if (slot < 0 || slot >= goods.length) return;
        if (p.getInventory().firstEmpty() == -1) { msg(p, "&cОсвободи слот инвентаря."); return; }
        BigDecimal price = BigDecimal.valueOf(prices[slot]);
        if (!plugin.getEconomyManager().withdraw(p.getUniqueId(), price)) { msg(p, "&cНедостаточно денег."); return; }
        ItemStack item = new ItemStack(goods[slot], amounts[slot]);
        var leftovers = p.getInventory().addItem(item);
        leftovers.values().forEach(left -> p.getWorld().dropItemNaturally(p.getLocation(), left));
        msg(p, "&aПокупка успешна: &f" + amounts[slot] + "x " + goods[slot].name() + " &7за &e" + price + " ⛃");
    }
}
