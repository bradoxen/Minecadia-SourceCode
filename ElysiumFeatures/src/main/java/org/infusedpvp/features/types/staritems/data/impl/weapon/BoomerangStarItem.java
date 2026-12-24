package org.infusedpvp.features.types.staritems.data.impl.weapon;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class BoomerangStarItem extends StarItem {
    private final Map<UUID, Cooldown> cooldownMap;

    public BoomerangStarItem() {
        super("Boomerang");
        setViewable(false);
        this.cooldownMap = new HashMap<>();
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Deal an extra 5% damage to all enemies.", "Boomerang Chain Ability");
    }

    public String getLore() {
        return "Forged from ancient wood, this boomerang posses the wind's agility, the strength of the earth, and the fiery determination of the sun!";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.LEASH);
    }

    public MaterialList getApplyable() {
        return MaterialList.WEAPONS;
    }

    public String getDisplayName() {
        return "&6&lBoomerang";
    }

    public void applyAttackEffect(final Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.05D);

        if (!RandomUtil.getChance(1.0D))
            return;

        Cooldown cooldown = this.cooldownMap.get(user.getUniqueId());

        if (cooldown != null && !cooldown.isOver())
            return;

        user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&6&l* Boomerang Chain &7{0} ", user.getName()));
        user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(entity -> entity instanceof Player).forEach(entity -> entity.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&6&l* Boomerang Chain &7{0} ", user.getName())));

        this.cooldownMap.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(90, 100)));
        List<Player> toEffect = user.getNearbyEntities(12.0D, 12.0D, 12.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, user)).filter(user::canSee).collect(Collectors.toList());

        if (toEffect.isEmpty())
            return;

        final Iterator<Player> iterator = toEffect.iterator();
        new BukkitRunnable() {
            public void run() {
                if (!iterator.hasNext()) {
                    cancel();
                    return;
                }
                Player player = iterator.next();
                player.damage(12.0D, user);
                player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&6&l* Boomerang Chain Hit"));
                iterator.remove();
            }
        }.runTaskTimerAsynchronously(FeaturesPlugin.getInstance(), 0L, 20L);
    }
}


