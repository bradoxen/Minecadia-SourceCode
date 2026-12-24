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

public class ZoidMask extends Mask {
    public ZoidMask() {
        super("Zoid", ChatColor.DARK_PURPLE);
    }

    public String getOrigin() {
        return "Viper Nest";
    }

    public String getDescription() {
        return "This masks will make you a king against those who consider themselves hardcore.";
    }

    public String getSkullTexture() {
        return "ewogICJ0aW1lc3RhbXAiIDogMTY3MjkxNTc4Nzc1MywKICAicHJvZmlsZUlkIiA6ICJmYWUxNGZlZGIxYjk0OTM4OGI2YzI1MGU3ZGI4MThhMSIsCiAgInByb2ZpbGVOYW1lIiA6ICJNZWVab2lkIiwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzUwZWIxNDA4ODVjMzZlNGRhMTU0ODQyNGY4MTQwOGNhZDEwZDMwYWZlYjViMjlhMTYxMDFlM2RmMDMzMTNkOTciCiAgICB9LAogICAgIkNBUEUiIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2U3ZGZlYTE2ZGM4M2M5N2RmMDFhMTJmYWJiZDEyMTYzNTljMGNkMGVhNDJmOTk5OWI2ZTk3YzU4NDk2M2U5ODAiCiAgICB9CiAgfQp9";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Immune to the Exotic Bone.", "Enjoy a 2.5% damage reduction.");
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("zoidMask"))
            player.setMetadata("zoidMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("zoidMask", FeaturesPlugin.getInstance());
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.975D);
    }
}


