package org.infusedpvp.features.types.crew.data.type;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.crew.data.Crew;

public class VandalCrew extends Crew {
    public VandalCrew() {
        super("Aurora", ChatColor.GREEN, Material.ICE);
    }

    public Map<PotionEffectType, Integer> getPotionEffects() {
        return Collections.singletonMap(PotionEffectType.FAST_DIGGING, 1);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Permanent Haste II", "Gain +2 Max Hearts.");
    }

    public void applyEffects(Player crewHolder) {
        super.applyEffects(crewHolder);
        if (crewHolder.getMaxHealth() <= 21.0D) {
            boolean levi = crewHolder.hasMetadata("levi");
            boolean santa = crewHolder.hasMetadata("santaMask");
            boolean colossal = crewHolder.hasMetadata("colossal");
            boolean lover = crewHolder.hasMetadata("loversBalloon");
            double bonusHealth = 0.0D;
            if (levi)
                bonusHealth += 8.0D;
            if (santa)
                bonusHealth += 4.0D;
            if (colossal)
                bonusHealth += 4.0D;
            if (lover)
                bonusHealth += 4.0D;
            crewHolder.setMaxHealth(24.0D + bonusHealth);
            crewHolder.setMetadata("vandalCrew", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        }
    }

    public void removeEffects(Player crewHolder) {
        crewHolder.setMaxHealth(20.0D);
        crewHolder.removeMetadata("vandalCrew", FeaturesPlugin.getInstance());
    }
}


