package me.eren.azbounty;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import me.eren.azbounty.command.AZBountyCommand;
import me.eren.azbounty.command.AZBountyMenu;
import me.eren.azbounty.config.AZBountyConfig;
import me.eren.azbounty.lang.LangManager;
import me.eren.azbounty.service.BountyCollector;
import me.eren.azbounty.service.BountyStore;
import me.eren.azbounty.service.DiscordAlerter;
import me.eren.azbounty.service.EconomySupport;
import me.eren.azbounty.service.ExpiryTicker;
import me.eren.azbounty.util.BannerArt;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;

public final class AZBountyPlugin extends JavaPlugin {

    private AZBountyConfig config;
    private LangManager lang;
    private EconomySupport economySupport;
    private BountyStore bountyStore;
    private DiscordAlerter discordAlert;
    private final AZBountyMenu menu;

    public AZBountyPlugin() {
        this.menu = new AZBountyMenu(this);
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        BannerArt.print(this);
        this.config = AZBountyConfig.load(getConfig());
        this.lang = new LangManager(getDataFolder(), getLogger());
        this.economySupport = EconomySupport.of(getServer());
        this.bountyStore = new BountyStore(new File(getDataFolder(), "bounties.yml"));
        this.bountyStore.load();
        this.discordAlert = new DiscordAlerter(this, config);
        ExpiryTicker.start(this);
        getServer().getPluginManager().registerEvents(new BountyCollector(config, bountyStore, economySupport, this), this);
        getServer().getPluginManager().registerEvents(menu, this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
                event.registrar().register(new AZBountyCommand(this, this.lang, this.menu).build(), "AZBounty commands", List.of()));
        getLogger().info("AZBounty enabled.");
    }

    @Override
    public void onDisable() {
        ExpiryTicker.stop(this);
        getServer().getAsyncScheduler().cancelTasks(this);
    }

    public AZBountyConfig config() {
        return config;
    }

    public LangManager lang() {
        return lang;
    }

    public EconomySupport economySupport() {
        return economySupport;
    }

    public BountyStore bountyStore() {
        return bountyStore;
    }

    public DiscordAlerter discordAlert() {
        return discordAlert;
    }
}
