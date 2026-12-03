package me.eren.azbounty.command;

import me.eren.azbounty.AZBountyPlugin;
import me.eren.azbounty.service.Bounty;
import me.eren.azbounty.service.BountyStore;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BountyMenu implements Listener, InventoryHolder {

    private final AZBountyPlugin plugin;
    private final Map<Integer, Bounty> bySlot = new HashMap<>();
    private Inventory openInventory;

    public BountyMenu(AZBountyPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean open(Player player) {
        List<Bounty> active = new ArrayList<>();
        for (Bounty b : plugin.bountyStore().copyOf()) {
            if (b.lastClaimedAt() == -1) {
                active.add(b);
            }
        }
        if (active.isEmpty()) {
            player.sendMessage(plugin.lang().getWithPrefix("collect.none"));
            return false;
        }
        Inventory inv = Bukkit.createInventory(this, InventoryType.CHEST, plugin.lang().get("collect.title"));
        bySlot.clear();
        int slot = 0;
        for (Bounty b : active) {
            if (slot >= inv.getSize()) {
                break;
            }
            inv.setItem(slot, buildItem(b));
            bySlot.put(slot, b);
            slot++;
        }
        openInventory = inv;
        player.openInventory(inv);
        return true;
    }

    private ItemStack buildItem(Bounty b) {
        ItemStack item = new ItemStack(collectItem(b));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.customName(plugin.lang().get("collect.item-name").append(Component.text(b.target())));
            List<Component> lore = new ArrayList<>();
            lore.add(plugin.lang().get("collect.reward").append(Component.text(AZBountyCommand.describeReward(plugin, b.reward()))));
            lore.add(plugin.lang().get("collect.placer").append(Component.text(b.placerDisplay())));
            if (b.expiresAt() >= 0) {
                long minutes = Math.max(0, (b.expiresAt() - System.currentTimeMillis()) / 60_000L);
                lore.add(plugin.lang().get("collect.expires").append(Component.text(minutes + " min")));
            }
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private static Material collectItem(Bounty b) {
        Material custom = Material.matchMaterial(b.reward().item());
        return switch (b.reward().type()) {
            case DIAMONDS -> Material.DIAMOND_SWORD;
            case HEARTS -> Material.BONE;
            case MONEY -> Material.GOLD_INGOT;
            case CUSTOM_ITEM -> custom != null ? custom : Material.PAPER;
        };
    }

    @Override
    public Inventory getInventory() {
        return openInventory;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getClickedInventory() == null || !(event.getClickedInventory().getHolder() instanceof BountyMenu menu)) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!player.hasPermission("azbounty.collect")) {
            player.closeInventory();
            return;
        }
        event.setCancelled(true);
        player.closeInventory();
        Bounty bounty = menu.bySlot.get(event.getSlot());
        if (bounty == null) {
            return;
        }
        AZBountyCommand.claim(menu.plugin, player, bounty);
    }
}
