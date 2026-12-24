package org.infusedpvp.features.types.staritems.data.impl.helmet;

import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class FrostbiteStarItem extends StarItem implements Listener {
    private final Map<UUID, Cooldown> cooldowns;

    private final List<BlockFace> FACES = Lists.newArrayList(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST, BlockFace.UP);

    private final Map<UUID, List<Block>> blocksMap;

    public FrostbiteStarItem() {
        super("Frostbite");
        this.cooldowns = new HashMap<>();
        this.blocksMap = new HashMap<>();
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Enjoy a 10% damage reduction in water.", "Immune to Divine Immolation.", "Ice Trap ability.");
    }

    public String getLore() {
        return "Harness the power of indestructible ice. Protect yourself with layers of ice, and trap others.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.ICE);
    }

    public MaterialList getApplyable() {
        return MaterialList.HELMET;
    }

    public String getDisplayName() {
        return "&9&lFrostbite";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("immuneDivineImmolation", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("immuneDivineImmolation", FeaturesPlugin.getInstance());
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (!(target instanceof Player))
            return;
        if (!RandomUtil.getChance(1.0D))
            return;
        Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
        if (cooldown != null && !cooldown.isOver())
            return;
        procAbility(user, (Player) target);
        this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(40, 50)));
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        Block block = user.getLocation().getBlock();
        if (!block.isLiquid())
            return;
        if (block.getType().name().contains("WATER"))
            event.setDamage(event.getDamage() * 0.9D);
    }

    private void procAbility(Player user, Player target) {
        PlayerUtils.neutralizeKnockback(target);
        user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&9&l* Frostbite Ice Trap &7{0} ", user.getName()));
        user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(entity -> entity instanceof Player).forEach(entity -> entity.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&9&l* Frostbite Ice Trap &7{0} ", user.getName())));
        List<Block> blocks = new ArrayList<>();
        Block bottom = target.getLocation().getBlock().getRelative(BlockFace.DOWN);
        if (bottom.getType() == Material.AIR) {
            bottom.setType(Material.ICE);
            bottom.setMetadata("frostbiteBlock", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            blocks.add(bottom);
        }
        for (BlockFace face : this.FACES) {
            Block block = target.getEyeLocation().getBlock().getRelative(face);
            if (block.getType() != Material.AIR)
                continue;
            block.setType(Material.ICE);
            block.setMetadata("frostbiteBlock", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            blocks.add(block);
        }
        this.blocksMap.put(user.getUniqueId(), blocks);
        RunnableBuilder.bind(() -> {
            List<Block> storedBlocks = this.blocksMap.remove(user.getUniqueId());
            if (storedBlocks != null)
                for (Block block : storedBlocks) {
                    if (block.getType() == Material.ICE && block.hasMetadata("frostbiteBlock")) {
                        block.setType(Material.AIR);
                        block.removeMetadata("frostbiteBlock", FeaturesPlugin.getInstance());
                    }
                }
        }).runSyncLater(100L);
    }
}


