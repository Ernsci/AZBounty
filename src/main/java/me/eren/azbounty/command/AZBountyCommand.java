package me.eren.azbounty.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.eren.azbounty.AZBountyPlugin;
import me.eren.azbounty.config.AZBountyConfig;
import me.eren.azbounty.lang.LangManager;
import me.eren.azbounty.service.AntiFarm;
import me.eren.azbounty.service.Bounty;
import me.eren.azbounty.service.BountyCollector;
import me.eren.azbounty.service.EconomySupport;
import me.eren.azbounty.service.Reward;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class AZBountyCommand {

    private static final String DISCORD_INVITE = "https://discord.gg/MwjpYSA5jg";

    private final AZBountyPlugin plugin;
    private final LangManager lang;
    private final AZBountyMenu menu;

    public AZBountyCommand(AZBountyPlugin plugin, LangManager lang, AZBountyMenu menu) {
        this.plugin = plugin;
        this.lang = lang;
        this.menu = menu;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("azbounty")
                .executes(ctx -> openMenu(ctx.getSource().getSender()))
                .then(Commands.literal("put")
                        .requires(src -> src.getSender().hasPermission("azbounty.place"))
                        .then(Commands.argument("target", StringArgumentType.string())
                                .executes(ctx -> put(ctx, null, null))
                                .then(Commands.argument("amount", StringArgumentType.string())
                                        .executes(ctx -> put(ctx, parseAmount(ctx.getArgument("amount", String.class)), null))
                                        .then(Commands.argument("type", StringArgumentType.string())
                                                .executes(ctx -> put(ctx, parseAmount(ctx.getArgument("amount", String.class)),
                                                        Reward.fromKey(ctx.getArgument("type", String.class))))))))
                .then(Commands.literal("putitem")
                        .requires(src -> src.getSender().hasPermission("azbounty.place"))
                        .then(Commands.argument("target", StringArgumentType.string())
                                .executes(ctx -> putitem(ctx))))
                .then(Commands.literal("collect")
                        .requires(src -> src.getSender().hasPermission("azbounty.collect"))
                        .executes(ctx -> {
                            Player player = asPlayer(ctx.getSource().getSender());
                            if (player != null) {
                                new BountyMenu(plugin).open(player);
                            }
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("leaderboard")
                        .requires(src -> src.getSender().hasPermission("azbounty.leaderboard"))
                        .executes(ctx -> {
                            printLeaderboard(plugin, ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("status")
                        .requires(src -> src.getSender().hasPermission("azbounty.status"))
                        .executes(ctx -> {
                            printStatus(plugin, ctx.getSource().getSender());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("support").executes(ctx -> support(ctx.getSource().getSender())))
                .build();
    }

    private int openMenu(CommandSender sender) {
        Player player = asPlayer(sender);
        if (player == null || !menu.open(player)) {
            sender.sendMessage(lang.getWithPrefix("usage"));
        }
        return Command.SINGLE_SUCCESS;
    }

    private int usage(CommandSender sender) {
        sender.sendMessage(lang.getWithPrefix("usage"));
        return Command.SINGLE_SUCCESS;
    }

    private static Double parseAmount(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return Double.parseDouble(raw);
    }

    private int put(CommandContext<CommandSourceStack> ctx, Double amount, Reward.Type type) {
        Player placer = asPlayer(ctx.getSource().getSender());
        if (placer == null) {
            return usage(ctx.getSource().getSender());
        }
        AZBountyConfig config = plugin.config();
        Player target = plugin.getServer().getPlayer(ctx.getArgument("target", String.class));
        if (target == null) {
            placer.sendMessage(lang.getWithPrefix("place.unknown"));
            return Command.SINGLE_SUCCESS;
        }
        double rewardAmount = amount != null ? amount : config.placeDefaultAmount;
        place(plugin, placer, target,
                type != null ? type : Reward.fromKey(config.placeDefaultType), rewardAmount, null);
        return Command.SINGLE_SUCCESS;
    }

    private int putitem(CommandContext<CommandSourceStack> ctx) {
        Player placer = asPlayer(ctx.getSource().getSender());
        if (placer == null) {
            return usage(ctx.getSource().getSender());
        }
        Player target = plugin.getServer().getPlayer(ctx.getArgument("target", String.class));
        if (target == null) {
            placer.sendMessage(lang.getWithPrefix("place.unknown"));
            return Command.SINGLE_SUCCESS;
        }
        ItemStack held = placer.getInventory().getItemInHand();
        if (held == null || held.getType() == Material.AIR) {
            placer.sendMessage(lang.getWithPrefix("place.putitem-none"));
            return Command.SINGLE_SUCCESS;
        }
        place(plugin, placer, target, Reward.Type.CUSTOM_ITEM, 1.0, held.getType().name());
        return Command.SINGLE_SUCCESS;
    }

    private int support(CommandSender sender) {
        sender.sendMessage(Component.text("AZBounty — Support Discord: " + DISCORD_INVITE));
        return Command.SINGLE_SUCCESS;
    }

    static void place(AZBountyPlugin plugin, Player placer, Player target,
                      Reward.Type type, double amount, String itemId) {
        LangManager lang = plugin.lang();
        AZBountyConfig config = plugin.config();
        long now = System.currentTimeMillis();
        String targetName = target.getName();
        String placerName = placer.getName();
        if (AntiFarm.isSelfBounty(targetName, placerName)) {
            placer.sendMessage(lang.getWithPrefix("place.self"));
            return;
        }
        if (AntiFarm.placeCooldownActive(plugin.bountyStore(), targetName, now, config.placeCooldownMinutes)) {
            placer.sendMessage(lang.getWithPrefix("place.cooldown"));
            return;
        }
        if (AntiFarm.maxActiveExceeded(plugin.bountyStore(), placerName, config.maxActivePerPlayer)) {
            placer.sendMessage(lang.getWithPrefix("place.max"));
            return;
        }
        if (type == Reward.Type.MONEY) {
            if (AntiFarm.moneyOverCap(amount, config.economyMaxAmount)) {
                placer.sendMessage(lang.getWithPrefix("place.cap"));
                return;
            }
            if (!plugin.economySupport().isAvailable()) {
                placer.sendMessage(lang.getWithPrefix("place.noeconomy"));
                return;
            }
            if (!plugin.economySupport().has(placer, amount)) {
                placer.sendMessage(lang.getWithPrefix("place.poor"));
                return;
            }
        }
        if (amount <= 0) {
            placer.sendMessage(lang.getWithPrefix("place.invalid"));
            return;
        }
        long expiresAt = config.expiresAfterHours <= 0 ? -1 : now + config.expiresAfterHours * 3_600_000L;
        plugin.bountyStore().add(new Bounty(targetName, placerName, new Reward(type, amount, itemId),
                now, expiresAt, -1, 0));
        plugin.bountyStore().save(plugin.getServer(), plugin);
        plugin.discordAlert().postBountyPlaced(placer, target, new Reward(type, amount, itemId));
        placer.sendMessage(lang.getWithPrefix("place.ok")
                .append(Component.text(targetName + " — " + describeReward(plugin, new Reward(type, amount, itemId)))));
    }

    static String describeReward(AZBountyPlugin plugin, Reward reward) {
        EconomySupport economy = plugin.economySupport();
        return switch (reward.type()) {
            case DIAMONDS -> (int) reward.amount() + " diamonds";
            case HEARTS -> (int) reward.amount() + " hearts";
            case MONEY -> economy.isAvailable() ? economy.get().format(reward.amount())
                    : (int) reward.amount() + " money";
            case CUSTOM_ITEM -> (int) reward.amount() + " × " + (reward.item() == null ? "custom item" : reward.item());
        };
    }

    static void printLeaderboard(AZBountyPlugin plugin, CommandSender sender) {
        LangManager lang = plugin.lang();
        Map<String, Integer> claimedBy = new HashMap<>();
        Map<String, Integer> activeBy = new HashMap<>();
        for (Bounty b : plugin.bountyStore().copyOf()) {
            if (b.placer() != null) {
                claimedBy.merge(b.placer(), b.claimCount(), Integer::sum);
            }
            activeBy.merge(b.target(), b.lastClaimedAt() == -1 ? 1 : 0, Integer::sum);
        }
        sender.sendMessage(lang.getWithPrefix("leaderboard.claimed"));
        claimedBy.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> sender.sendMessage(lang.getWithPrefix("leaderboard.row")
                        .append(Component.text(e.getKey() + " — " + e.getValue()))));
        sender.sendMessage(lang.getWithPrefix("leaderboard.active"));
        activeBy.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> sender.sendMessage(lang.getWithPrefix("leaderboard.row")
                        .append(Component.text(e.getKey() + " — " + e.getValue()))));
    }

    static void printStatus(AZBountyPlugin plugin, CommandSender sender) {
        LangManager lang = plugin.lang();
        Player player = asPlayer(sender);
        String name = player == null ? null : player.getName();
        int active = 0;
        int placed = 0;
        int claimed = 0;
        for (Bounty b : plugin.bountyStore().copyOf()) {
            boolean mine = name != null && b.placer() != null && b.placer().equals(name);
            if (mine) {
                placed++;
                claimed += b.claimCount();
            }
            if (b.lastClaimedAt() == -1 && (name == null || b.target().equals(name))) {
                active++;
            }
        }
        sender.sendMessage(lang.getWithPrefix("status.header").append(Component.text(name == null ? "console" : name)));
        sender.sendMessage(lang.getWithPrefix("status.active").append(Component.text(active)));
        sender.sendMessage(lang.getWithPrefix("status.placed").append(Component.text(placed)));
        sender.sendMessage(lang.getWithPrefix("status.claimed").append(Component.text(claimed)));
    }

    static void claim(AZBountyPlugin plugin, Player player, Bounty bounty) {
        List<Bounty> claimed = new BountyCollector(plugin.config(), plugin.bountyStore(), plugin.economySupport(), plugin)
                .claim(bounty.target(), player.getName(), System.currentTimeMillis());
        if (claimed.isEmpty()) {
            player.sendMessage(plugin.lang().getWithPrefix("collect.none"));
            return;
        }
        player.sendMessage(plugin.lang().getWithPrefix("collect.claimed").append(Component.text(bounty.target())));
        for (Bounty b : claimed) {
            plugin.discordAlert().postBountyClaimed(player, b);
        }
    }

    static Player asPlayer(CommandSender sender) {
        return sender instanceof Player p ? p : null;
    }
}
