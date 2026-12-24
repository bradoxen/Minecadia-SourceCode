package org.infusedpvp.features.types.event.koth.warp.scoreboard;

import com.google.common.util.concurrent.AtomicDouble;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.integration.Econ;
import com.massivecraft.factions.util.CC;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.scoreboard.custom.Board;
import org.infusedpvp.commons.scoreboard.custom.ScoreboardManager;
import org.infusedpvp.commons.scoreboard.custom.ScoreboardPriority;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.feature.pvptop.PvPTopFeature;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.koth.KothFeature;
import org.infusedpvp.features.types.event.koth.data.Koth;
import org.infusedpvp.features.types.event.koth.event.KothCaptureEvent;
import org.infusedpvp.features.types.event.koth.event.KothStartEvent;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.LootBag;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.tebex.TebexPlugin;
import org.infusedpvp.tebex.manager.GiftCardManager;
import org.infusedpvp.tebex.struct.GiftCard;

public class KothScoreboard extends Board implements Listener {
    private final ScoreboardManager manager;

    private final SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yy hh:mma");

    public KothScoreboard(ScoreboardManager manager) {
        super(FeaturesPlugin.getInstance());
        this.manager = manager;
    }

    public String getInternalName() {
        return "WARP_KOTH_SCOREBOARD";
    }

    public String getTitle(Player player) {
        return "&5&lGalactic";
    }

    public List<String> getLines(Player player) {
        ArrayList<String> strings = new ArrayList<>();
        String line = "&5&l┇ ";
        strings.add("    &7" + this.formatter.format(new Date()));
        strings.add("&5&l┏╺ " + player.getName());
        strings.add(line + "&fBalance: &2$&a" + StringUtil.formatMoneySymbol(Econ.getBalance(player.getName())));
        strings.add(line + "&fGold: &e" + ModulesPlugin.getInstance().getProfileManager().loadProfile(player.getUniqueId()).getGold() + "&6⛃");
        strings.add(line + "&fKDR: " + KDR(player));
        strings.add("&5&l┗╺");
        KothFeature kothFeature = FeatureManager.getInstance().getByClass(KothFeature.class);
        if (kothFeature != null && kothFeature.getKoth() != null) {
            Koth activeKoth = kothFeature.getKoth();
            if (activeKoth instanceof org.infusedpvp.features.types.event.koth.warp.WarpKoth) {
                long remainingTimeInSeconds;
                AtomicDouble percentage = activeKoth.getPercentage();
                double percentageCaptured = percentage.get();
                long totalTimeInSeconds = TimeUnit.MINUTES.toSeconds(5L);
                if (percentageCaptured >= 100.0D) {
                    remainingTimeInSeconds = 0L;
                } else {
                    remainingTimeInSeconds = totalTimeInSeconds - (long) (totalTimeInSeconds * percentageCaptured / 100.0D);
                }
                int minutes = (int) (remainingTimeInSeconds / 60L);
                int seconds = (int) (remainingTimeInSeconds % 60L);
                String timeLeft = String.format("%02d:%02d", minutes, seconds);
                Location kothLocation = activeKoth.getHologramLocation();
                int kothX = (int) kothLocation.getX();
                int kothY = (int) kothLocation.getY();
                int kothZ = (int) kothLocation.getZ();
                strings.add("&5&l┏╺ &3&lWarp KOTH");
                strings.add("&5&l┇ &fTime: &d" + timeLeft);
                strings.add("&5&l┇ &f(&d" + kothX + ", " + kothY + ", " + kothZ + "&f)");
                strings.add("&5&l┗╺");
            }
        }
        strings.add("&7play.elysiumnetwork.xyz");
        return strings;
    }

    public ScoreboardPriority getPriority() {
        return ScoreboardPriority.LOWEST;
    }

    @EventHandler
    public void onStart(KothStartEvent event) {
        if (event.getKoth() instanceof org.infusedpvp.features.types.event.koth.warp.WarpKoth)
            Bukkit.getOnlinePlayers().forEach(player ->
                    this.manager.addBoard(player.getUniqueId(), this.manager.getByName(getInternalName())));
    }

    @EventHandler
    public void onCapture(KothCaptureEvent event) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(event.getPlayer());

        if (fPlayer == null)
            return;

        Faction faction = fPlayer.getFaction();

        if (faction == null)
            return;

        if (faction.isSystemFaction())
            return;

        FeatureManager.getInstance().getByClass(PvPTopFeature.class).getPointsManager().addPoints(faction, PointsSource.KOTH, 50);

        if (event.getKoth() instanceof org.infusedpvp.features.types.event.koth.warp.WarpKoth) {
            Bukkit.getOnlinePlayers().forEach(player ->
                    this.manager.removeBoard(player.getUniqueId(), this.manager.getByName(getInternalName())));

            RunnableBuilder.bind(() -> {
                LootBag bag = LootBagPlugin.getInstance().getManager().findLootBag("COMPETITIVE");
                ItemStack lootbag = bag.getLootBag();
                lootbag.setAmount(RandomUtil.getRandInt(3, 5));
                PlayerUtils.giveOrDropProtectedItem(event.getPlayer(), lootbag, 30);

            }).runSync();
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        RunnableBuilder.bind(() -> {
            KothFeature kothFeature = FeatureManager.getInstance().getByClass(KothFeature.class);
            if (kothFeature != null && kothFeature.getKoth() != null) {
                Koth activeKoth = kothFeature.getKoth();
                if (activeKoth instanceof org.infusedpvp.features.types.event.koth.warp.WarpKoth)
                    Bukkit.getOnlinePlayers().forEach(player ->
                            this.manager.addBoard(player.getUniqueId(), this.manager.getByName(getInternalName())));
            }
        }).runSyncLater(40L);
    }

    public static String KDR(Player player) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        double kills = profile.getKills();
        double deaths = profile.getDeaths();
        double ratio = (deaths == 0.0D) ? kills : (kills / deaths);
        String roundedRatio = String.format("%.2f", ratio);
        return ((ratio <= 0.25D) ? CC.Red : ((ratio < 1.0D) ? CC.Yellow : CC.Green)) + roundedRatio + " &7[" +
                profile.getKills() + ":" + profile.getDeaths() + "]";
    }
}


