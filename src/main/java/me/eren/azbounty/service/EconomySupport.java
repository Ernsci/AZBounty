package me.eren.azbounty.service;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class EconomySupport {

    private final Economy economy;

    public EconomySupport(Economy economy) {
        this.economy = economy;
    }

    public static EconomySupport of(Server server) {
        Economy economy = null;
        if (server.getPluginManager().getPlugin("Vault") != null) {
            economy = detectEconomy(server);
        }
        return new EconomySupport(economy);
    }

    private static Economy detectEconomy(Server server) {
        for (RegisteredServiceProvider<Economy> rsp : server.getServicesManager().getRegistrations(Economy.class)) {
            if (rsp != null && rsp.getProvider() != null) {
                return rsp.getProvider();
            }
        }
        return null;
    }

    public boolean isAvailable() {
        return economy != null;
    }

    public Economy get() {
        return economy;
    }

    public String name() {
        return economy == null ? "" : economy.getName();
    }

    public double balance(OfflinePlayer player) {
        return economy == null ? 0.0 : economy.getBalance(player);
    }

    public boolean has(OfflinePlayer player, double amount) {
        return economy != null && economy.has(player, amount);
    }

    public boolean payTo(OfflinePlayer player, double amount) {
        if (economy == null) {
            return false;
        }
        EconomyResponse response = economy.depositPlayer(player, amount);
        return response != null && response.transactionSuccess();
    }
}
