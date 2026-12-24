package org.infusedpvp.features;

import co.aikar.commands.PaperCommandManager;
import com.earth2me.essentials.Essentials;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.commands.*;
import org.infusedpvp.features.types.adminitems.AdminItemFeature;
import org.infusedpvp.features.types.antidupe.AntiDupeFeature;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.banknote.BankNoteFeature;
import org.infusedpvp.features.types.blockedcmds.BlockedCommandsFeature;
import org.infusedpvp.features.types.clickitems.ClickItemFeature;
import org.infusedpvp.features.types.coinflip.CoinFlipFeature;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.event.catandmouse.CatAndMouseFeature;
import org.infusedpvp.features.types.event.citadel.CitadelFeature;
import org.infusedpvp.features.types.event.dtc.DTCFeature;
import org.infusedpvp.features.types.event.koth.KothFeature;
import org.infusedpvp.features.types.event.outpost.OutpostFeature;
import org.infusedpvp.features.types.event.treasurecove.TreasureCoveFeature;
import org.infusedpvp.features.types.factions.finspect.FInspectFeature;
import org.infusedpvp.features.types.gifts.GiftFeature;
import org.infusedpvp.features.types.gold.GoldShopFeature;
import org.infusedpvp.features.types.goldenknife.GoldenKnifeFeature;
import org.infusedpvp.features.types.itemcf.ItemFlipFeature;
import org.infusedpvp.features.types.itemfilter.ItemFilterFeature;
import org.infusedpvp.features.types.masks.MasksFeature;
import org.infusedpvp.features.types.moneyshop.MoneyShopFeature;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.partneritems.PartnerItemFeature;
import org.infusedpvp.features.types.perk.PerkFeature;
import org.infusedpvp.features.types.phases.command.MapPhaseCommand;
import org.infusedpvp.features.types.reboot.RebootCommand;
import org.infusedpvp.features.types.reclaim.ReclaimFile;
import org.infusedpvp.features.types.regions.WorldGuardFeature;
import org.infusedpvp.features.types.staff.StaffFeature;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.tags.ChatTagsFeature;
import org.infusedpvp.features.types.trades.TradeFeature;
import org.infusedpvp.features.types.wildpvp.WildPvPFeature;
import org.infusedpvp.features.types.xpbottle.XPBottleFeature;
import org.infusedpvp.features.types.xpshop.XPShopFeature;
import org.infusedpvp.features.utils.LastHitCache;
import org.infusedpvp.features.utils.WorldGuardUtils;

@Getter
public class FeaturesPlugin extends JavaPlugin {
    public FeatureManager featureManager;
    public Essentials essentials;
    private LastHitCache lastHitCache;
    private ReclaimFile reclaimFile;
    public PaperCommandManager paperCommandManager;
    public WorldGuardPlugin worldGuardPlugin;
    public WorldGuardUtils worldGuardUtils;

    public static FeaturesPlugin getInstance() {
        return getPlugin(FeaturesPlugin.class);
    }

    public static String prefix(String message, Object... arguments) {
        return getPrefix() + StringUtil.colorFormat(message, arguments);
    }

    public static String getPrefix() {
        return StringUtil.color("&d&lCore &8» &f");
    }

    public void onEnable() {
        this.worldGuardPlugin = (WorldGuardPlugin) Bukkit.getPluginManager().getPlugin("WorldGuard");
        this.essentials = (Essentials) Bukkit.getPluginManager().getPlugin("Essentials");
        this.paperCommandManager = new PaperCommandManager(this);
        this.lastHitCache = new LastHitCache(this);
        registerFeatures();
        this.worldGuardUtils = new WorldGuardUtils(this.worldGuardPlugin, this);
        this.worldGuardUtils.initialize();
        this.reclaimFile = new ReclaimFile();
        this.paperCommandManager.registerCommand(new BlessCommand(), true);
        this.paperCommandManager.registerCommand(new SellHeadCommand(), true);
        this.paperCommandManager.registerCommand(new HomesCommand(), true);

        //this.paperCommandManager.registerCommand(new ReclaimCommand(), true);
        this.paperCommandManager.registerCommand(new WarzoneClaimCommand(WorldEditPlugin.getPlugin(WorldEditPlugin.class)), true);
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new RebootCommand());

        Bukkit.getServer().getPluginManager().registerEvents(new BlockPrinterCommands(), this);

        RunnableBuilder.bind(() -> this.paperCommandManager.registerCommand(new FounderItemsCommand(), true)).runSyncLater(200L);
    }

    public void onDisable() {
        this.featureManager.unloadFeatures();
        this.reclaimFile.saveReclaimed();
    }

    public void registerFeatures() {
        this.featureManager = new FeatureManager();

        this.featureManager.addFeature(new AntiDupeFeature());
        this.featureManager.addFeature(new WorldGuardFeature());
        this.featureManager.addFeature(new ClickItemFeature());
        this.featureManager.addFeature(new StarItemFeature());
        this.featureManager.addFeature(new ArcadeFeature());
        this.featureManager.addFeature(new MasksFeature());
        this.featureManager.addFeature(new BankNoteFeature());
        this.featureManager.addFeature(new XPBottleFeature());
        this.featureManager.addFeature(new XPShopFeature());
        this.featureManager.addFeature(new PartnerItemFeature());
        this.featureManager.addFeature(new NotificationFeature());
        this.featureManager.addFeature(new BalloonFeature());
        this.featureManager.addFeature(new AdminItemFeature());
        this.featureManager.addFeature(new CoinFlipFeature());
        this.featureManager.addFeature(new TradeFeature());
        this.featureManager.addFeature(new ItemFlipFeature());
        this.featureManager.addFeature(new GoldenKnifeFeature());
        this.featureManager.addFeature(new ItemFilterFeature());
        this.featureManager.addFeature(new GoldShopFeature());
        this.featureManager.addFeature(new FInspectFeature());
        this.featureManager.addFeature(new CrewFeature());
        this.featureManager.addFeature(new GiftFeature());
        this.featureManager.addFeature(new MoneyShopFeature());
        //this.featureManager.addFeature(new JackpotFeature());
        this.featureManager.addFeature(new ChatTagsFeature());
        this.featureManager.addFeature(new PerkFeature());
        //this.featureManager.addFeature(new DeadmanChestFeature());
        //this.featureManager.addFeature(new DisguisesFeature());
        this.featureManager.addFeature(new StaffFeature());
        this.featureManager.addFeature(new WildPvPFeature());
        this.featureManager.addFeature(new BlockedCommandsFeature());
        this.featureManager.addFeature(new CatAndMouseFeature());
        //this.featureManager.addFeature(new CapturePointFeature());
        this.featureManager.addFeature(new KothFeature());
        //this.featureManager.addFeature(new StrongholdFeature());
        this.featureManager.addFeature(new TreasureCoveFeature());
        //this.featureManager.addFeature(new MapPhasesFeature());
        this.featureManager.addFeature(new DTCFeature());
        this.featureManager.addFeature(new CitadelFeature());
        this.featureManager.addFeature(new OutpostFeature());

        this.featureManager.loadFeatures();
    }
}


