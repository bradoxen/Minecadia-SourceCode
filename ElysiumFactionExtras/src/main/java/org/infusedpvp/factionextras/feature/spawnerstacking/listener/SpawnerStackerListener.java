package org.infusedpvp.factionextras.feature.spawnerstacking.listener;

import org.apache.commons.lang.StringUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.spawnerstacking.SpawnerStackingFeature;
import org.infusedpvp.factionextras.feature.spawnerstacking.event.StackedSpawnerAddEvent;
import org.infusedpvp.factionextras.feature.spawnerstacking.event.StackedSpawnerCreateEvent;
import org.infusedpvp.factionextras.feature.spawnerstacking.manager.SpawnerStackingManager;
import org.infusedpvp.factionextras.feature.spawnerstacking.struct.StackedSpawner;
import org.infusedpvp.features.FeatureManager;

import java.util.List;

public class SpawnerStackerListener implements Listener {

    private final SpawnerStackingFeature feature;
    private final SpawnerStackingManager manager;
    private final boolean REQUIRE_SILK = true;

    public SpawnerStackerListener(SpawnerStackingFeature feature) {
        this.feature = feature;
        this.manager = feature.getManager();
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();

        if (block == null) return;

        if (block.getType() != Material.MOB_SPAWNER) return;
        if (event.getAction().name().contains("LEFT")) return;

        StackedSpawner stackedSpawner = manager.getStackedSpawner(block.getLocation());

        if (stackedSpawner == null) {
            return;
        }

        PlayerUtils.playSound(event.getPlayer(), Sound.NOTE_PLING, 0.75f);
        event.getPlayer().sendMessage(FeatureManager.getInstance().getByClass(SpawnerStackingFeature.class).prefix("&7" + stackedSpawner.getSpawnedType().name().replace("_", " ") + ": &f " + stackedSpawner.getStackSize()));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block placedBlock = event.getBlockPlaced();
        Location blockLocation = placedBlock.getLocation();

        if (!manager.validateSpawner(placedBlock) || !LocUtil.canBreak(player, blockLocation)) {
            return;
        }

        ItemStack itemInHand = player.getItemInHand();
        EntityType created = manager.getTypeFromStack(itemInHand);

        List<CreatureSpawner> stackList = manager.matchStack(blockLocation, 1, created);
        CreatureSpawner stackInto = null;

        for (CreatureSpawner next : stackList) {
            if (!manager.isStackedSpawner(next)) {
                stackInto = next;
                continue;
            }

            if (manager.getStackedSpawner(next).canAddToStack(1)) {
                stackInto = next;
                break;
            }
        }

        if (stackInto == null) {
            StackedSpawnerCreateEvent stackedSpawnerCreateEvent = new StackedSpawnerCreateEvent(event.getBlockPlaced(), created, player);
            Bukkit.getPluginManager().callEvent(stackedSpawnerCreateEvent);

            int amountCanAdd = player.getItemInHand().getAmount();
            int canAdd = 10000;
            int willAdd = (player.isSneaking()) ? Math.min(amountCanAdd, canAdd) : 1;

            StackedSpawner stackedSpawner = manager.createStackedSpawner(event.getBlockPlaced(), created, willAdd);
            if (willAdd > 2) {
                StackedSpawnerAddEvent stackedSpawnerAddEvent = new StackedSpawnerAddEvent(stackedSpawner, willAdd - 1, player);
                Bukkit.getPluginManager().callEvent(stackedSpawnerAddEvent);
            }

            if (player.getGameMode() != GameMode.CREATIVE) {
                if (player.getItemInHand().getAmount() == 1) {
                    player.setItemInHand(null);
                } else {
                    ItemStack itemStack = player.getItemInHand();
                    itemStack.setAmount(itemStack.getAmount() - willAdd);
                    if (itemStack.getAmount() <= 0) {
                        player.setItemInHand(null);
                    } else {
                        player.setItemInHand(itemStack);
                    }
                }
            }

            event.setCancelled(true);

            Bukkit.getScheduler().runTaskLater(FactionExtras.getInstance(), () -> {
                event.getBlockPlaced().setType(Material.MOB_SPAWNER);
                CreatureSpawner update = (CreatureSpawner) event.getBlockPlaced().getState();
                update.setSpawnedType(stackedSpawner.getSpawnedType());
                update.update(true);
                manager.getApi().logPlacement(player.getName() + " created (" + StringUtils.capitalize(created.toString()) + ") with " + willAdd + "x", stackedSpawner.getLocation(), Material.MOB_SPAWNER, (byte) 0);
            }, 1L);

            stackedSpawner.updateHologram();
            player.sendMessage(feature.prefix("You have created a stack of {0}x {1}.", willAdd, stackedSpawner.getSpawnedType().toString().replace("_", " ")));
            return;
        }


        StackedSpawner stackedSpawner = (manager.isStackedSpawner(stackInto) ? manager.getStackedMap().get(stackInto.getLocation()) : manager.createStackedSpawner(stackInto.getLocation().getBlock(), created, 1));
        int amountInHand = player.getItemInHand().getAmount();

        if (player.isSneaking()) {
            int canAdd = stackedSpawner.getMaxStackSize() - stackedSpawner.getStackSize();
            amountInHand = Math.min(amountInHand, canAdd);

            if (stackedSpawner.addToStack(amountInHand)) {
                StackedSpawnerAddEvent stackedSpawnerAddEvent = new StackedSpawnerAddEvent(stackedSpawner, amountInHand, player);
                Bukkit.getPluginManager().callEvent(stackedSpawnerAddEvent);

                if (stackedSpawnerAddEvent.isCancelled()) {
                    stackedSpawner.removeFromStack(amountInHand);
                    event.setCancelled(true);
                    return;
                }

                manager.getApi().logPlacement(player.getName() + " added " + amountInHand + "x (" + stackedSpawner.getStackSize() + ":" + StringUtils.capitalize(created.toString()) + ")", stackedSpawner.getLocation(), Material.MOB_SPAWNER, (byte) 0);
                if (player.getGameMode() != GameMode.CREATIVE) {
                    if (amountInHand == 1) {
                        player.setItemInHand(null);
                    } else {
                        ItemStack itemStack = player.getItemInHand();
                        itemStack.setAmount(itemStack.getAmount() - amountInHand);
                        if (itemStack.getAmount() <= 0) {
                            player.setItemInHand(null);
                        } else {
                            player.setItemInHand(itemStack);
                        }
                    }
                }

                event.setCancelled(true);
                manager.queueSave(stackedSpawner);

                player.sendMessage(feature.prefix("You have added {0}x {1} to this stack.", amountInHand, stackedSpawner.getSpawnedType().toString().replace("_", " ")));
            } else {
                player.sendMessage(feature.prefix("&cYou cannot stack this spawner here."));
            }

            stackedSpawner.updateHologram();
            return;
        }

        if (stackedSpawner.addToStack(1)) {
            StackedSpawnerAddEvent stackedSpawnerAddEvent = new StackedSpawnerAddEvent(stackedSpawner, 1, player);
            Bukkit.getPluginManager().callEvent(stackedSpawnerAddEvent);
            if (stackedSpawnerAddEvent.isCancelled()) {
                stackedSpawner.removeFromStack(1);
                event.setCancelled(true);
                return;
            }

            manager.getApi().logPlacement(player.getName() + " added 1x (" + stackedSpawner.getStackSize() + ":" + StringUtils.capitalize(created.toString()) + ")", stackedSpawner.getLocation(), Material.MOB_SPAWNER, (byte) 0);
            if (player.getGameMode() != GameMode.CREATIVE) {
                ItemStack itemStack = player.getItemInHand();
                if (itemStack.getAmount() == 1) {
                    player.setItemInHand(null);
                } else {
                    itemStack.setAmount(itemStack.getAmount() - 1);
                    player.setItemInHand(itemStack);
                }
            }

            event.setCancelled(true);
            manager.queueSave(stackedSpawner);
            player.sendMessage(feature.prefix("You have added 1x {0} to this stack.", stackedSpawner.getSpawnedType().toString().replace("_", " ")));
        } else {
            player.sendMessage(feature.prefix("&cYou cannot stack this spawner here."));
        }

        stackedSpawner.updateHologram();
    }


