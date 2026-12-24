package org.infusedpvp.modules;

import com.massivecraft.factions.Faction;
import com.massivecraft.factions.integration.Econ;
import com.massivecraft.factions.util.CC;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.modules.utils.FactionUtils;
import org.infusedpvp.commons.scoreboard.custom.Board;
import org.infusedpvp.commons.scoreboard.custom.ScoreboardPriority;
import org.infusedpvp.commons.utils.StringUtil;

public class ElysiumScoreboard extends Board {
  private static final DecimalFormat decimalFormat = new DecimalFormat();

  private final SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yy hh:mma");

  public ElysiumScoreboard() {
    super(ModulesPlugin.getInstance());
    this.formatter.setTimeZone(TimeZone.getTimeZone("EST"));
  }

  public static String KDR(Profile profile) {
    if (profile == null) return CC.Gray + "N/A";

    double kills = profile.getKills();
    double deaths = profile.getDeaths();
    double ratio = (deaths == 0.0D) ? kills : (kills / deaths);
    String roundedRatio = String.format("%.2f", ratio);
    return ((ratio <= 0.25D) ? CC.Red : ((ratio < 1.0D) ? CC.Yellow : CC.Green))
            + roundedRatio + " &7[" + profile.getKills() + ":" + profile.getDeaths() + "]";
  }

  public static String KDR(Player player) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    if (profile == null) return CC.Gray + "N/A";

    double kills = profile.getKills();
    double deaths = profile.getDeaths();
    double ratio = (deaths == 0.0D) ? kills : (kills / deaths);
    String roundedRatio = String.format("%.2f", ratio);
    return ((ratio <= 0.25D) ? CC.Red : ((ratio < 1.0D) ? CC.Yellow : CC.Green))
            + roundedRatio + " &7[" + profile.getKills() + ":" + profile.getDeaths() + "]";
  }

  @Override
  public String getInternalName() {
    return "DEFAULT";
  }

  @Override
  public String getTitle(Player player) {
    return "&5&lGalactic";
  }

  @Override
  public List<String> getLines(Player player) {
    List<String> list = new ArrayList<>();
    String line = "&5&l┇ ";

    // Always show date & player name
    list.add(" &7" + this.formatter.format(new Date()));
    list.add("&5&l┏╺ " + player.getName());

    // Money
    list.add(line + "&fBalance: &2$&a" + StringUtil.formatMoneySymbol(Econ.getBalance(player.getName())));

    // Profile-safe checks
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    if (profile != null) {
      list.add(line + "&fGold: &e" + profile.getGold() + "&6⛃");
      list.add(line + "&fKDR: " + KDR(profile));
    } else {
      list.add(line + "&fGold: &eN/A");
      list.add(line + "&fKDR: &7N/A");
    }

    list.add("&5&l┗╺");

    // Faction info
    Faction faction = FactionUtils.getFaction(player);
    if (faction == null || faction.isWilderness()) {
      list.add("&5&l┏╺ &5&lFactionless");
      list.add(line + "&fType /f create &7&o");
      list.add(line + "&for join a faction.");
    } else {
      list.add("&5&l┏╺ " + faction.getTag());
      list.add(line + "&fOnline: &a" + faction.getOnlinePlayers().size() + "&7/" + faction.getFPlayers().size());
      list.add(line + "&fPower: &b" + faction.getPowerRounded() + "&7/&b" + faction.getPowerMaxRounded());
    }

    list.add("&5&l┗╺");
    list.add("&7play.elysiumnetwork.xyz");
    return list;
  }

  @Override
  public ScoreboardPriority getPriority() {
    return ScoreboardPriority.MEDIUM;
  }
}
