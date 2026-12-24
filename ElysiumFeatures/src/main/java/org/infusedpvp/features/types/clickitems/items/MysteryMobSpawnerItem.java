package org.infusedpvp.features.types.clickitems.items;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.clickitems.ClickItem;

public class MysteryMobSpawnerItem extends ClickItem {
    private final EnumSet<EntityType> validTypes = EnumSet.of(EntityType.IRON_GOLEM, EntityType.WITCH, EntityType.BLAZE, EntityType.CREEPER, EntityType.ZOMBIE, EntityType.MAGMA_CUBE, EntityType.VILLAGER, EntityType.COW, EntityType.SHEEP, EntityType.PIG, EntityType.SKELETON, EntityType.PIG_ZOMBIE, EntityType.ENDERMAN, EntityType.WOLF, EntityType.CHICKEN, EntityType.SQUID, EntityType.SPIDER, EntityType.CAVE_SPIDER, EntityType.SLIME);

    public String getName() {
        return "mystery_mob_spawner";
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.MOB_SPAWNER).name("&6&lMystery &e&lMob &6&lSpawner").lore(" ", "&fRight click me to receive a mystery", "&fmob spawner.", " ").flag(ItemFlag.HIDE_ATTRIBUTES);
    }

    public boolean onClick(Player player, ItemStack itemStack, Action action) {
        List<EntityType> entityTypes = Arrays.stream(EntityType.values()).filter(EntityType::isAlive).filter(this.validTypes::contains).collect(Collectors.toList());
        Collections.shuffle(entityTypes);
        EntityType entityType = entityTypes.get(RandomUtil.getRandInt(0, entityTypes.size() - 1));
        if (entityType == null) {
            player.sendMessage(StringUtil.color("&c&l[!] &cThere was an error getting your mob spawner! Please contact an administrator."));
            return false;
        }
        PlayerUtils.playSound(player, Sound.CHICKEN_EGG_POP, 0.2F);
        ParticleEffect.ENCHANTMENT_TABLE.display(player.getLocation(), 0.0F, 1.0F, 0.0F, 10.0F, 10);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "silkspawners give " + player.getName() + " " + entityType.getName() + " 1");
        return true;
    }
}


