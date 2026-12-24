package org.infusedpvp.features.types.event.catandmouse.scoreboard;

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
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.catandmouse.CatAndMouseFeature;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class CatAndMouseScoreboard extends Board implements Listener {
    private final ScoreboardManager manager;
    private final SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yy hh:mma");

    public CatAndMouseScoreboard(ScoreboardManager manager) {
        super(FeaturesPlugin.getInstance());
        this.manager = manager;
    }

    public String getInternalName() {
        return "CM_SCOREBOARD";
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

        CatAndMouseFeature catAndMouseFeature = FeatureManager.getInstance().getByClass(CatAndMouseFeature.class);

        strings.add("&5&l┏╺ &5&lCat And Mouse");
        strings.add("&5&l┇ &fPlayer: &d" + catAndMouseFeature.getPlayer().getName());
        strings.add("&5&l┇ &fDuration: &d00:00");
        strings.add("&5&l┗╺");

        strings.add("&7play.elysiumnetwork.xyz");
        return strings;
    }

    public ScoreboardPriority getPriority() {
        return ScoreboardPriority.LOWEST;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        RunnableBuilder.bind(() -> { Bukkit.getOnlinePlayers().forEach(player -> this.manager.addBoard(player.getUniqueId(), this.manager.getByName(getInternalName())));}).runSyncLater(40L);
    }

    public static String KDR(Player player) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());

        double kills = profile.getKills();
        double deaths = profile.getDeaths();
        double ratio = (deaths == 0.0D) ? kills : (kills / deaths);

        String roundedRatio = String.format("%.2f", ratio);
        return ((ratio <= 0.25D) ? CC.Red : ((ratio < 1.0D) ? CC.Yellow : CC.Green)) + roundedRatio + " &7[" + profile.getKills() + ":" + profile.getDeaths() + "]";
    }
}


