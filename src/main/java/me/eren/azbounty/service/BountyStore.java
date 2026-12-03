package me.eren.azbounty.service;

import org.bukkit.Server;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BountyStore {

    private final File file;
    private final List<Bounty> bounties = new ArrayList<>();
    private final Object lock = new Object();

    public BountyStore(File file) {
        this.file = file;
    }

    public static BountyStore open(File dataFolder) {
        return new BountyStore(new File(dataFolder, "bounties.yml"));
    }

    public void load() {
        synchronized (lock) {
            bountyList().clear();
            if (!file.isFile()) {
                return;
            }
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            List<?> raw = cfg.getList("bounties");
            if (raw == null) {
                return;
            }
            for (Object o : raw) {
                if (!(o instanceof Map<?, ?>)) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> m = (Map<String, Object>) o;
                String target = str(m.get("target"));
                if (target == null) {
                    continue;
                }
                String rewardType = str(m.get("rewardType"));
                String rewardItem = str(m.get("rewardItem"));
                bountyList().add(new Bounty(
                        target,
                        str(m.get("placer")),
                        new Reward(rewardType == null ? Reward.Type.DIAMONDS : Reward.Type.valueOf(rewardType),
                                ((Number) m.getOrDefault("rewardAmount", 0.0)).doubleValue(),
                                rewardItem == null || rewardItem.isEmpty() ? null : rewardItem),
                        ((Number) m.get("placedAt")).longValue(),
                        ((Number) m.get("expiresAt")).longValue(),
                        m.containsKey("lastClaimedAt") ? ((Number) m.get("lastClaimedAt")).longValue() : -1L,
                        ((Number) m.get("claimCount")).intValue()));
            }
        }
    }

    public List<Bounty> copyOf() {
        synchronized (lock) {
            return List.copyOf(bountyList());
        }
    }

    public List<Bounty> byTarget(String target) {
        List<Bounty> out = new ArrayList<>();
        for (Bounty b : copyOf()) {
            if (b.target().equals(target)) {
                out.add(b);
            }
        }
        return out;
    }

    public int activeOn(String target) {
        int count = 0;
        for (Bounty b : copyOf()) {
            if (b.target().equals(target) && b.lastClaimedAt() == -1) {
                count++;
            }
        }
        return count;
    }

    public int activeCount() {
        int count = 0;
        for (Bounty b : copyOf()) {
            if (b.lastClaimedAt() == -1) {
                count++;
            }
        }
        return count;
    }

    public void add(Bounty bounty) {
        synchronized (lock) {
            bountyList().add(bounty);
        }
    }

    public boolean remove(Bounty bounty) {
        synchronized (lock) {
            return bountyList().remove(bounty);
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        List<Map<String, Object>> list = new ArrayList<>();
        synchronized (lock) {
            for (Bounty b : bountyList()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("target", b.target());
                m.put("placer", b.placer());
                m.put("rewardType", b.reward().type().name());
                m.put("rewardAmount", b.reward().amount());
                m.put("rewardItem", b.reward().item() == null ? "" : b.reward().item());
                m.put("placedAt", b.placedAt());
                m.put("expiresAt", b.expiresAt());
                m.put("lastClaimedAt", b.lastClaimedAt());
                m.put("claimCount", b.claimCount());
                list.add(m);
            }
        }
        cfg.set("bounties", list);
        try {
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            cfg.save(file);
        } catch (IOException e) {

        }
    }

    public void save(Server server, Plugin plugin) {
        server.getAsyncScheduler().runNow(plugin, task -> save());
    }

    private List<Bounty> bountyList() {
        return bounties;
    }

    private static String str(Object o) {
        return o instanceof String s ? s : (o == null ? null : String.valueOf(o));
    }
}
