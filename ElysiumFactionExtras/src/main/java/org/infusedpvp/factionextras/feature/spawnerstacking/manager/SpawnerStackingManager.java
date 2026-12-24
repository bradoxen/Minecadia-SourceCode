package org.infusedpvp.factionextras.feature.spawnerstacking.manager;

import de.dustplanet.util.SilkUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import net.coreprotect.CoreProtect;
import net.coreprotect.CoreProtectAPI;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.spawnerstacking.SpawnerStackingFeature;
import org.infusedpvp.factionextras.feature.spawnerstacking.config.SpawnerStacksConfig;
import org.infusedpvp.factionextras.feature.spawnerstacking.event.StackedSpawnerRemoveEvent;
import org.infusedpvp.factionextras.feature.spawnerstacking.struct.StackedSpawner;
import org.infusedpvp.factionextras.util.LocationAPI;
import org.infusedpvp.factionextras.util.nms.NMS;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Getter
@Setter
public class SpawnerStackingManager {

    private SpawnerStackingFeature feature;
    private volatile Map<Location, StackedSpawner> stackedMap;
    private List<StackedSpawner> toSync;
    private Method newSpawnerItem;
    private Method getCustomSpawnerName;
    private SilkUtil util;
    private CoreProtectAPI api;

    @SneakyThrows
    public SpawnerStackingManager(SpawnerStackingFeature feature) {
        this.feature = feature;
        stackedMap = new HashMap<>();
        toSync = Collections.synchronizedList(new LinkedList<>());
        util = SilkUtil.hookIntoSilkSpanwers();
        getCustomSpawnerName = util.getClass().getMethod("getCreatureName", String.class);
        newSpawnerItem = util.getClass().getMethod("newSpawnerItem", String.class, String.class, int.class, boolean.class);
        api = CoreProtect.getInstance().getAPI();
    }

    public EntityType getTypeFromStack(ItemStack stack) {
        return NMS.getTheNMS().getMagicItems().getSpawnerType(stack);
    }

    public boolean isStackedSpawner(CreatureSpawner creatureSpawner) {
        if (creatureSpawner == null)
            return false;
        return this.stackedMap.containsKey(creatureSpawner.getLocation());
    }

    public StackedSpawner getStackedSpawner(CreatureSpawner creatureSpawner) {
        return this.stackedMap.get(creatureSpawner.getLocation());
    }

    public boolean isStackedSpawner(Location location) {
        return this.stackedMap.containsKey(location);
    }

    public StackedSpawner getStackedSpawner(Location location) {
        return this.stackedMap.get(location);
    }

    public boolean validateSpawner(Block block) {
        return block.getState() instanceof CreatureSpawner;
    }

    public void disable() {
        for (StackedSpawner stackedSpawner : new ArrayList<>(toSync)) {
            SpawnerStacksConfig config = feature.getSpawnerStacksConfig();
            String toAdd = new LocationAPI(stackedSpawner.getLocation(), stackedSpawner.getSpawnedType(), stackedSpawner.getStackSize()).serialize();
            config.getConfig().set(stackedSpawner.getUuid().toString(), toAdd);
            config.save();
        }
        stackedMap.values().forEach(stackedSpawner -> stackedSpawner.getHologram().delete());
        this.stackedMap.clear();
    }

    public void loadData() {
        int amountLoad = 0;
        List<Location> toRemove = new ArrayList<>();
        Set<String> toRemoveKey = new HashSet<>();
        SpawnerStacksConfig config = feature.getSpawnerStacksConfig();
        for (String key : config.getConfig().getKeys(false)) {
            try {
                LocationAPI location = LocationAPI.deserialize(config.getString(key));
                Location toReturn = new Location(location.getWorld(), location.getX(), location.getY(), location.getZ());
                Block block = toReturn.getBlock();
                if (!validateSpawner(block)) {
                    toRemove.add(toReturn);
                    continue;
                }

                CreatureSpawner creatureSpawner = (CreatureSpawner) block.getState();
                EntityType toUse = location.getEntityType();
                int size = location.getAmount();
                if (creatureSpawner.getSpawnedType() != toUse) {
                    toUse = creatureSpawner.getSpawnedType();
                    size = 1;
                }

                StackedSpawner stackedSpawner = new StackedSpawner(toUse, size, toReturn, block, 500);
                stackedSpawner.setUuid(UUID.fromString(key));
                stackedSpawner.updateHologram();
                this.stackedMap.put(toReturn, stackedSpawner);
                amountLoad++;
            } catch (NullPointerException e) {
                toRemoveKey.add(key);
            }
        }
        toRemoveKey.forEach(this::removeDataConfig);
        toRemove.forEach(z -> removeStackedSpawner("Enforced Validator", z));
        System.out.println("Successfully loaded " + amountLoad + " Spawners.");
    }

    void removeDataConfig(String key) {
        SpawnerStacksConfig config = feature.getSpawnerStacksConfig();
        config.config.set(key, null);
        config.save();
    }

