package org.infusedpvp.features.types.balloons.data.impl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.EntityUtil;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.data.Balloon;

public class JuggernautBalloon extends Balloon {
    public JuggernautBalloon() {
        super("Juggernaut", ChatColor.GOLD);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Enjoy a 5% damage reduction from all enemies.", "-10% incoming damage from Rage.", "&6Shockwave Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "&fObstacles are mere stepping stones on my path to victory; they cannot deter me.";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGI4Zjk4OTAwNWMyM2VkYzZhYjEzMjYwNmY3ZjM3MmZiNDFjMTdiODMzZGMzNGJiMWY0ZGRlZTVjNzVjMTVmYyJ9fX0=");
    }

    public String getDisplayName() {
        return "&6&lJuggernaut &7Balloon";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("juggernaut_rage_reduce", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("juggernaut_rage_reduce", FeaturesPlugin.getInstance());
    }

    public void procAbility(Player user) {
        sendMessage(user, "Juggernaut's Shockwave");
        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 100, 1));
        List<Player> toEffect = user.getNearbyEntities(12.0D, 12.0D, 12.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, user)).collect(Collectors.toList());
        toEffect.removeIf(player -> (player == user));
        toEffect.forEach(player -> EntityUtil.pushAwayEntity(user, player, 4.5D));
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }
}


