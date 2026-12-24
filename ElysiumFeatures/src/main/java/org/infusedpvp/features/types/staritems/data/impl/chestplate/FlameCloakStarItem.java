package org.infusedpvp.features.types.staritems.data.impl.chestplate;

import com.rit.sucy.EnchantmentAPI;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.v1_8_R3.EnumParticle;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutWorldParticles;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.manager.ArcadeManager;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class FlameCloakStarItem extends StarItem {
    private final Map<UUID, Cooldown> flamePullerCooldowns = new HashMap<>();

    public FlameCloakStarItem() {
        super("Flame_Cloak");
        setViewable(false);
        setUpdate(true);
        setUpdating(Collections.singletonList(new ItemBuilder(Material.LEATHER_CHESTPLATE).color(Color.ORANGE)));
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Pyromaniac VI Enchantment Ability.", "Immune to Inferno Armor Set abilities.", "Deal an extra 5% damage to all enemies.", "Chance to purge opponents' Fire Resistance.", "Flame Puller ability.");
    }

    public String getLore() {
        return "Woven from the ashes of the Fire Dragon of Draco, engulfs its bearer in a protective aura of fierce, unquenchable flames.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.LEATHER_CHESTPLATE).color(Color.ORANGE);
    }

    public MaterialList getApplyable() {
        return MaterialList.CHESTPLATE;
    }

    public String getDisplayName() {
        return "&6&lF&e&lL&6&lA&e&lM&6&lE &e&lC&6&lL&e&lO&6&lA&e&lK";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("flameCloakStarItem", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        EnchantmentAPI.getEnchantment("Pyromaniac").applyEquipEffect(user, 6);
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("flameCloakStarItem", FeaturesPlugin.getInstance());
        EnchantmentAPI.getEnchantment("Pyromaniac").applyUnequipEffect(user, 6);
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.05D);

        if (!RandomUtil.getChance(10.0D))
            return;

        Cooldown cooldown = this.flamePullerCooldowns.get(user.getUniqueId());

        if (cooldown != null && !cooldown.isOver())
            return;

        double pullRadius = 10.0D;
        ArcadeManager arcadeManager = FeatureManager.getInstance().getByClass(ArcadeFeature.class).getManager();


        for (Player player : PlayerUtils.getNearbyPlayers(user.getLocation(), pullRadius, pullRadius, pullRadius)) {
            if (player == user)
                continue;

            if (!LocUtil.canPvp(player, player.getLocation()))
                continue;

            if (FactionUtil.isAlly(player, user))
                continue;

            if (arcadeManager.isInArcade(user) && !arcadeManager.isInDarkZone(user)) {
                MatchInfo match = arcadeManager.getPlayerMatch(user);
                MatchInfo match2 = arcadeManager.getPlayerMatch((Player) target);

                if (match == null || match2 == null ||
                        !(match.getPlayer1().equals(match2.getPlayer1()) && match.getPlayer2().equals(match2.getPlayer2())) &&
                                !(match.getPlayer1().equals(match2.getPlayer2()) && match.getPlayer2().equals(match2.getPlayer1()))) {
                    return;
                }
            }

            Vector direction = user.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
            displayFlameParticles(player.getLocation(), user.getLocation(), user);
            player.setVelocity(direction.multiply(1.5D));
            player.damage(30.0D);
        }

        this.flamePullerCooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(60, 75)));
        user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&6&l* Flame Puller &7{0} ", user.getName()));
        user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(entity -> entity instanceof Player).forEach(entity -> entity.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&6&l* Flame Puller &7{0} ", user.getName())));
    }

    private void displayFlameParticles(final Location from, final Location to, final Player user) {
        final Vector direction = to.toVector().subtract(from.toVector()).normalize();

        new BukkitRunnable() {
            double t = 0.0D;

            public void run() {
                this.t += 0.5D;
                Location loc = from.clone().add(direction.multiply(this.t));
                PacketPlayOutWorldParticles packet = new PacketPlayOutWorldParticles(EnumParticle.FLAME, true,
                        (float) loc.getX(), (float) loc.getY(), (float) loc.getZ(), 0.0F, 0.0F, 0.0F, 0.0F, 1);

                for (Player player : PlayerUtils.getNearbyPlayers(user.getLocation(), 20.0D, 20.0D, 20.0D))
                    (((CraftPlayer) player).getHandle()).playerConnection.sendPacket(packet);

                if (this.t > from.distance(to))
                    cancel();
            }
        }.runTaskTimer(FeaturesPlugin.getInstance(), 0L, 1L);
    }
}


