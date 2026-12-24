package org.infusedpvp.features.types.balloons.data.impl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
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
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.data.Balloon;

public class GladiatorBalloon extends Balloon {
    public GladiatorBalloon() {
        super("Gladiator", ChatColor.GREEN);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Deal an extra 7.5% damage to all enemies.", "1.2x Rage Damage Multiplier.", "&aUnbreakable Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "&fPrepare to witness the skill and valor of a true warrior, for I fear no opponent.";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODQ4OGIwMzQzOTgwZmNmMjE3ZDdjYmI3NWQ3MzBhZGNhMDRhOGI2YTdiMTM4Mzg2YWNhYTdmYzk5NGE4NThhMiJ9fX0=");
    }

    public String getDisplayName() {
        return "&a&lGladiator &7Balloon";
    }

    public void procAbility(Player user) {
        sendMessage(user, "Gladiator's Unbreakable");

        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 100, 2));
        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 100, 1));
        List<Player> factionMembers = user.getNearbyEntities(12.0D, 12.0D, 12.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> FactionUtil.isAlly(player, user)).collect(Collectors.toList());
        for (Player player : factionMembers) {
            EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 100, 2));
            EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 100, 1));
        }
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("gladiator_extra_rage", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("gladiator_extra_rage", FeaturesPlugin.getInstance());
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.075D);
    }
}


