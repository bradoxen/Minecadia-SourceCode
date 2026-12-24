package org.infusedpvp.features.types.arcade.scoreboard;

import com.massivecraft.factions.integration.Econ;
import com.massivecraft.factions.util.CC;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.infusedpvp.commons.scoreboard.custom.Board;
import org.infusedpvp.commons.scoreboard.custom.ScoreboardManager;
import org.infusedpvp.commons.scoreboard.custom.ScoreboardPriority;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.event.ArcadeMatchEndEvent;
import org.infusedpvp.features.types.arcade.event.ArcadeMatchStartEvent;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class ArcadeScoreboard extends Board implements Listener {
    private final ScoreboardManager manager;

    private final SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yy hh:mma");

    public ArcadeScoreboard(ScoreboardManager manager) {
        super(FeaturesPlugin.getInstance());
        this.manager = manager;
    }

    public String getInternalName() {
        return "ARCADE_SCOREBOARD";
    }

    public String getTitle(Player player) {
        return "&5&lArcade";
    }

    public List<String> getLines(Player player) {
        ArrayList<String> strings = new ArrayList<>();
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        MatchInfo info = FeatureManager.getInstance().getByClass(ArcadeFeature.class).getManager().getPlayerMatch(player);
        String line = "&5&l┇ ";
        strings.add("    &7" + this.formatter.format(new Date()));
        strings.add("&5&l┏╺ " + player.getName());
        strings.add(line + "&fBalance: &2$&a" + StringUtil.formatMoneySymbol(Econ.getBalance(player.getName())));
        strings.add(line + "&fGold: &e" + profile.getGold() + "&6⛃");
        strings.add(line + "&fKDR: " + KDR(player));
        strings.add("&5&l┗╺");
        strings.add("&5&l┏╺ &c&lArcade");
        strings.add("&5&l┇ &fOpponent: " + ((info != null) ? ((info.getPlayer1() == player) ? info.getPlayer2().getName() : info.getPlayer1().getName()) : "None"));
        strings.add("&5&l┇ &fTime Left: &d" + ((info != null) ? info.getTimeLeft() : 0) + "s");
        strings.add("&5&l┗╺");
        strings.add("&7play.elysiumnetwork.xyz");
        return strings;
    }

    public ScoreboardPriority getPriority() {
        return ScoreboardPriority.LOW;
    }

    @EventHandler
    public void onStartArcadeMatch(ArcadeMatchStartEvent event) {
        this.manager.addBoard(event.getMatchInfo().getPlayer1().getUniqueId(), this.manager.getByName(getInternalName()));
        this.manager.addBoard(event.getMatchInfo().getPlayer2().getUniqueId(), this.manager.getByName(getInternalName()));
    }

    @EventHandler
    public void onEndArcadeMatch(ArcadeMatchEndEvent event) {
        this.manager.removeBoard(event.getInfo().getPlayer1().getUniqueId(), this.manager.getByName(getInternalName()));
        this.manager.removeBoard(event.getInfo().getPlayer2().getUniqueId(), this.manager.getByName(getInternalName()));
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


