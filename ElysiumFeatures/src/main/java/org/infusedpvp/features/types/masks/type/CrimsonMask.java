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

public class CrimsonMask extends Mask {
    public CrimsonMask() {
        super("Galaxy", ChatColor.LIGHT_PURPLE);
    }

    public String getOrigin() {
        return "An Astronaut";
    }

    public String getDescription() {
        return "\"Come take over the Galaxy and block these aliens from revival!\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWQzZDI1MGUyNWJiY2EzYTYyYmU1YjNlZjAyY2ZjYWI2ZGNkYzQyNDg4NGM5YTdkNWNjOTVjOWQwIn19fQ==";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Deal an extra 2.5% more damage.", "Enjoy a 5% damage reduction.", "25% Chance to negate enemy Phoenix.");
    }

    public void applyEquipEffect(Player player) {
        player.setMetadata("crimson_phoenix", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("crimson_phoenix", FeaturesPlugin.getInstance());
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }

    public void applyEffect(Player player, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.025D);
    }
}


