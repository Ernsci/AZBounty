package me.eren.azbounty.command;

import me.eren.azbounty.AZBountyPlugin;
import me.eren.azbounty.config.AZBountyConfig;
import me.eren.azbounty.lang.LangManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class AZBountyMenu implements Listener, InventoryHolder {

    AZBountyPlugin plugin;
    List<String> buttons = List.of();
    Map<Integer, String> bySlot = new HashMap<>();
    Inventory openInventory;

    public AZBountyMenu(AZBountyPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean open(Player player) {
        AZBountyConfig config = plugin.config();
        List<String> buttons = config.menuEnabled ? config.menuButtons : List.of();
        if (buttons.isEmpty()) {
            player.sendMessage(plugin.lang().getWithPrefix("menu.disabled"));
            return false;
        }
        LangManager lang = plugin.lang();
        Inventory inv = Bukkit.createInventory(this, InventoryType.CHEST, lang.get("menu.title"));
        this.buttons = buttons;
        this.bySlot.clear();
        int count = Math.min(buttons.size(), inv.getSize());
        int start = (inv.getSize() - 9) / 2 + (9 - Math.min(count, 9)) / 2;
        for (int i = 0; i < count; i++) {
            int slot = start + i;
            if (i >= 9) {
                slot = 9 + (i - 9);
            }
            if (slot < 0 || slot >= inv.getSize()) {
                continue;
            }
            String id = buttons.get(i);
            inv.setItem(slot, buildButton(id));
            bySlot.put(slot, id);
        }
        this.openInventory = inv;
        player.openInventory(inv);
        return true;
    }

    private ItemStack buildButton(String id) {
        ItemStack item = new ItemStack(buttonMaterial(id));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.customName(plugin.lang().get("menu." + id + ".label"));
            meta.lore(List.of(plugin.lang().get("menu." + id + ".desc")));
            item.setItemMeta(meta);
        }
        return item;
    }

    private static Material buttonMaterial(String id) {
        return switch (id) {
            case "put" -> Material.GOLD_INGOT;
            case "collect" -> Material.DIAMOND_SWORD;
            case "leaderboard" -> Material.PAPER;
            case "status" -> Material.BOOK;
            default -> Material.TOTEM_OF_UNDYING;
        };
    }

    @Override
    public Inventory getInventory() {
        return openInventory;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getClickedInventory() == null || !(event.getClickedInventory().getHolder() instanceof AZBountyMenu menu)) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        event.setCancelled(true);
        String id = menu.bySlot.get(event.getSlot());
        if (id == null) {
            return;
        }
        player.closeInventory();
        if (!player.hasPermission(buttonPermission(id))) {
            player.sendMessage(menu.plugin.lang().getWithPrefix("menu.denied"));
            return;
        }
        switch (id) {
            case "put" -> new PutForm(menu.plugin).open(player);
            case "collect" -> new BountyMenu(menu.plugin).open(player);
            case "leaderboard" -> AZBountyCommand.printLeaderboard(menu.plugin, player);
            case "status" -> AZBountyCommand.printStatus(menu.plugin, player);
            default -> {
            }
        }
    }

    private static String buttonPermission(String id) {
        return switch (id) {
            case "put" -> "azbounty.place";
            case "collect" -> "azbounty.collect";
            case "leaderboard" -> "azbounty.leaderboard";
            case "status" -> "azbounty.status";
            default -> "azbounty.leaderboard";
        };
    }
}
