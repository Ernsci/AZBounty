package me.eren.azbounty.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AntiFarmTest {

    @TempDir
    File dir;

    private static final long T0 = 1_000_000L;

    private BountyStore store(Bounty... bounties) {
        BountyStore s = new BountyStore(new File(dir, "bounties.yml"));
        s.load();
        for (Bounty b : bounties) {
            s.add(b);
        }
        return s;
    }

    private static Bounty bounty(String target, String placer, long placedAt, long lastClaimedAt) {
        return new Bounty(target, placer, new Reward(Reward.Type.DIAMONDS, 5, null),
                placedAt, -1, lastClaimedAt, lastClaimedAt == -1 ? 0 : 1);
    }

    @Test
    void selfBountyIsRefused() {
        assertTrue(AntiFarm.isSelfBounty("Alice", "Alice"));
        assertFalse(AntiFarm.isSelfBounty("Alice", "Bob"));
        assertFalse(AntiFarm.isSelfBounty(null, null));
    }

    @Test
    void placeCooldownBlocksRecentBountyOnTarget() {
        BountyStore s = store(bounty("Alice", "Bob", T0, -1));
        assertTrue(AntiFarm.placeCooldownActive(s, "Alice", T0 + 1000, 15));
        assertFalse(AntiFarm.placeCooldownActive(s, "Alice", T0 + 16 * 60_000L, 15));
        assertFalse(AntiFarm.placeCooldownActive(s, "Bob", T0 + 1000, 15));
    }

    @Test
    void placeCooldownIgnoresClaimedBounties() {
        BountyStore s = store(bounty("Alice", "Bob", T0, T0 + 1000));
        assertFalse(AntiFarm.placeCooldownActive(s, "Alice", T0 + 2000, 15));
    }

    @Test
    void claimCooldownBlocksRecentClaimOnTarget() {
        BountyStore s = store(bounty("Alice", "Bob", T0, T0 + 1000));
        assertTrue(AntiFarm.claimCooldownActive(s, "Alice", T0 + 2000, 10));
        assertTrue(AntiFarm.claimCooldownActive(s, "Alice", T0 + 15_000, 10));
        assertFalse(AntiFarm.claimCooldownActive(s, "Alice", T0 + 61 * 60_000L, 10));
        assertFalse(AntiFarm.claimCooldownActive(s, "Bob", T0 + 2000, 10));
    }

    @Test
    void maxActiveBlocksAtLimit() {
        BountyStore s = store(bounty("A", "p1", 1, -1), bounty("B", "p1", 2, -1));
        assertTrue(AntiFarm.maxActiveExceeded(s, "p1", 2));
        assertFalse(AntiFarm.maxActiveExceeded(s, "p1", 3));
        assertFalse(AntiFarm.maxActiveExceeded(s, "p2", 2));
    }

    @Test
    void moneyOverCap() {
        assertFalse(AntiFarm.moneyOverCap(5, 0));
        assertFalse(AntiFarm.moneyOverCap(5, 10));
        assertTrue(AntiFarm.moneyOverCap(15, 10));
    }
}
