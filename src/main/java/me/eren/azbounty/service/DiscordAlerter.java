package me.eren.azbounty.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import me.eren.azbounty.AZBountyPlugin;
import me.eren.azbounty.config.AZBountyConfig;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;
import java.util.logging.Logger;

public final class DiscordAlerter {

    public static final String USERNAME = "AZBounty";

    private static final Pattern WEBHOOK_URL = Pattern.compile(
            "^https://(?:ptb\\.|canary\\.)?discord.com/api/webhooks/[0-9]+/[A-Za-z0-9_-]{16,}$");
    private static final int PLACE_COLOR = 16117964;
    private static final int CLAIM_COLOR = 14470262;
    private static final int MAX_ATTEMPTS = 3;

    private final Plugin plugin;
    private final String webhookUrl;
    private final int timeoutSeconds;
    private final long minIntervalNanos;
    private final AtomicLong lastSentNanos = new AtomicLong(0);
    private boolean sentYet = false;

    public DiscordAlerter(AZBountyPlugin plugin, AZBountyConfig config) {
        this.plugin = plugin;
        this.webhookUrl = config.discordWebhookUrl;
        this.timeoutSeconds = config.discordTimeoutSeconds;
        this.minIntervalNanos = Math.max(0L, config.discordMinIntervalMinutes) * 60_000_000_000L;
    }

    public static boolean isValidWebhookUrl(String url) {
        return url != null && WEBHOOK_URL.matcher(url).matches();
    }

    boolean throttled(long nowNanos) {
        if (!sentYet || minIntervalNanos <= 0) {
            return false;
        }
        return nowNanos - lastSentNanos.get() < minIntervalNanos;
    }

    void markSent(long nowNanos) {
        sentYet = true;
        lastSentNanos.set(nowNanos);
    }

    public boolean postBountyPlaced(Player placer, Player target, Reward reward) {
        return post(buildPlacedPayload(placer.getName(), target.getName(), reward));
    }

    public boolean postBountyClaimed(Player killer, Bounty bounty) {
        return post(buildClaimedPayload(killer.getName(), bounty.target()));
    }

    public static JsonObject buildPlacedPayload(String placerName, String targetName, Reward reward) {
        String rewardDesc = describeReward(reward);
        JsonObject payload = new JsonObject();
        payload.addProperty("username", USERNAME);
        payload.addProperty("content", "**AZBounty — bounty placed!** — placer: " + placerName
                + ", target: " + targetName + ", reward: " + rewardDesc);
        JsonObject embed = new JsonObject();
        embed.addProperty("color", PLACE_COLOR);
        JsonArray fields = new JsonArray();
        JsonObject rewardField = new JsonObject();
        rewardField.addProperty("name", "Reward");
        rewardField.addProperty("value", rewardDesc);
        rewardField.addProperty("inline", false);
        fields.add(rewardField);
        embed.add("fields", fields);
        JsonArray embeds = new JsonArray();
        embeds.add(embed);
        payload.add("embeds", embeds);
        return payload;
    }

    public static JsonObject buildClaimedPayload(String killerName, String targetName) {
        JsonObject payload = new JsonObject();
        payload.addProperty("username", USERNAME);
        payload.addProperty("content", "**AZBounty — bounty claimed!** — killer: " + killerName
                + ", target: " + targetName);
        JsonObject embed = new JsonObject();
        embed.addProperty("color", CLAIM_COLOR);
        JsonArray embeds = new JsonArray();
        embeds.add(embed);
        payload.add("embeds", embeds);
        return payload;
    }

    private static String describeReward(Reward reward) {
        return switch (reward.type()) {
            case DIAMONDS -> (int) reward.amount() + " diamonds";
            case HEARTS -> (int) reward.amount() + " hearts";
            case MONEY -> reward.amount() + " money";
            case CUSTOM_ITEM -> (int) reward.amount() + " × " + (reward.item() == null ? "custom item" : reward.item());
        };
    }

    private boolean post(JsonObject payload) {
        if (webhookUrl.isEmpty()) {
            return false;
        }
        long now = System.nanoTime();
        if (throttled(now)) {
            plugin.getLogger().fine("Discord alert throttled (min-interval). Skipping.");
            return false;
        }
        markSent(now);
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(timeoutSeconds)).build();
        String body = payload.toString();
        Logger log = plugin.getLogger();
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(webhookUrl))
                        .timeout(Duration.ofSeconds(timeoutSeconds))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                        .build();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    log.info("Discord alert posted.");
                    return true;
                }
                log.warning("Discord alert POST failed: HTTP " + response.statusCode());
            } catch (Exception e) {
                log.warning("Discord alert POST failed: " + e.getMessage());
            }
            if (attempt < MAX_ATTEMPTS) {
                sleep(500L * (1L << (attempt - 1)));
            }
        }
        return false;
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
