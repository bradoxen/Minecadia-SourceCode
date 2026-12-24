package org.infusedpvp.features.types.masks.type;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class MermaidMask extends Mask {
    public MermaidMask() {
        super("Mermaid", ChatColor.GREEN);
    }

    public String getOrigin() {
        return "Hector Barbossa";
    }

    public String getDescription() {
        return "\"The fountain is the prize. Mermaid waters, that is our path.\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzlmN2UyZmVmYTI2MTJhODA3MWMzZWRhMWFkYmZhZTdlNWYwZWQ2OTNmN2MzNzk1ZWJiNTc4NjMwZWViZjk3YSJ9fX0=";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Enjoy a 5% damage reduction.", "Permanent Regeneration II in water.");
    }

    public void applyEquipEffect(Player player) {
        player.setMetadata("mermaid_mask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("mermaid_mask", FeaturesPlugin.getInstance());
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }
}


