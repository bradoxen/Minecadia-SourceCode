package org.infusedpvp.features.types.arcade.manager;

import com.rit.sucy.WorldGuardUtils;
import io.netty.util.internal.ConcurrentSet;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;

public class ArcadeManager {
    @Getter @Setter private ArcadeFeature feature;

    @Getter private Set<MatchInfo> currentMatches;
    @Getter private Set<UUID> antiClean;

    @Setter private boolean isOpened;

    public boolean isOpened() {
        return this.isOpened;
    }

    public ArcadeManager(ArcadeFeature feature) {
        this.feature = feature;
        this.currentMatches = new ConcurrentSet<>();
        this.antiClean = new ConcurrentSet<>();
        this.isOpened = true;
    }

    public MatchInfo getPlayerMatch(Player player) {
        return this.currentMatches.stream().filter(matchInfo -> (matchInfo.getPlayer1() == player || matchInfo.getPlayer2() == player)).findFirst().orElse(null);
    }

    public boolean isInArcade(Player player) {
        return player.getWorld().getName().equalsIgnoreCase("world_arcade");
    }

    public boolean isInDarkZone(Player player) {
        return (isInArcade(player) && WorldGuardUtils.getRegionsIn(player.getLocation()).contains("dark_arcade_region"));
    }
}


