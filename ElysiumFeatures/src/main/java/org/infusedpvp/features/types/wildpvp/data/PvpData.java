package org.infusedpvp.features.types.wildpvp.data;

import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.cooldown.Cooldown;

public class PvpData {
    private final Player player;

    private final Faction faction;

    private final Cooldown expiry;

    public PvpData(Player player) {
        this.player = player;
        this.faction = FPlayers.getInstance().getByPlayer(player).getFaction();
        this.expiry = new Cooldown(120L);
    }

    public Player getPlayer() {
        return this.player;
    }

    public Faction getFaction() {
        return this.faction;
    }

    public Cooldown getExpiry() {
        return this.expiry;
    }
}


