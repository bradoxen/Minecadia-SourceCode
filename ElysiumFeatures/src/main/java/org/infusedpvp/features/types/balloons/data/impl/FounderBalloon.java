package org.infusedpvp.features.types.balloons.data.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.balloons.struct.BalloonManager;
import org.infusedpvp.features.types.balloons.util.FounderBalloonUtils;

public class FounderBalloon extends Balloon {
    private final BalloonManager manager;

    private final Set<Balloon> balloons;

    public FounderBalloon(BalloonManager manager) {
        super("Founder", ChatColor.DARK_RED);
        this.manager = manager;
        this.balloons = new HashSet<>(manager.getRegisteredBalloons());
    }

    public List<String> getBuffLore() {
        List<String> strings = new ArrayList<>();
        this.balloons.forEach(balloon -> strings.add(balloon.getDisplayName() + " &7Abilities"));
        return strings;
    }

    public String getLore() {
        return "&fI have become death, the destroyer of worlds.";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2VmOGNjOTQxNjM5N2RlN2UxZWJjNjk2NDA0ZjkyY2YzZDA0NTdkNzMyMDJkOWYzNTkzYmNjZGJhZDdmNzkyMSJ9fX0=");
    }

    public String getDisplayName() {
        return "&4&lFounder &7Balloon";
    }

    public void applyEquipEffect(Player user) {
        FounderBalloonUtils.getAllBalloons(user).forEach(balloon -> balloon.applyEquipEffect(user));
    }

    public void applyUnequipEffect(Player user) {
        FounderBalloonUtils.getAllBalloons(user).forEach(balloon -> balloon.applyUnequipEffect(user));
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        FounderBalloonUtils.getAllBalloons(user).forEach(balloon -> balloon.applyAttackEffect(user, target, event));
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        FounderBalloonUtils.getAllBalloons(user).forEach(balloon -> balloon.applyDefenseEffect(user, attacker, event));
    }

    public void procAbility(Player user) {
        FounderBalloonUtils.getAllBalloons(user).forEach(balloon -> balloon.procAbility(user));
    }
}


 