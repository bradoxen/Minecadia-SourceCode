package org.infusedpvp.features.types.factions.finspect;

import java.beans.ConstructorProperties;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;

public class FInspectFeature extends Feature {
    public FInspectFeature() {
        super("Faction_Inspect", "&e&lFaction Inspect &8➼ &7");
    }

    public void onEnable() {
        registerListener(new FInspectListener(this));
    }

    public boolean isInspecting(Player player) {
        return player.hasMetadata("factionInspect");
    }

    public void disable(Player player, DisableReason disableReason) {
        if (!player.hasMetadata("factionInspect"))
            return;
        player.removeMetadata("factionInspect", FeaturesPlugin.getInstance());
        player.sendMessage(prefix("&cYour inspect mode has been disabled because " + disableReason.getMessage() + "&c."));
    }

    public enum DisableReason {
        DEATH("you died"),
        DAMAGE("you took damage"),
        DEALT_DAMAGE("you dealt damage");

        private final String message;

        @ConstructorProperties({"message"})
        DisableReason(String message) {
            this.message = message;
        }

        public String getMessage() {
            return this.message;
        }
    }
}


