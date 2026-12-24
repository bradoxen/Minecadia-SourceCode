package org.infusedpvp.features.types.event.stronghold.scoreboard;

import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;

public class StrongholdScoreboard {
    public List<String> getLines(Player player) {
        Stronghold stronghold = FeatureManager.getInstance().getByClass(StrongholdFeature.class).getManager().getStrongholdWarZone(player.getLocation());
        Faction faction = FPlayers.getInstance().getByPlayer(player).getFaction();
        List<String> list = new ArrayList<>();
        String line = "&5&l┇ ";
        list.add("&5&l┏╺" + ((stronghold != null) ? StringUtil.colorFormat("&6&l{0} Stronghold", stronghold.getDisplayName()) : "&7No Stronghold"));
        list.add(line + "&fController: " + ((stronghold != null && stronghold.getController() != null) ? faction.getTag(stronghold.getController()) : "&cNo one"));
        list.add(line + "&fStatus: " + ((stronghold != null) ? stronghold.getStatus().getDisplayName() : "&cNo Status"));
        list.add(line + "&fPercentage: " + ((stronghold != null) ? (String.format("%.2f", stronghold.getPercentage()) + "%") : "&cNo Percent"));
        list.add("&5&l┗╺");
        list.add("");
        list.add("&7&oplay.elysiumnetwork.xyz");
        return list;
    }
}


