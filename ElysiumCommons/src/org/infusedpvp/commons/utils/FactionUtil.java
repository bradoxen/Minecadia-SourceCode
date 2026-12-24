package org.infusedpvp.commons.utils;

import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.struct.Relation;
import org.bukkit.entity.Player;

public class FactionUtil {
    public FactionUtil() {
    }

    public static boolean isAlly(Player player, Player other) {
        return FPlayers.getInstance().getByPlayer(player).getRelationTo(FPlayers.getInstance().getByPlayer(other)).isAtLeast(Relation.ALLY);
    }

    public static boolean isTruce(Player player, Player other) {
        return FPlayers.getInstance().getByPlayer(player).getRelationTo(FPlayers.getInstance().getByPlayer(other)).isAtLeast(Relation.TRUCE);
    }

    public static boolean hasFaction(Player player) {
        return FPlayers.getInstance().getByPlayer(player).hasFaction();
    }
}
