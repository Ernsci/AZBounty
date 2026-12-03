package me.eren.azbounty.service;

import me.eren.azbounty.config.AZBountyConfig;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BountyCollectorTest {

    @TempDir
    File dir;

    private static final long NOW = 1_000_000L;

    private static AZBountyConfig config() {
        return AZBountyConfig.load(new YamlConfiguration());
    }

    private static void add(BountyStore store, String target, String placer, long placedAt, long lastClaimedAt) {
        store.add(new Bounty(target, placer, new Reward(Reward.Type.DIAMONDS, 5, null),
                placedAt, -1, lastClaimedAt, lastClaimedAt == -1 ? 0 : 1));
    }

    @Test
    void claimMarksBountyAndReturnsIt() {
        AZBountyConfig config = config();
        BountyStore store = new BountyStore(new File(dir, "bounties.yml"));
        store.load();
        add(store, "Alice", "Bob", NOW - 30_000, -1);
        BountyCollector collector = new BountyCollector(config, store, null, null);

        List<Bounty> claimed = collector.claim("Alice", "Bob", NOW);

        assertEquals(1, claimed.size());
        assertEquals(NOW, claimed.get(0).lastClaimedAt());
        assertEquals(1, claimed.get(0).claimCount());
        assertEquals(NOW, store.byTarget("Alice").get(0).lastClaimedAt());
    }

    @Test
    void alreadyClaimedBountiesAreNotReclaimed() {
        AZBountyConfig config = config();
        BountyStore store = new BountyStore(new File(dir, "bounties.yml"));
        store.load();
        add(store, "Alice", "Bob", NOW - 30_000, -1);
        BountyCollector collector = new BountyCollector(config, store, null, null);

        assertEquals(1, collector.claim("Alice", "Bob", NOW).size());
        assertTrue(collector.claim("Alice", "Bob", NOW + 1_000).isEmpty());
    }

    @Test
    void claimBlockedByClaimCooldown() {
        AZBountyConfig config = config();
        BountyStore store = new BountyStore(new File(dir, "bounties.yml"));
        store.load();

        add(store, "Alice", "Bob", NOW - 600_000, NOW - 300_000);
        BountyCollector collector = new BountyCollector(config, store, null, null);
        assertTrue(collector.claim("Alice", "Bob", NOW).isEmpty());
    }

    @Test
    void claimWithNullKillerStillClaims() {

        AZBountyConfig config = config();
        BountyStore store = new BountyStore(new File(dir, "bounties.yml"));
        store.load();
        add(store, "Alice", "Bob", NOW - 30_000, -1);
        BountyCollector collector = new BountyCollector(config, store, null, null);
        assertEquals(1, collector.claim("Alice", null, NOW).size());
    }
}
