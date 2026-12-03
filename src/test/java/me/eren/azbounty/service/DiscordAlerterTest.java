package me.eren.azbounty.service;

import com.google.gson.JsonObject;
import me.eren.azbounty.config.AZBountyConfig;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscordAlerterTest {

    private static final Reward DIAMONDS = new Reward(Reward.Type.DIAMONDS, 5, null);

    private static DiscordAlerter alerter(long minIntervalMinutes) {
        var config = AZBountyConfig.load(new YamlConfiguration());
        config.discordMinIntervalMinutes = minIntervalMinutes;
        return new DiscordAlerter(null, config);
    }

    @Test
    void webhookUrlValidation() {
        assertTrue(DiscordAlerter.isValidWebhookUrl(
                "https://discord.com/api/webhooks/1234567890123456/AbCdEfGhIjKlMnOpQrStUvWxYz0123456789abcdef"));
        assertTrue(DiscordAlerter.isValidWebhookUrl(
                "https://ptb.discord.com/api/webhooks/1234567890123456/AbCdEfGhIjKlMnOpQrStUvWxYz0123456789abcdef"));
        assertFalse(DiscordAlerter.isValidWebhookUrl(
                "http://discord.com/api/webhooks/1234567890123456/AbCdEfGhIjKlMnOpQrStUvWxYz0123456789abcdef"));
        assertFalse(DiscordAlerter.isValidWebhookUrl(""));
        assertFalse(DiscordAlerter.isValidWebhookUrl(null));
        assertFalse(DiscordAlerter.isValidWebhookUrl("https://discord.com/api/webhooks/123/short"));
    }

    @Test
    void throttleBlocksImmediateResend() {
        DiscordAlerter alerter = alerter(1);
        alerter.markSent(1_000_000_000L);
        assertTrue(alerter.throttled(1_000_000_000L + 30_000_000_000L));
        assertFalse(alerter.throttled(1_000_000_000L + 90_000_000_000L));
    }

    @Test
    void zeroIntervalNeverThrottles() {
        DiscordAlerter alerter = alerter(0);
        assertFalse(alerter.throttled(1_000L));
    }

    @Test
    void placedPayloadContainsNamesAndReward() {
        JsonObject payload = DiscordAlerter.buildPlacedPayload("bob", "alice", DIAMONDS);
        assertEquals("AZBounty", payload.getAsJsonPrimitive("username").getAsString());
        String content = payload.getAsJsonPrimitive("content").getAsString();
        assertTrue(content.contains("placer: bob"));
        assertTrue(content.contains("target: alice"));
        assertTrue(content.contains("5 diamonds"));
    }

    @Test
    void claimedPayloadContainsNames() {
        JsonObject payload = DiscordAlerter.buildClaimedPayload("bob", "alice");
        String content = payload.getAsJsonPrimitive("content").getAsString();
        assertTrue(content.contains("killer: bob"));
        assertTrue(content.contains("target: alice"));
    }

    @Test
    void customItemRewardDescribesItem() {
        Reward reward = new Reward(Reward.Type.CUSTOM_ITEM, 1, "minecraft:totem_of_undying");
        JsonObject payload = DiscordAlerter.buildPlacedPayload("p", "t", reward);
        assertTrue(payload.getAsJsonPrimitive("content").getAsString().contains("totem_of_undying"));
    }
}
