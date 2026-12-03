package me.eren.azbounty.service;

import me.eren.azbounty.config.AZBountyConfig;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BountyCollector implements Listener {

    private final AZBountyConfig config;
    private final BountyStore store;
    private final EconomySupport economy;
    private final Plugin plugin;

    public BountyCollector(AZBountyConfig config, BountyStore store, EconomySupport economy, Plugin plugin) {
        this.config = config;
        this.store = store;
        this.economy = economy;
        this.plugin = plugin;
    }

    public List<Bounty> claim(String victimName, String killerName, long nowMs) {
        List<Bounty> claimed = new ArrayList<>();
        for (Bounty b : store.byTarget(victimName)) {
            if (b.lastClaimedAt() != -1) {
                continue;
            }
            if (AntiFarm.claimCooldownActive(store, b.target(), nowMs, config.claimCooldownMinutes)) {
                continue;
            }
            store.remove(b);
            Bounty updated = new Bounty(b.target(), b.placer(), b.reward(), b.placedAt(), b.expiresAt(),
                    nowMs, b.claimCount() + 1);
            store.add(updated);
            claimed.add(updated);
            if (killerName != null && plugin != null && plugin.getServer() != null) {
                payout(killerName, updated);
            }
        }
        if (plugin != null && plugin.getServer() != null && !claimed.isEmpty()) {
            store.save(plugin.getServer(), plugin);
        }
        return claimed;
    }

    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Entity killerEntity = event.getDamageSource().getDirectEntity();
        if (killerEntity == null) {
            killerEntity = event.getDamageSource().getCausingEntity();
        }
        if (!(killerEntity instanceof Player killer)) {
            return;
        }
        if (killer.equals(victim)) {
            return;
        }
        claim(victim.getName(), killer.getName(), System.currentTimeMillis());
    }

    private void payout(String killerName, Bounty b) {
        if (plugin == null || plugin.getServer() == null) {
            return;
        }
        Player killer = plugin.getServer().getPlayer(killerName);
        if (killer == null || killer.isDead()) {
            return;
        }
        switch (b.reward().type()) {
            case DIAMONDS -> {
                int amount = (int) b.reward().amount();
                if (amount > 0) {
                    giveAndDropOverflow(killer, new ItemStack(Material.DIAMOND, amount));
                }
            }
            case HEARTS -> {
                if (b.reward().amount() > 0) {
                    killer.heal(b.reward().amount());
                }
            }
            case MONEY -> {
                if (economy != null && b.reward().amount() > 0) {
                    economy.payTo(killer, b.reward().amount());
                }
            }
            case CUSTOM_ITEM -> {
                Material item = Material.matchMaterial(b.reward().item());
                if (item != null) {
                    giveAndDropOverflow(killer, new ItemStack(item));
                }
            }
        }
    }

    private static void giveAndDropOverflow(Player player, ItemStack stack) {
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(stack);
        Location location = player.getLocation();
        for (ItemStack drop : overflow.values()) {
            if (drop != null) {
                player.getWorld().dropItem(location, drop);
            }
        }
    }
}
