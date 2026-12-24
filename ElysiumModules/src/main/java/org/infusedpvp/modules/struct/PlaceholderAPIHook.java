package org.infusedpvp.modules.struct;

import com.massivecraft.factions.util.CC;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.modules.ModulesPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlaceholderAPIHook extends PlaceholderExpansion {
  @NotNull
  public String getIdentifier() {
    return "kdr";
  }
  
  @NotNull
  public String getAuthor() {
    return "retro";
  }
  
  @NotNull
  public String getVersion() {
    return "1.0";
  }
  
  @Nullable
  public String onPlaceholderRequest(Player player, @NotNull String params) {
    if (params.equalsIgnoreCase("kdr"))
      return KDR(player); 
    return "";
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


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */