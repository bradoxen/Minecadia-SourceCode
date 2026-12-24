package org.infusedpvp.features.types.staritems.data.impl.helmet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.v1_8_R3.IBlockData;
import net.minecraft.server.v1_8_R3.World;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;
import org.infusedpvp.features.types.staritems.data.blocks.TravelerFallingBlock;
import org.infusedpvp.features.utils.BlockPattern;

public class TravelerGogglesStarItem extends StarItem implements Listener {
    private final Map<UUID, Cooldown> shiftCooldowns = new HashMap<>();

    private static final List<UUID> blockUUIDS = new ArrayList<>();

    public TravelerGogglesStarItem() {
        super("Traveler_Goggles");
    }

    public List<String> getBuffLore() {
        return Arrays.asList("+5% outgoing damage from Rage.", "Receive Resistance II after Pearling.", "Dimensional Shift ability.");
    }

    public String getLore() {
        return "Travel the galaxy and save supernovas using these Traveler Goggles!";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.IRON_PLATE).glow();
    }

    public MaterialList getApplyable() {
        return MaterialList.HELMET;
    }

    public String getDisplayName() {
        return "&5&LTraveler Goggles";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("travelerStarItem", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("travelerStarItem", FeaturesPlugin.getInstance());
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (!RandomUtil.getChance(1.0D))
            return;
        Cooldown cooldown = this.shiftCooldowns.get(user.getUniqueId());
        if (cooldown != null && !cooldown.isOver())
            return;
        user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(Player.class::isInstance).forEach(entity -> entity.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&5&l* Dimensional Shift &7{0} ", user.getName())));
        user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&5&l* Dimensional Shift  &7{0} ", user.getName()));
        this.shiftCooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(75, 120)));
        onSpellCast(user);
    }

    @EventHandler
    public void onPearlLand(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof org.bukkit.entity.EnderPearl) || !(event.getEntity().getShooter() instanceof Player))
            return;
        Player player = (Player) event.getEntity().getShooter();
        if (player.hasMetadata("travelerStarItem"))
            EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 60, 1));
    }

    public static void spawnWave(Player spawner, Location location, BlockPattern blockPattern) {
        WorldServer worldServer = ((CraftWorld) location.getWorld()).getHandle();
        double centerX = location.getX();
        double centerY = location.getY();
        double centerZ = location.getZ();
        IBlockData[][] pattern = blockPattern.generateRandomPattern();
        for (int x = 0; x < pattern.length; x++) {
            for (int z = 0; z < (pattern[x]).length; z++) {
                IBlockData blockData = pattern[x][z];
                if (blockData != null) {
                    double offsetX = x - pattern.length / 2.0D;
                    double offsetZ = z - (pattern[x]).length / 2.0D;
                    TravelerFallingBlock fallingBlock = new TravelerFallingBlock(spawner, worldServer, centerX + offsetX, centerY + 6.0D, centerZ + offsetZ, blockData);
                    worldServer.addEntity(fallingBlock);
                    blockUUIDS.add(fallingBlock.getBukkitEntity().getUniqueId());
                }
            }
            worldServer.getWorld().playSound(location, Sound.ZOMBIE_WOODBREAK, 1.0F, 1.0F);
        }
    }

    public static void startWaves(final Player spawner, final Location location, final BlockPattern blockPattern, final int waveCount, int interval) {
        new BukkitRunnable() {
            int currentWave = 0;

            public void run() {
                if (this.currentWave >= waveCount) {
                    cancel();
                    return;
                }
                TravelerGogglesStarItem.spawnWave(spawner, location, blockPattern);
                this.currentWave++;
            }
        }.runTaskTimer(FeaturesPlugin.getInstance(), 0L, interval * 20L);
    }

    public static void onSpellCast(Player player) {
        Location location = player.getLocation();
        BlockPattern blockPattern = new BlockPattern();
        startWaves(player, location, blockPattern, 4, 2);
    }

    @EventHandler
    public void onFallingBlock(EntityChangeBlockEvent event) {
        if (blockUUIDS.contains(event.getEntity().getUniqueId())) {
            event.setCancelled(true);
            blockUUIDS.remove(event.getEntity().getUniqueId());
            event.getEntity().remove();
        }
    }
}


 