package me.eren.azbounty.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BountyStoreTest {

    @TempDir
    File dir;

    private static Bounty bounty(String target, String placer, Reward.Type type, double amount,
                                 long placedAt, long expiresAt) {
        return new Bounty(target, placer, new Reward(type, amount, null), placedAt, expiresAt, -1L, 0);
    }

    @Test
    void addAndRetrieveByTarget() {
        BountyStore s = new BountyStore(new File(dir, "bounties.yml"));
        s.load();
        assertTrue(s.copyOf().isEmpty());
        s.add(bounty("Alice", "Bob", Reward.Type.DIAMONDS, 5, 1, -1));
        assertEquals(1, s.byTarget("Alice").size());
        assertEquals(0, s.byTarget("Eve").size());
    }

    @Test
    void activeCountAndRemove() {
        BountyStore s = new BountyStore(new File(dir, "bounties.yml"));
        s.load();
        s.add(bounty("A", "B", Reward.Type.DIAMONDS, 1, 1, -1));
        s.add(bounty("A", "B", Reward.Type.DIAMONDS, 1, 2, -1));
        assertEquals(2, s.activeOn("A"));
        assertEquals(2, s.activeCount());
        s.remove(s.byTarget("A").get(0));
        assertEquals(1, s.activeOn("A"));
        assertEquals(1, s.activeCount());
    }

    @Test
    void claimedBountiesAreNotActive() {
        BountyStore s = new BountyStore(new File(dir, "bounties.yml"));
        s.load();
        s.add(bounty("A", "B", Reward.Type.DIAMONDS, 1, 1, -1));
        List<Bounty> list = s.byTarget("A");
        s.remove(list.get(0));
        s.add(new Bounty("A", "B", list.get(0).reward(), list.get(0).placedAt(), -1, 123L, 1));
        assertEquals(0, s.activeOn("A"));
    }

    @Test
    void saveAndLoadRoundtrip() {
        File file = new File(dir, "bounties.yml");
        BountyStore s = new BountyStore(file);
        s.load();
        s.add(new Bounty("Alice", null, new Reward(Reward.Type.HEARTS, 2, null), 1000, 2000, -1, 0));
        s.add(new Bounty("Bob", "Carol", new Reward(Reward.Type.MONEY, 5.5, null), 1001, -1, -1, 0));
        s.add(new Bounty("Dana", null, new Reward(Reward.Type.CUSTOM_ITEM, 1, "minecraft:totem_of_undying"),
                1002, -1, 55L, 1));
        s.save();
        assertTrue(file.isFile());
        BountyStore s2 = new BountyStore(file);
        s2.load();
        assertEquals(s.copyOf(), s2.copyOf());
    }

    @Test
    void missingFileLoadsEmpty() {
        File file = new File(dir, "bounties.yml");
        assertFalse(file.exists());
        new BountyStore(file).load();
        assertTrue(new BountyStore(file).copyOf().isEmpty());
    }

    @Test
    void rewardFromKeyParsing() {
        assertEquals(Reward.Type.DIAMONDS, Reward.fromKey("diamonds"));
        assertEquals(Reward.Type.DIAMONDS, Reward.fromKey(null));
        assertEquals(Reward.Type.HEARTS, Reward.fromKey("hearts"));
        assertEquals(Reward.Type.MONEY, Reward.fromKey("Money"));
        assertEquals(Reward.Type.CUSTOM_ITEM, Reward.fromKey("custom_item"));
    }
}
