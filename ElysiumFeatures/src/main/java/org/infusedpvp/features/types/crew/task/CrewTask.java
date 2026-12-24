package org.infusedpvp.features.types.crew.task;

import java.beans.ConstructorProperties;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.crew.data.Crew;
import org.infusedpvp.features.types.crew.data.type.VandalCrew;

public class CrewTask implements Runnable {
    private final CrewFeature feature;

    @ConstructorProperties({"feature"})
    public CrewTask(CrewFeature feature) {
        this.feature = feature;
    }

    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player == null || !player.isOnline() || player.isDead())
                continue;
            if (player.hasMetadata("ignoreSector") && (
                    this.feature.getManager().getCrew(player) instanceof VandalCrew || player.hasMetadata("hybridShard"))) {
                VandalCrew vandalCrew = (VandalCrew) this.feature.getManager().getCrewByName("Vandal");
                if (vandalCrew != null)
                    vandalCrew.removeEffects(player);
                continue;
            }
            if (player.hasMetadata("hybridShard")) {
                this.feature.getManager().getRegistered().forEach(crew -> crew.applyEffects(player));
                continue;
            }
            Crew crew = this.feature.getManager().getCrew(player);
            if (crew == null)
                continue;
            if (!(crew instanceof VandalCrew) && player.hasMetadata("vandalCrew"))
                crew.removeEffects(player);
            crew.applyEffects(player);
        }
    }
}


 