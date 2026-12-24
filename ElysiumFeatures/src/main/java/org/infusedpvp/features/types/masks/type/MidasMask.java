package org.infusedpvp.features.types.masks.type;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class MidasMask extends Mask {
    public MidasMask() {
        super("Midas", ChatColor.GOLD);
    }

    public String getOrigin() {
        return "Midas";
    }

    public String getDescription() {
        return "\"Shall we turn the Earth to gold? The rivers, the mountains, the stars, the moon, the sky... a universe of gold! - King Midas\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODE4Mzg2YjBlZmE2ZjhjY2Q0OGZjZTg5ZTdkYzU2NGU2YTQ2OTc0YzNhZTU3MjdhYWRmODM3ZDNmZGE2NTk2NCJ9fX0=";
    }

    public List<String> getAbilities() {
        return Arrays.asList("+5% outgoing damage to opponents using heroic weapons.", "Ignores Sharpness 6 damage from opponents.");
    }

    public void applyEquipEffect(Player player) {
        player.setMetadata("midas", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("midas", FeaturesPlugin.getInstance());
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        if (attacker instanceof Player) {
            Player attack = (Player) attacker;
            if (player.hasMetadata("midas") && attack.getItemInHand().getEnchantmentLevel(Enchantment.DAMAGE_ALL) == 6)
                event.setDamage(event.getDamage() - 2.5D);
        }
    }
}