    @EventHandler(priority = EventPriority.HIGH)
    public void onStackedSpawnerBreak(BlockBreakEvent event) {
        if (event.isCancelled())
            return;

        Player player = event.getPlayer();

        if (!manager.validateSpawner(event.getBlock()))
            return;

        CreatureSpawner creatureSpawner = (CreatureSpawner) event.getBlock().getState();
        if (!LocUtil.canBreak(player, event.getBlock().getLocation()))
            return;

        ItemStack inHand = event.getPlayer().getItemInHand();
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE)
            if (inHand == null || inHand.getType() == Material.AIR || !inHand.hasItemMeta() || inHand.getItemMeta().getEnchantLevel(Enchantment.SILK_TOUCH) <= 0) {
                event.setCancelled(true);
                player.sendMessage(feature.prefix("&cYou need silk touch to mine a spawner."));
                return;
            }

        manager.handleBreaking(creatureSpawner, player, event);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onStackedSpawnerExplode(BlockExplodeEvent event) {
        for (int index = 0; index < event.blockList().size(); index++) {
            Block block = event.blockList().get(index);
            if (block.getType() == Material.MOB_SPAWNER) {
                StackedSpawner spawner = manager.getStackedSpawner(block.getLocation());

                if (spawner == null || spawner.getStackSize() <= 0) {
                    block.setType(Material.AIR);
                    event.blockList().remove(block);
                } else {
                    CreatureSpawner creatureSpawner = (CreatureSpawner) block.getState();
                    manager.handleBreakingExplode(creatureSpawner, "#Unknown");
                    block.setType(Material.AIR);
                    event.blockList().remove(index--);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onStackedSpawnerExplode(EntityExplodeEvent event) {
        for (int index = 0; index < event.blockList().size(); index++) {
            Block block = event.blockList().get(index);
            if (block.getType() == Material.MOB_SPAWNER) {
                StackedSpawner spawner = manager.getStackedSpawner(block.getLocation());
                if (spawner == null || spawner.getStackSize() <= 0) {
                    block.setType(Material.AIR);
                    event.blockList().remove(block);
                } else {
                    CreatureSpawner creatureSpawner = (CreatureSpawner) block.getState();
                    manager.handleBreakingExplode(creatureSpawner, "#" + event.getEntityType().name());
                    block.setType(Material.AIR);
                    event.blockList().remove(index--);
                }
            }
        }
    }

    @EventHandler
    public void onSpawnerBlowup(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Item))
            return;
        Item item = (Item) event.getEntity();
        if (!item.getItemStack().getType().equals(Material.MOB_SPAWNER))
            return;
        event.setCancelled(true);
    }
}