    public void saveData(StackedSpawner stackedSpawner) {
        AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        (new BukkitRunnable() {
            public void run() {
                if (stackedSpawner.getLocation().getBlock().getType() != Material.MOB_SPAWNER) {
                    removeStackedSpawner("Enforced Validator", stackedSpawner.getLocation());
                    atomicBoolean.set(true);
                }
            }
        }).runTask(FactionExtras.getInstance());
        if (atomicBoolean.get())
            return;
        LocationAPI api = new LocationAPI(stackedSpawner.getLocation(), stackedSpawner.getSpawnedType(), stackedSpawner.getStackSize());
        String toAdd = api.serialize();
        SpawnerStacksConfig config = feature.getSpawnerStacksConfig();
        config.config.set(stackedSpawner.getUuid().toString(), toAdd);
        config.save();
    }

    public StackedSpawner createStackedSpawner(Block block, EntityType entityType, int stackSize) {
        StackedSpawner stackedSpawner = new StackedSpawner(entityType, stackSize, block.getLocation(), block, 1000);
        if (stackedSpawner.getHologram() != null) {
            stackedSpawner.updateHologram();
        }
        (new BukkitRunnable() {
            public void run() {
                LocationAPI api = new LocationAPI(block.getLocation(), entityType, stackSize);
                String toSave = api.serialize();
                SpawnerStacksConfig config = feature.getSpawnerStacksConfig();
                config.config.set(stackedSpawner.getUuid().toString(), toSave);
                config.save();
                stackedMap.put(block.getLocation(), stackedSpawner);
            }
        }).runTask(FactionExtras.getInstance());
        return stackedSpawner;
    }

    private void removeStackedSpawner(String remover, Location location) {
        removeDataConfig(remover);
        StackedSpawner stackedSpawner = this.stackedMap.get(location);
        if (stackedSpawner != null && stackedSpawner.getHologram() != null) {
            stackedSpawner.getHologram().delete();
        }

        this.stackedMap.remove(location);
        this.toSync.remove(stackedSpawner);
        location.getBlock().setType(Material.AIR);
    }

    public List<CreatureSpawner> matchStack(Location location, int radius, EntityType toMatch) {
        List<CreatureSpawner> toReturn = new ArrayList<>();
        for (int minX = location.getBlockX() - radius; minX <= location.getBlockX() + radius; minX++) {
            for (int minY = location.getBlockY() - radius; minY <= location.getBlockY() + radius; minY++) {
                for (int minZ = location.getBlockZ() - radius; minZ <= location.getBlockZ() + radius; minZ++) {
                    if (minX != location.getBlockX() || minY != location.getBlockY() || minZ != location.getBlockZ()) {
                        Block block = location.getWorld().getBlockAt(minX, minY, minZ);
                        if (validateSpawner(block)) {
                            CreatureSpawner creatureSpawner = (CreatureSpawner) block.getState();
                            if (creatureSpawner.getSpawnedType() == toMatch)
                                toReturn.add(creatureSpawner);
                        }
                    }
                }
            }
        }
        return toReturn;
    }

    private void giveSpawnerItem(Player player, CreatureSpawner creatureSpawner) {
        giveSpawnerItem(player, creatureSpawner, 1);
    }

    private void giveSpawnerItem(Player player, CreatureSpawner creatureSpawner, int amount) {
        try {
            ItemStack spawnerItem = (ItemStack) this.newSpawnerItem.invoke(util, new Object[]{getProperForm(creatureSpawner.getSpawnedType()), null, 1, false});
            spawnerItem.setAmount(amount);
            ItemMeta spawnerItemMeta = spawnerItem.getItemMeta();
            spawnerItemMeta.setDisplayName(StringUtil.color(util.getCustomSpawnerName("null").replace("%creature%", this.getCustomSpawnerName.invoke(util, getProperForm(creatureSpawner.getSpawnedType())).toString())));
            spawnerItem.setItemMeta(spawnerItemMeta);
            for (int z = 0; z < amount; z += 64) {
                spawnerItem.setAmount(Math.min(64, amount - z));
                if (player.getInventory().firstEmpty() == -1) {
                    player.getWorld().dropItemNaturally(creatureSpawner.getLocation(), spawnerItem);
                } else {
                    player.getInventory().addItem(spawnerItem);
                }
            }
        } catch (InvocationTargetException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    private void giveSpawnerItem(Player player, EntityType entityType) {
        giveSpawnerItem(player, entityType, 1);
    }

    private void giveSpawnerItem(Player player, EntityType entityType, int amount) {
        try {
            ItemStack spawnerItem = (ItemStack) this.newSpawnerItem.invoke(util, new Object[]{getProperForm(entityType), null, 1, false});
            spawnerItem.setAmount(amount);
            ItemMeta spawnerItemMeta = spawnerItem.getItemMeta();
            spawnerItemMeta.setDisplayName(StringUtil.color(util.getCustomSpawnerName("null").replace("%creature%", this.getCustomSpawnerName.invoke(util, getProperForm(entityType)).toString())));
            spawnerItem.setItemMeta(spawnerItemMeta);
            for (int z = 0; z < amount; z += 64) {
                spawnerItem.setAmount(Math.min(64, amount - z));
                player.getInventory().addItem(spawnerItem);
            }
        } catch (InvocationTargetException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    private Object getProperForm(EntityType entityType) {
        return entityType.getName();
    }

    public void handleBreakingExplode(CreatureSpawner creatureSpawner, String breaker) {
        StackedSpawner stackedSpawner = isStackedSpawner(creatureSpawner) ? this.stackedMap.get(creatureSpawner.getLocation()) : createStackedSpawner(creatureSpawner.getBlock(), creatureSpawner.getSpawnedType(), 1);
        StackedSpawnerRemoveEvent stackedSpawnerRemoveEvent = new StackedSpawnerRemoveEvent(stackedSpawner, stackedSpawner.getStackSize(), null);
        Bukkit.getPluginManager().callEvent(stackedSpawnerRemoveEvent);
        if (stackedSpawnerRemoveEvent.isCancelled())
            return;
        int amountInStack = stackedSpawner.getStackSize();
        removeStackedSpawner(breaker.toLowerCase(), stackedSpawner.getLocation());
        int amountToDrop = 0;
        Random random = new Random();
        int chance = 50;
        for (int z = 0; z < amountInStack; z++) {
            if (chance >= random.nextInt(100) + 1)
                amountToDrop++;
        }
        try {
            ItemStack spawnerItem = (ItemStack) this.newSpawnerItem.invoke(util, new Object[]{getProperForm(stackedSpawner.getSpawnedType()), null, 1, false});
            ItemMeta spawnerItemMeta = spawnerItem.getItemMeta();
            spawnerItemMeta.setDisplayName(StringUtil.color(util.getCustomSpawnerName("null").replace("%creature%", this.getCustomSpawnerName.invoke(util, getProperForm(stackedSpawner.getSpawnedType())).toString())));
            spawnerItem.setItemMeta(spawnerItemMeta);
            for (int i = 0; i < amountToDrop; i += 64) {
                spawnerItem.setAmount(Math.min(64, amountToDrop - i));
                stackedSpawner.getLocation().getWorld().dropItemNaturally(stackedSpawner.getLocation(), spawnerItem);
            }
        } catch (InvocationTargetException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    private void handleRemoval(StackedSpawner stackedSpawner, Player player, int totalRemoval) {
        StackedSpawnerRemoveEvent stackedSpawnerRemoveEvent = new StackedSpawnerRemoveEvent(stackedSpawner, totalRemoval, player);
        Bukkit.getPluginManager().callEvent(stackedSpawnerRemoveEvent);
        if (stackedSpawnerRemoveEvent.isCancelled())
            return;
        if (stackedSpawner.removeFromStack(totalRemoval)) {
            removeStackedSpawner(player.getName(), stackedSpawner.getLocation());
        } else {
            queueSave(stackedSpawner);
        }
        giveSpawnerItem(player, stackedSpawner.getSpawnedType(), totalRemoval);
    }


    public void handleBreaking(CreatureSpawner creatureSpawner, Player player, BlockBreakEvent event) {
        event.setCancelled(true);
        StackedSpawner stackedSpawner = isStackedSpawner(creatureSpawner) ? this.stackedMap.get(creatureSpawner.getLocation()) : createStackedSpawner(creatureSpawner.getBlock(), creatureSpawner.getSpawnedType(), 1);
        int amount = (player.isSneaking()) ? stackedSpawner.getStackSize() : 1;
        StackedSpawnerRemoveEvent stackedSpawnerRemoveEvent = new StackedSpawnerRemoveEvent(stackedSpawner, amount, player);
        Bukkit.getPluginManager().callEvent(stackedSpawnerRemoveEvent);
        if (stackedSpawnerRemoveEvent.isCancelled())
            return;
        if (stackedSpawner.removeFromStack(amount)) {
            removeStackedSpawner(player.getName(), creatureSpawner.getLocation());
            player.sendMessage(feature.prefix("You have deleted this stack."));
        } else {
            api.logRemoval(player.getName() + " removed " + amount + "x (" + stackedSpawner.getStackSize() + ":" + StringUtils.capitalize(stackedSpawner.getSpawnedType().toString()) + ")", stackedSpawner.getLocation(), Material.MOB_SPAWNER, (byte) 0);
            player.sendMessage(feature.prefix("You have removed {0}x {1} from this stack.", amount, stackedSpawner.getSpawnedType().toString().replace("_", " ")));
            queueSave(stackedSpawner);
            stackedSpawner.updateHologram();
        }
        if (!player.getGameMode().equals(GameMode.CREATIVE))
            giveSpawnerItem(player, creatureSpawner, amount);
    }

    public void queueSave(StackedSpawner stackedSpawner) {
        if (this.toSync.contains(stackedSpawner))
            return;
        this.toSync.add(stackedSpawner);
    }

}
