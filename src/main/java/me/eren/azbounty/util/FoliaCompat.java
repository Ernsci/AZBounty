package me.eren.azbounty.util;

import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public final class FoliaCompat {

    private FoliaCompat() {
    }

    public static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static <T> T runAndAwait(Server server, Plugin plugin, Supplier<T> task) {
        if (!isFolia()) {
            return task.get();
        }
        CompletableFuture<T> result = new CompletableFuture<>();
        server.getGlobalRegionScheduler().execute(plugin, () -> result.complete(task.get()));
        return result.join();
    }
}
