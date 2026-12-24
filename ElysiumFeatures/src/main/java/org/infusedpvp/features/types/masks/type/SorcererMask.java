package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class SorcererMask extends Mask implements Listener {
    public SorcererMask() {
        super("Sorcerer", ChatColor.DARK_AQUA);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjkzMTk1MjU4MjVmMWYzMDcyN2ViOTQwZDNhMDY0MjZiYzRjZWMwN2ZiZDgwYWY1Y2QxNDZlM2ViMzg3OWY2OCJ9fX0=";
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("sorcererMask"))
            player.setMetadata("sorcererMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("sorcererMask", FeaturesPlugin.getInstance());
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }

    public String getOrigin() {
        return "Paul Krueger";
    }

    public String getDescription() {
        return "\"Healing is not a process enacted by sorcery alone. The patient must fight at least as hard as the physician, if not much harder.\"";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Wither and poison damage has a chance to heal the wearer.");
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        if ((player.hasPotionEffect(PotionEffectType.WITHER) || player.hasPotionEffect(PotionEffectType.POISON)) &&
                RandomUtil.getChance(5.0D))
            player.setHealth(Math.min(player.getHealth() + 2.0D, player.getMaxHealth()));
    }
}


