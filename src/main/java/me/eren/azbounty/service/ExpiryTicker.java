package me.eren.azbounty.service;

import me.eren.azbounty.AZBountyPlugin;
import org.bukkit.Server;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public final class ExpiryTicker {

    private static final long PERIOD_MINUTES = 60L;

    private ExpiryTicker() {
    }

    public static void start(AZBountyPlugin plugin) {
        Server server = plugin.getServer();
        server.getAsyncScheduler().runAtFixedRate(plugin, task -> {
            long now = System.currentTimeMillis();
            List<Bounty> expired = new ArrayList<>();
            for (Bounty b : plugin.bountyStore().copyOf()) {
                if (b.isExpired(now)) {
                    expired.add(b);
                }
            }
            if (!expired.isEmpty()) {
                for (Bounty b : expired) {
                    plugin.bountyStore().remove(b);
                }
                plugin.bountyStore().save(server, plugin);
            }
        }, PERIOD_MINUTES, PERIOD_MINUTES, TimeUnit.MINUTES);
    }

    public static void stop(AZBountyPlugin plugin) {
        plugin.getServer().getAsyncScheduler().cancelTasks(plugin);
    }
}
