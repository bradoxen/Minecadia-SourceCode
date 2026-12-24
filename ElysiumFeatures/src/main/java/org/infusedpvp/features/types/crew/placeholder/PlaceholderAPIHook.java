package org.infusedpvp.features.types.crew.placeholder;

import java.beans.ConstructorProperties;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.crew.data.Crew;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlaceholderAPIHook extends PlaceholderExpansion {
    private final CrewFeature feature;

    @ConstructorProperties({"feature"})
    public PlaceholderAPIHook(CrewFeature feature) {
        this.feature = feature;
    }

    @NotNull
    public String getIdentifier() {
        return "crew";
    }

    @NotNull
    public String getAuthor() {
        return "Interlopers";
    }

    @NotNull
    public String getVersion() {
        return "1.0";
    }

    @Nullable
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        Crew crew = this.feature.getManager().getCrew(player);
        if (crew != null)
            return crew.getColor() + crew.getFriendlyName();
        return "";
    }
}


