package me.eren.azbounty.service;

public final class AntiFarm {

    private AntiFarm() {
    }

    public static boolean isSelfBounty(String target, String placer) {
        return target != null && target.equals(placer);
    }

    public static boolean placeCooldownActive(BountyStore store, String target, long nowMs, int cooldownMinutes) {
        long cooldownMs = (long) Math.max(0, cooldownMinutes) * 60_000L;
        for (Bounty b : store.byTarget(target)) {
            if (b.lastClaimedAt() == -1 && nowMs - b.placedAt() < cooldownMs) {
                return true;
            }
        }
        return false;
    }

    public static boolean claimCooldownActive(BountyStore store, String target, long nowMs, int cooldownMinutes) {
        long cooldownMs = (long) Math.max(0, cooldownMinutes) * 60_000L;
        for (Bounty b : store.byTarget(target)) {
            if (b.lastClaimedAt() >= 0 && nowMs - b.lastClaimedAt() < cooldownMs) {
                return true;
            }
        }
        return false;
    }

    public static boolean maxActiveExceeded(BountyStore store, String placer, int maxActive) {
        if (placer == null || maxActive <= 0) {
            return false;
        }
        int count = 0;
        for (Bounty b : store.copyOf()) {
            if (placer.equals(b.placer()) && b.lastClaimedAt() == -1) {
                count++;
            }
        }
        return count >= maxActive;
    }

    public static boolean moneyOverCap(double amount, int maxAmount) {
        return maxAmount > 0 && amount > maxAmount;
    }
}
