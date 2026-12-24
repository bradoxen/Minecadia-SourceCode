package org.infusedpvp.features.types.balloons.data.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.balloons.data.entity.VoidBalloonWither;

public class VoidBalloon extends Balloon {
    private static final List<VoidBalloonWither> currentWithers = new ArrayList<>();

    public VoidBalloon() {
        super("Void", ChatColor.DARK_PURPLE);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Deal an extra 5% damage to all enemies.", "Chance to heal from debuffs.", "&5Metamorphosis Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "Utilize the power of the demons in the void to your advantage!";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZWQ0ODc1MGJiNWFkYTI5ZGZmNjgyMGRiNjkzM2RjNjJhMGJmNmJkZTcyNzM0MWViN2RkMTg0NTNhMTBkNjQ5MyJ9fX0=");
    }

    public String getDisplayName() {
        return "&5&lVoid &7Balloon";
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.05D);
    }

    public void procAbility(Player user) {
        sendMessage(user, "Metamorphosis Ability");

        Player target = getTarget(user);
        if (target != null) {
            VoidBalloonWither wither = new VoidBalloonWither(target);
            wither.spawn();

            currentWithers.add(wither);

            RunnableBuilder.bind(() -> {
                wither.destroy();
                currentWithers.remove(wither);
            }).runSyncLater(120L);
        }
    }
}


