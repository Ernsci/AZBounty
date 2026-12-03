package me.eren.azbounty.service;

public record Bounty(String target, String placer, Reward reward,
                     long placedAt, long expiresAt, long lastClaimedAt, int claimCount) {

    public boolean isExpired(long nowMs) {
        return expiresAt >= 0 && nowMs >= expiresAt;
    }

    public String placerDisplay() {
        return placer == null ? "anonymous" : placer;
    }
}
