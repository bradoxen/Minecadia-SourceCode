package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.features.commands.FounderItemsCommand;
import org.infusedpvp.features.types.masks.MasksFeature;
import org.infusedpvp.features.types.masks.data.Mask;

public class FounderMask extends Mask {
    private final MasksFeature feature;

    public FounderMask(MasksFeature feature) {
        super("Founder", ChatColor.DARK_RED);
        this.feature = feature;
        FounderItemsCommand.getFounders().add(getMask());
    }

    public String getOrigin() {
        return "elysium";
    }

    public String getDescription() {
        return "From the hands of the founders.";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGZmNjk0ODQ2OGRlODQ0OTdjNWQ0NjljZWI3YjE5YTJjZTA5YTBlYzVhNjBiMGFmNzljOTI3NzYzYzQ5Y2M3ZCJ9fX0=";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Holds the power of all masks abilities.");
    }

    public void applyEquipEffect(Player player) {
        Set<Mask> masks = this.feature.getMaskRegistry().getMasks().values().stream().filter(mask -> !(mask instanceof FounderMask)).collect(Collectors.toSet());
        for (Mask mask : masks)
            mask.applyEquipEffect(player);
    }

    public void applyUnequipEffect(Player player) {
        Set<Mask> masks = this.feature.getMaskRegistry().getMasks().values().stream().filter(mask -> !(mask instanceof FounderMask)).collect(Collectors.toSet());
        for (Mask mask : masks)
            mask.applyUnequipEffect(player);
    }

    public void applyEffect(Player player, LivingEntity target, EntityDamageByEntityEvent event) {
        Set<Mask> masks = this.feature.getMaskRegistry().getMasks().values().stream().filter(mask -> !(mask instanceof FounderMask)).collect(Collectors.toSet());
        for (Mask mask : masks)
            mask.applyEffect(player, target, event);
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        Set<Mask> masks = this.feature.getMaskRegistry().getMasks().values().stream().filter(mask -> !(mask instanceof FounderMask)).collect(Collectors.toSet());
        for (Mask mask : masks)
            mask.applyDefenseEffect(player, attacker, event);
    }
}


