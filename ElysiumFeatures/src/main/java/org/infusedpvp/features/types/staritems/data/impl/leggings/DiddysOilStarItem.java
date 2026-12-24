package org.infusedpvp.features.types.staritems.data.impl.leggings;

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

public class DiddysOilStarItem extends StarItem {
    public DiddysOilStarItem() {
        super("Diddy_Oil");
        setViewable(false);
        setUpdate(true);
        setUpdating(Collections.singletonList(new ItemBuilder(Material.LEATHER_LEGGINGS).color(Color.FUCHSIA)));
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Deal an extra 10% damage to players using a Soul Opener.", "A chance to make your opponent slide around on ice.");
    }

    public String getLore() {
        return "Cause enemies to slide around on ice! Put it on diddy.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.LEATHER_LEGGINGS).color(Color.FUCHSIA);
    }

    public MaterialList getApplyable() {
        return MaterialList.LEGGINGS;
    }

    public String getDisplayName() {
        return "&d&lDiddy's Oil";
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {

    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {

    }
}


