package org.infusedpvp.features.types.capturepoint.tasks;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.rit.sucy.WorldGuardUtils;

import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.feature.pvptop.PvPTopFeature;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.capturepoint.CapturePointFeature;
import org.infusedpvp.features.types.capturepoint.cachers.CapturePointCacher;
import org.infusedpvp.features.types.capturepoint.enums.CapType;
import org.infusedpvp.lootmanager.utils.RewardUtils;

public class CapturePointCapTask extends BukkitRunnable {
    private static final World spawnWorld = Bukkit.getWorld("world");

    public void run() {
        for (int i = CapturePointCacher.getCachers().size() - 1; i >= 0; i--) {
            CapturePointCacher capturePointCacher = CapturePointCacher.getCachers().get(i);
            Player player = capturePointCacher.getPlayer();
            if (player == null || !player.isOnline())
                continue;
            try {
                CapType capType = getCapTypeForPlayer(player);
                if (capType == null) {
                    CapturePointCacher.getCachers().remove(i);
                    continue;
                }
            } catch (NullPointerException e) {
                capturePointCacher.remove();
            }
            if (player.isFlying()) {
                capturePointCacher.remove();
                player.sendMessage(StringUtil.color("&a&lCapture Point &8➼ &cSince you were flying, you lost your Capture Timer."));
                player.setFlying(false);
                player.setAllowFlight(false);
            }
        }
        CapturePointCacher cacher = CapturePointCacher.getLongestPlayerAlive(CapType.NETHER);
        CapturePointCacher other = CapturePointCacher.getLongestPlayerAlive(CapType.SPAWN);
        CapturePointCacher[] cachers = {cacher, other};
        for (CapturePointCacher x : cachers) {
            if (x != null) {
                x.add();
                if (x.getLMSTime() % 60 == 0 && x.getLMSTime() != 0) {
                    Player player = x.getPlayer();
                    if (Math.random() < 0.5D) {
                        int give = ThreadLocalRandom.current().nextInt(150000, 300001);
                        player.sendMessage(StringUtil.color("+ " + StringUtil.formatMoneySymbol(give) + " XP &7(Capture Reward &f#" + (x.getLMSTime() / 60) + "&7)"));
                        player.giveExp(give);
                        x.addExperience(give);
                    } else {
                        double multiplier = 1.0D;
                        if (player.hasMetadata("lmsMultiplier"))
                            multiplier += 0.15D;
                        int give = (int) (multiplier * ThreadLocalRandom.current().nextInt(99999, 1000001));
                        player.sendMessage(StringUtil.color("+ " + StringUtil.formatMoney(give) + " &7(Capture Reward &f#" + (x.getLMSTime() / 60) + "&7)"));
                        CommonsPlugin.getInstance().getEconomy().depositPlayer(player, give);
                        x.addMoney(give);
                    }
                    ItemStack itemStack = RewardUtils.getRandomReward(FeatureManager.getInstance().getByClass(CapturePointFeature.class).getLootTable().getActiveTable().getRewards()).getItemStack();
                    player.sendMessage(StringUtil.color("+ " + itemStack.getItemMeta().getDisplayName() + " &7(Capture Reward)"));
                    PlayerUtils.giveOrDropProtectedItem(player, itemStack, 5);
                    Bukkit.broadcastMessage(StringUtil.colorFormat("&a&lCapture Point &8➼ &f{0} &7has been on the &2Capture Point&7 for &f{1}&7!", player.getName(), x.formatTimeCapped(x.getSecondsPlayerWasCapping())));
                    FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
                    if (fPlayer == null)
                        return;
                    Faction faction = fPlayer.getFaction();
                    if (faction == null)
                        return;
                    if (faction.isSystemFaction())
                        return;
                    if (player.isAFK())
                        return;
                    FeatureManager.getInstance().getByClass(PvPTopFeature.class).getPointsManager().addPoints(faction, PointsSource.CAPTURE, 1);
                }
            }
        }
        handlePlayersInWorld(spawnWorld);
    }

    private CapType getCapTypeForPlayer(Player player) {
        if (player.getWorld().equals(spawnWorld) && WorldGuardUtils.inRegion(player.getLocation(), "lms_region_spawn"))
            return CapType.SPAWN;
        return null;
    }

    private void handlePlayersInWorld(World world) {
        for (Player player : world.getPlayers()) {
            CapType capType = getCapTypeForPlayer(player);
            if (capType != null && CapturePointCacher.getPlayer(player) == null)
                new CapturePointCacher(player, capType);
        }
    }
}


