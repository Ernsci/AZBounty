package me.eren.azbounty.command;

import me.eren.azbounty.AZBountyPlugin;
import me.eren.azbounty.config.AZBountyConfig;
import me.eren.azbounty.service.Reward;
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

public final class PutForm implements Listener, InventoryHolder {

    private final AZBountyPlugin plugin;
    private final Map<Integer, Player> bySlot = new HashMap<>();
    private Inventory openInventory;

    public PutForm(AZBountyPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean open(Player player) {
        List<Player> online = new ArrayList<>();
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            if (!p.equals(player)) {
                online.add(p);
            }
        }
        if (online.isEmpty()) {
            player.sendMessage(plugin.lang().getWithPrefix("menu.put.none"));
            return false;
        }
        Inventory inv = Bukkit.createInventory(this, InventoryType.CHEST, plugin.lang().get("menu.put-title"));
        bySlot.clear();
        int slot = 0;
        for (Player p : online) {
            if (slot >= inv.getSize()) {
                break;
            }
            inv.setItem(slot, playerHead(p));
            bySlot.put(slot, p);
            slot++;
        }
        openInventory = inv;
        player.openInventory(inv);
        return true;
    }

    private static ItemStack playerHead(Player player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD, 1);
        ItemMeta meta = head.getItemMeta();
        if (meta != null) {
            meta.customName(Component.text(player.getName()));
            meta.lore(List.of(Component.text("Place bounty on this player")));
            head.setItemMeta(meta);
        }
        return head;
    }

    @Override
    public Inventory getInventory() {
        return openInventory;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getClickedInventory() == null || !(event.getClickedInventory().getHolder() instanceof PutForm form)) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        event.setCancelled(true);
        Player target = form.bySlot.get(event.getSlot());
        player.closeInventory();
        if (target == null) {
            return;
        }
        AZBountyConfig config = form.plugin.config();
        AZBountyCommand.place(form.plugin, player, target,
                Reward.fromKey(config.placeDefaultType), config.placeDefaultAmount, null);
    }
}
