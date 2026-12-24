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

public class EnforcerMask extends Mask {
    public EnforcerMask() {
        super("Enforcer", ChatColor.DARK_GREEN);
    }

    public String getOrigin() {
        return "RetroRPC";
    }

    public String getDescription() {
        return "\"An embodiment of ancient authority, etched with the echoes of justice to uphold order amidst the chaos of realms.\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2VlZTJjYjQxY2VkZTVhYTQ0MTE3MTYyNGUxZTFlMzg4YjgyNjJhNGEwYmI5ZGZiZmQ4ODljYTAyYzQxY2IifX19";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Deal an extra 5% damage to all enemies.", "Enjoy a 5% damage reduction from all enemies.", "Immune to Creeper Pet");
    }

    public void applyEquipEffect(Player player) {
        player.setMetadata("enforcer_mask_creeper", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("enforcer_mask_creeper", FeaturesPlugin.getInstance());
    }

    public void applyEffect(Player player, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.05D);
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }
}


