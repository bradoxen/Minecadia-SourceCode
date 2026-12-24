package org.infusedpvp.features.types.balloons.data.impl;

import java.util.Arrays;
import java.util.List;

import net.minecraft.server.v1_8_R3.EnumParticle;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutWorldParticles;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.data.Balloon;

public class GravityBalloon extends Balloon {
    public GravityBalloon() {
        super("Gravity", ChatColor.BLUE);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Deal an extra 7.5% damage to all enemies.", "Enjoy a 5% damage reduction from all enemies.", "25% Chance to negate enemies Phoenix.", "&9Gravitational Pull Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "Harness the power of gravity to draw enemies near and crush them with force.";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzc0MDBlYTE5ZGJkODRmNzVjMzlhZDY4MjNhYzRlZjc4NmYzOWY0OGZjNmY4NDYwMjM2NmFjMjliODM3NDIyIn19fQ==");
    }

    public String getDisplayName() {
        return "&9&LGravity &7Balloon";
    }

    public void procAbility(Player user) {
        sendMessage(user, "Gravitational Pull");
        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 160, 2));
        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.REGENERATION, 160, 3));
        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 160, 1));
        double pullRadius = 10.0D;
        for (Player player : PlayerUtils.getNearbyPlayers(user.getLocation(), pullRadius, pullRadius, pullRadius)) {
            if (player == user)
                continue;
            if (!LocUtil.canPvp(player, player.getLocation()))
                continue;
            if (FactionUtil.isAlly(player, user))
                continue;
            Vector direction = user.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
            displayGravityParticles(player.getLocation(), user.getLocation(), user);
            player.setVelocity(direction.multiply(1.5D));
            player.damage(0.0D);
            int damageAmount = RandomUtil.getRandInt(8, 12);
            double currentHealth = player.getHealth();
            double newHealth = Math.max(currentHealth - damageAmount, 2.0D);
            player.setHealth(newHealth);
            EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.BLINDNESS, 160, 1));
        }
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.075D);
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("gravityBalloon", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("gravityBalloon", FeaturesPlugin.getInstance());
    }

    private void displayGravityParticles(final Location from, final Location to, final Player user) {
        final Vector direction = to.toVector().subtract(from.toVector()).normalize();
        new BukkitRunnable() {
            double t = 0.0D;

            public void run() {
                this.t += 0.5D;
                Location loc = from.clone().add(direction.multiply(this.t));
                PacketPlayOutWorldParticles packet = new PacketPlayOutWorldParticles(EnumParticle.PORTAL, true,
                        (float) loc.getX(), (float) loc.getY(), (float) loc.getZ(), 0.0F, 0.0F, 0.0F, 0.0F, 1);
                for (Player player : PlayerUtils.getNearbyPlayers(user.getLocation(), 20.0D, 20.0D, 20.0D))
                    (((CraftPlayer) player).getHandle()).playerConnection.sendPacket(packet);
                if (this.t > from.distance(to))
                    cancel();
            }
        }.runTaskTimer(FeaturesPlugin.getInstance(), 0L, 1L);
    }
}


