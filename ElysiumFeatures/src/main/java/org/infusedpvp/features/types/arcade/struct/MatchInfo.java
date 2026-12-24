package org.infusedpvp.features.types.arcade.struct;

import java.util.*;
import java.util.stream.Collectors;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.event.ArcadeMatchEndEvent;
import org.infusedpvp.features.types.staff.StaffFeature;

@Setter
@Getter
public class MatchInfo {
    private Player player1;
    private Player player2;

    private int timeLeft;
    private long timeStart;

    private Set<Player> hiddenPlayers = new HashSet<>();

    public MatchInfo(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;

        player1.setMetadata("activeArcade", new FixedMetadataValue(FeaturesPlugin.getInstance(), player2.getName()));
        player2.setMetadata("activeArcade", new FixedMetadataValue(FeaturesPlugin.getInstance(), player1.getName()));

        this.timeStart = System.currentTimeMillis();
    }

    public void begin() {
        hidePlayers();
        this.timeLeft = 30;
    }

    public void tick() {
        this.timeLeft--;

        if (this.timeLeft == 5)
            showPlayers();
        if (this.timeLeft == 0)
            reset();
    }

    public void resetTime() {
        if (this.timeLeft <= 5)
            hidePlayers();
        this.timeLeft = 30;
    }

    public void reset() {
        showPlayers();

        ArcadeMatchEndEvent event = new ArcadeMatchEndEvent(this);
        Bukkit.getPluginManager().callEvent(event);
        FeatureManager.getInstance().getByClass(ArcadeFeature.class).getManager().getCurrentMatches().remove(this);

        this.player1.removeMetadata("activeArcade", FeaturesPlugin.getInstance());
        this.player2.removeMetadata("activeArcade", FeaturesPlugin.getInstance());

        this.timeLeft = -1;
    }

    public void hidePlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player == this.player1 || player == this.player2)
                continue;
            this.hiddenPlayers.add(player);
            this.player1.hidePlayer(player);
            this.player2.hidePlayer(player);
        }
    }

    public void showPlayers() {
        Collection<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        Set<UUID> vanishedStaff = FeaturesPlugin.getInstance().getFeatureManager().getByClass(StaffFeature.class).getStaffManager().getVanishedStaff();

        players.removeIf(player -> vanishedStaff.contains(player.getUniqueId()));

        for (Player player : players) {
            if (player == this.player1 || player == this.player2)
                continue;

            if(player.hasMetadata("vanish") || player.hasMetadata("wraithRift"))
                continue;

            this.player1.showPlayer(player);
            this.player2.showPlayer(player);
        }
        this.hiddenPlayers.clear();
    }
}


