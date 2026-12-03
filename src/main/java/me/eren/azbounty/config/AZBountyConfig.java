package me.eren.azbounty.config;

import org.bukkit.configuration.file.FileConfiguration;
import java.util.List;
import java.util.logging.Logger;

public final class AZBountyConfig {

    public boolean menuEnabled;
    public List<String> menuButtons;
    public String placeDefaultType;
    public int placeDefaultAmount;
    public int economyMaxAmount;
    public int placeCooldownMinutes;
    public int claimCooldownMinutes;
    public int maxActivePerPlayer;
    public List<String> lifestealPluginNames;
    public int expiresAfterHours;
    public String discordWebhookUrl;
    public long discordMinIntervalMinutes;
    public int discordTimeoutSeconds;

    private AZBountyConfig() {
    }

    public static AZBountyConfig load(FileConfiguration cfg) {
        AZBountyConfig c = new AZBountyConfig();
        c.menuEnabled = cfg.getBoolean("menu.enabled", true);
        c.menuButtons = List.copyOf(cfg.getStringList("menu.buttons"));
        if (c.menuButtons.isEmpty()) {
            c.menuButtons = List.of("put", "collect", "leaderboard", "status");
        }
        c.placeDefaultType = cfg.getString("place.default-type", "diamonds");
        c.placeDefaultAmount = cfg.getInt("place.default-amount", 5);
        c.economyMaxAmount = cfg.getInt("economy.max-amount", 0);
        c.placeCooldownMinutes = cfg.getInt("place.cooldown-minutes", 15);
        c.claimCooldownMinutes = cfg.getInt("claim.cooldown-minutes", 10);
        c.maxActivePerPlayer = cfg.getInt("place.max-active-per-player", 5);
        List<String> lifesteal = List.copyOf(cfg.getStringList("lifesteal.plugin-names"));
        c.lifestealPluginNames = lifesteal.isEmpty() ? List.of("LifestealCore") : lifesteal;
        c.expiresAfterHours = cfg.getInt("place.expires-after-hours", 24);
        c.discordWebhookUrl = cfg.getString("discord.webhook-url", "").trim();
        c.discordMinIntervalMinutes = cfg.getLong("discord.min-interval-minutes", 30);
        c.discordTimeoutSeconds = cfg.getInt("discord.timeout-seconds", 10);
        return c;
    }
}
