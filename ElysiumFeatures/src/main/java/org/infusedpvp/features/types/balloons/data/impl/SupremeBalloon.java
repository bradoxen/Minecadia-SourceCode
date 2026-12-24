package org.infusedpvp.features.types.balloons.data.impl;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.features.types.balloons.data.Balloon;

public class SupremeBalloon extends Balloon {
    public SupremeBalloon() {
        super("Supreme", ChatColor.DARK_RED);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Deal an extra 5% damage to all enemies.", "Enjoy a 5% damage reduction from all enemies.", "&4Supreme Beast Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "&fHold the power of infinite drip and power with the ability to empower yourself!";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTMxZWIwYWQ2ZTlkYTdiMTcxZGEwNjU4ZTIzODFjMjNhOTA5MGIzYmI3Y2U0NWFlOTc1Yzk5NzJmMWQ2NjRlOSJ9fX0=");
    }

    public String getDisplayName() {
        return "&4&lSupreme &7Balloon";
    }

    public void procAbility(Player user) {
        sendMessage(user, "Supreme Beast");
        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 160, 2));
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.05D);
    }
}


