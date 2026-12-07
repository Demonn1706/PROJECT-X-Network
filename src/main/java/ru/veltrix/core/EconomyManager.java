package ru.veltrix.core;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class EconomyManager {

    private final VeltrixCore plugin;
    private final File dataFile;
    private final Map<UUID, BigDecimal> balances = new HashMap<>();
    private final BigDecimal startingBalance;

    public EconomyManager(VeltrixCore plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "balances.yml");
        this.startingBalance = plugin.getConfig().getBigDecimal("economy.starting-balance",
                new BigDecimal("100.00")).setScale(2);
        load();
    }

    private void load() {
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        for (String key : data.getKeys(false)) {
            try {
                balances.put(UUID.fromString(key),
                        new BigDecimal(data.getString(key, "0.00")).setScale(2));
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().warning("Skipping invalid economy entry: " + key);
            }
        }
    }

    public synchronized void ensureAccount(Player player) {
        if (!balances.containsKey(player.getUniqueId())) {
            balances.put(player.getUniqueId(), startingBalance);
            save();
        }
    }

    public synchronized BigDecimal getBalance(UUID playerId) {
        return balances.getOrDefault(playerId, startingBalance);
    }

    public synchronized boolean transfer(UUID from, UUID to, BigDecimal amount) {
        BigDecimal senderBalance = getBalance(from);
        if (senderBalance.compareTo(amount) < 0 || from.equals(to)) {
            return false;
        }
        balances.put(from, senderBalance.subtract(amount));
        balances.put(to, getBalance(to).add(amount));
        save();
        return true;
    }

    public synchronized void deposit(UUID playerId, BigDecimal amount) {
        balances.put(playerId, getBalance(playerId).add(amount));
        save();
    }

    public synchronized boolean withdraw(UUID playerId, BigDecimal amount) {
        BigDecimal current = getBalance(playerId);
        if (current.compareTo(amount) < 0) {
            return false;
        }
        balances.put(playerId, current.subtract(amount));
        save();
        return true;
    }

    public synchronized void setBalance(UUID playerId, BigDecimal amount) {
        balances.put(playerId, amount);
        save();
    }

    public String format(BigDecimal amount) {
        return String.format(java.util.Locale.US, "%,.2f", amount);
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        for (Map.Entry<UUID, BigDecimal> entry : balances.entrySet()) {
            data.set(entry.getKey().toString(), entry.getValue().toPlainString());
        }
        try {
            plugin.getDataFolder().mkdirs();
            data.save(dataFile);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save economy balances: " + exception.getMessage());
        }
    }
}
