package org.infusedpvp.features.types.staritems.data.impl.boot;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class IceSkatesStarItem extends StarItem {
    private final Map<UUID, Cooldown> dodgeCooldowns = new HashMap<>();

    public IceSkatesStarItem() {
        super("Ice_Skates");
        setViewable(false);
        setUpdate(true);
        setUpdating(Collections.singletonList(new ItemBuilder(Material.LEATHER_BOOTS).color(Color.AQUA)));
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Deal an extra 10% damage Water.", "10% Chance to Dodge incoming hits.");
    }

    public String getLore() {
        return "Speed past foes with these swift skates as your slippery weapon!";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.LEATHER_BOOTS).color(Color.AQUA);
    }

    public MaterialList getApplyable() {
        return MaterialList.BOOTS;
    }

    public String getDisplayName() {
        return "&b&lIce Skates";
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (user.getLocation().getBlock().getType().name().contains("WATER"))
            event.setDamage(event.getDamage() * 1.1D);
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        if (!RandomUtil.getChance(10.0D))
            return;
        Cooldown cooldown = this.dodgeCooldowns.get(user.getUniqueId());
        if (cooldown != null && !cooldown.isOver())
            return;
        List<Player> players = user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> !FactionUtil.isAlly(player, user)).filter(player -> LocUtil.canPvp(player, player.getLocation())).collect(Collectors.toList());
        players.forEach(player -> player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&b&l* Dodge &7{0} ", user.getName())));
        user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&b&l* Dodge &7{0} ", user.getName()));
        this.dodgeCooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(10, 20)));
    }
}


