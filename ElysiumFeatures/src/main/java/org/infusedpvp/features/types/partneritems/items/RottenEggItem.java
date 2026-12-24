package org.infusedpvp.features.types.partneritems.items;

import com.sk89q.worldguard.protection.flags.DefaultFlag;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.partneritems.PartnerItemFeature;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class RottenEggItem extends PartnerItem implements Listener {
    private final String itemDisplay;

    private final Map<Vector, BlockInfo> allInfo;

    public RottenEggItem() {
        super("Rotten_Egg", ChatColor.YELLOW);
        this.itemDisplay = StringUtil.color("&8» &E&lRotten Egg &8«");
        this.allInfo = new HashMap<>();
    }

    public int getCooldown() {
        return 120;
    }

    public String getDescription() {
        return "";
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.EGG)
                .enchantment(Enchantment.DURABILITY, 3)
                .name(this.itemDisplay)
                .lore(" ", "&fWhen you throw this egg, Rot", "&fand Decay will proc in the area.", "&fwhere it lands.", " ")

                .flag(ItemFlag.HIDE_ATTRIBUTES).flag(ItemFlag.HIDE_ENCHANTS);
    }

    public boolean isItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.EGG &&
                itemStack.getItemMeta().getDisplayName().equals(this.itemDisplay) &&
                itemStack.getItemMeta().getLore().size() > 1 && itemStack.getItemMeta().getLore().get(1).endsWith("Rot"));
    }

    public boolean removeItem() {
        return true;
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        event.setCancelled(true);
        Egg egg = player.launchProjectile(Egg.class);
        egg.setShooter(player);
        egg.setMetadata("rottenEgg", new FixedMetadataValue(FeaturesPlugin.getInstance(), player.getUniqueId()));
        return true;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onLand(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Egg))
            return;
        Egg egg = (Egg) event.getEntity();
        List<MetadataValue> metaDataList = egg.getMetadata("rottenEgg");
        if (metaDataList.isEmpty())
            return;
        UUID uuid = (UUID) metaDataList.get(0).value();
        final Player player = Bukkit.getPlayer(uuid);
        if (player == null || !player.isOnline())
            return;
        Location location = egg.getLocation();
        if (!LocUtil.canPvp(player, location)) {
            refundItem(player);
            return;
        }
        Map<Vector, BlockInfo> blockInfoMap = new HashMap<>();
        final List<Player> affectedPlayers = PlayerUtils.getNearbyPlayers(player.getLocation(), 100.0D, 100.0D, 100.0D);
        for (Vector vector : getVectors(location, 8)) {
            Block block = vector.toLocation(player.getWorld()).getBlock();
            BlockInfo blockInfo = new BlockInfo(block, block.getType(), block.getData(), player);
            blockInfoMap.put(vector, blockInfo);
            block.setMetadata("changedBlock", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            for (Player nearbyPlayer : affectedPlayers) {
                if (!nearbyPlayer.equals(player))
                    nearbyPlayer.sendBlockChange(block.getLocation(), Material.REDSTONE_BLOCK, (byte) 0);
            }
            player.sendBlockChange(block.getLocation(), Material.GLOWSTONE, (byte) 0);
        }
        this.allInfo.putAll(blockInfoMap);
        new BukkitRunnable() {
            final Player user = player;

            int counter = 0;

            public void run() {
                if (this.counter++ >= 10) {
                    cancel();
                    return;
                }
                for (Player p : affectedPlayers) {
                    if (!p.equals(this.user) && RottenEggItem.this.getBlockUnderPlayer(p).hasMetadata("changedBlock")) {
                        p.damage(8.0D);
                        break;
                    }
                }
            }
        }.runTaskTimer(FeaturesPlugin.getInstance(), 0L, 20L);
        RunnableBuilder.bind(() ->
                blockInfoMap.forEach((vector, info) -> {
                    affectedPlayers.forEach(player1 -> player1.sendBlockChange(info.getBlock().getLocation(), info.getType(), info.getData()));
                    info.getBlock().removeMetadata("changedBlock", FeaturesPlugin.getInstance());
                    this.allInfo.remove(vector);
                })).runSyncLater(200L);
    }

    private void refundItem(Player player) {
        InvUtil.addItems(player, getItem());
        PartnerItemFeature abilityItemsSystem = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
        player.sendMessage(abilityItemsSystem.prefix("Your {0} &7was refunded due to attempting to use it in a safezone area.", getDisplayName()));
        Cooldown cooldown = getCooldown(player);
        if (cooldown != null)
            cooldown.stop();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (this.allInfo.isEmpty())
            return;
        event.blockList().removeIf(block -> (fromVector(block.getLocation().toVector()) != null));
    }

    public Block getBlockUnderPlayer(Player player) {
        Location playerLocation = player.getLocation();
        return playerLocation.getBlock().getRelative(0, -1, 0);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (this.allInfo.isEmpty())
            return;
        event.blockList().removeIf(block -> (fromVector(block.getLocation().toVector()) != null));
    }

    private BlockInfo fromVector(Vector vector) {
        return this.allInfo.get(vector);
    }

    private Set<Vector> getVectors(Location center, int radius) {
        Set<Vector> vectors = new HashSet<>();
        int cx = center.getBlockX(), cz = center.getBlockZ();
        int radiusSquared = radius * radius;
        for (int x = cx - radius; x <= cx + radius; x++) {
            for (int z = cz - radius; z <= cz + radius; z++) {
                if ((cx - x) * (cx - x) + (cz - z) * (cz - z) <= radiusSquared) {
                    Location location = new Location(center.getWorld(), x, 0.0D, z);
                    location.setY(getHighestY(center.getWorld(), x, z, center.getBlockY() + 3));
                    if (isValidLocation(location))
                        vectors.add(location.getBlock().getLocation().toVector());
                }
            }
        }
        return vectors;
    }

    private int getHighestY(World world, int x, int z, int startingY) {
        int i = startingY;
        while (i > 0) {
            Location location = new Location(world, x, i, z);
            Block block = location.getBlock();
            Material material = block.getType();
            if (material != Material.AIR &&
                    material.isSolid() && !material.name().contains("ICE") && material != Material.MOB_SPAWNER && !material.name().contains("SIGN") && !(block.getState() instanceof org.bukkit.inventory.InventoryHolder) && !block.hasMetadata("changedBlock"))
                return i;
            i--;
        }
        return i;
    }

    private boolean isValidLocation(Location location) {
        if (Objects.requireNonNull(location.getBlock().getType()) == Material.BEDROCK)
            return false;
        Set<ProtectedRegion> regions = LocUtil.getRegions(location);
        for (ProtectedRegion region : regions) {
            StateFlag.State state = (StateFlag.State) region.getFlag((Flag) DefaultFlag.PVP);
            if (state == StateFlag.State.DENY)
                return false;
        }
        return true;
    }

    public static class BlockInfo {
        private final Block block;

        private final Material type;

        private final byte data;

        private final Player player;

        public Block getBlock() {
            return this.block;
        }

        public Material getType() {
            return this.type;
        }

        public byte getData() {
            return this.data;
        }

        public Player getPlayer() {
            return this.player;
        }

        public BlockInfo(Block block, Material type, byte data, Player player) {
            this.block = block;
            this.type = type;
            this.data = data;
            this.player = player;
        }
    }
}


