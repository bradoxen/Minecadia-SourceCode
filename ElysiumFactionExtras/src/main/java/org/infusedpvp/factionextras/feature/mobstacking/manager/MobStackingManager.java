package org.infusedpvp.factionextras.feature.mobstacking.manager;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.factionextras.feature.mobstacking.MobStackingFeature;
import org.infusedpvp.factionextras.feature.mobstacking.event.StackedEntityMergeEvent;
import org.infusedpvp.factionextras.feature.mobstacking.event.StackedEntityPostCreateEvent;
import org.infusedpvp.factionextras.feature.mobstacking.struct.StackedDrops;
import org.infusedpvp.factionextras.feature.mobstacking.struct.StackedEntity;
import org.infusedpvp.factionextras.feature.mobstacking.task.CleanUpTask;
import org.infusedpvp.factionextras.util.nms.NMS;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicEntities;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicEntities;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Getter
@Setter
public class MobStackingManager {

    private MobStackingFeature feature;
    private Map<String, Map<Entity, StackedEntity>> stackMap;
    private Int2ObjectMap<StackedEntity> intStackMap;
    private Random RANDOM = new Random();
    private boolean creatingStackedEntity;
    private CleanUpTask cleanUpTask;

    public MobStackingManager(MobStackingFeature feature) {
        this.feature = feature;
        intStackMap = new Int2ObjectOpenHashMap<>();
        stackMap = new HashMap<>();
        cleanUpTask = new CleanUpTask(feature, 600);
        cleanUpTask.runTaskTimerAsynchronously(feature.getMain(), 0L, 20L);
    }

    public void removeEntity(LivingEntity entity) {
        if (!stackMap.containsKey(entity.getWorld().getName()))
            return;
        if(!intStackMap.containsKey(entity.getEntityId())) {
            return;
        }
        (stackMap.get(entity.getWorld().getName())).remove(entity);
        intStackMap.remove(entity.getEntityId());
        entity.remove();
    }

    public void addEntity(LivingEntity entity, StackedEntity stackedEntity) {
        Map<Entity, StackedEntity> currents = stackMap.getOrDefault(entity.getWorld().getName(), new HashMap<>());
        currents.put(entity, stackedEntity);
        stackMap.put(entity.getWorld().getName(), currents);
        intStackMap.put(entity.getEntityId(), stackedEntity);
    }

    public StackedEntity getStackedEntity(LivingEntity livingEntity) {
        if (!stackMap.containsKey(livingEntity.getWorld().getName()))
            return null;
        return (stackMap.get(livingEntity.getWorld().getName())).getOrDefault(livingEntity, null);
    }

    public int calculateLooting(int level) {
        if (level == 0)
            return 0;
        int amount = (new Random()).nextInt(level + 2) - 1;
        if (amount < 0)
            amount = 0;
        return amount + 1;
    }

    public StackedDrops handleloot(EntityDeathEvent entityDeathEvent, LivingEntity livingEntity, int amount, int lootingTotal) {
        StackedDrops stackedDrops = new StackedDrops(new ArrayList<>(), 0);
        int xp = 0;
        List<ItemStack> drops = entityDeathEvent.getDrops();

        if (livingEntity instanceof IronGolem) {
            drops.removeIf(itemStack -> itemStack.getType().equals(Material.RED_ROSE));
        }
        if (livingEntity instanceof Ghast) {

            drops.clear();
            drops.add(new ItemStack(Material.DIAMOND));
        }
        if (livingEntity instanceof PigZombie) {
            drops.clear();
            drops.add(new ItemStack(Material.GOLD_INGOT));
        }

        if (livingEntity instanceof Creeper) {
            drops.clear();
            drops.add(new ItemStack(Material.TNT));
        }

        if (livingEntity instanceof Witch) {
            drops.clear();
            drops.add(new ItemStack(Material.DIAMOND));

        }

        if (livingEntity instanceof Villager) {
            drops.add(new ItemStack(Material.EMERALD));
        }

        for (ItemStack stack : drops) {
            stack.setAmount(stack.getAmount() * amount + calculateLooting(lootingTotal) * amount);
            stackedDrops.addDrop(stack);
        }
        if ((entityDeathEvent.getEntity().getKiller() != null) || entityDeathEvent.getEntity().getLastDamageCause() != null && entityDeathEvent.getEntity().getLastDamageCause().getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK))
            xp = entityDeathEvent.getDroppedExp();
        entityDeathEvent.getDrops().clear();
        stackedDrops.setXp(xp);
        return stackedDrops;
    }

    public boolean tryMergeEntity(Location location, Entity spawnedEntity) {
        for (Entity entity : location.getWorld().getNearbyEntities(location, 4, 4, 4)) {
            if (entity.getType() != spawnedEntity.getType())
                continue;
            Map<Entity, StackedEntity> stackMap = getStackMap().getOrDefault(location.getWorld().getName(), new HashMap<>());
            if (!stackMap.containsKey(entity))
                continue;
            if (stackMap.get(entity).canAddToStack(1)) {
                StackedEntity stackedEntity = stackMap.get(entity);
                StackedEntityMergeEvent stackedEntityMergeEvent = new StackedEntityMergeEvent(stackedEntity, entity.getLocation(), 1);
                Bukkit.getPluginManager().callEvent(stackedEntityMergeEvent);
                stackedEntity.addToStack(1);
                return true;
            }
        }
        return false;
    }

    public void createStackedEntity(Location stackBegin, EntityType entityType, int beginningAmount) {
        createStackedEntity(stackBegin, entityType, beginningAmount, false);
    }

    public void createStackedEntity(Location stackBegin, EntityType entityType, int beginningAmount, boolean exactLocation) {
        if (!stackMap.containsKey(stackBegin.getWorld().getName()))
            stackMap.put(stackBegin.getWorld().getName(), new HashMap<>());
        Entity stackTo = findEntitySpawnLocation(stackBegin, entityType, exactLocation);
        if (stackTo == null)
            return;
        StackedEntity stackedEntity = new StackedEntity(stackTo.getType(), (LivingEntity) stackTo, beginningAmount, Integer.MAX_VALUE, ((LivingEntity) stackTo).getMaxHealth());
        stackedEntity.setSpawnerLocation(stackBegin);
        StackedEntityPostCreateEvent postCreateEvent = new StackedEntityPostCreateEvent(stackedEntity);
        Bukkit.getPluginManager().callEvent(postCreateEvent);
        if (postCreateEvent.isCancelled()) {
            stackTo.remove();
            return;
        }

        (stackMap.get(stackTo.getWorld().getName())).put(stackTo, stackedEntity);
        intStackMap.put(stackTo.getEntityId(), stackedEntity);
    }

    private Entity findEntitySpawnLocation(Location stackBegin, EntityType entityType, boolean exactLocation) {
        double x = exactLocation ? stackBegin.getX() : (stackBegin.getX() + (RANDOM.nextDouble() - 0.5D) * 4.0D + 0.5D);
        double y = exactLocation ? stackBegin.getY() : (stackBegin.getY() + RANDOM.nextInt(3) - 1.0D);
        double z = exactLocation ? stackBegin.getZ() : (stackBegin.getZ() + (RANDOM.nextDouble() - 0.5D) * 4.0D + 0.5D);
        Entity stackTo = stackBegin.getWorld().spawnEntity(new Location(stackBegin.getWorld(), x, y, z), entityType);

        if (exactLocation) {
            return stackTo;
        }

        if (stackTo instanceof Zombie) {
            Zombie zombie = (Zombie) stackTo;
            if (zombie.getVehicle() != null) {
                zombie.getVehicle().remove();
                zombie.eject();
            }
            if (zombie.isBaby()) {
                zombie.setBaby(false);
            }
        }

        NMSMagicEntities magicEntities = NMS.getTheNMS().getMagicEntities();
        if (!magicEntities.canEntitySpawn((LivingEntity) stackTo)) {
            for (int i = 0; i < 3; i++) {
                x = stackBegin.getX() + (RANDOM.nextDouble() - RANDOM.nextDouble()) * 4.0D + 0.5D;
                y = stackBegin.getY() + RANDOM.nextInt(3) - 1.0D;
                z = stackBegin.getZ() + (RANDOM.nextDouble() - RANDOM.nextDouble()) * 4.0D + 0.5D;
                stackTo.teleport(new Location(stackTo.getWorld(), x, y, z));
                if (magicEntities.canEntitySpawn((LivingEntity) stackTo)) {
                    break;
                }
            }
            if (!magicEntities.canEntitySpawn((LivingEntity) stackTo)) {
                stackTo.remove();
                return null;
            }
        }

        return stackTo;
    }

    public int killAll() {
        AtomicInteger totalRemove = new AtomicInteger();
        for (String world : stackMap.keySet()) {
            List<StackedEntity> toRemove = new ArrayList<>(stackMap.get(world).values());
            Set<StackedEntity> removed = new HashSet<>();
            toRemove.forEach(z -> {
                z.getLivingEntity().remove();
                removed.add(z);
                totalRemove.getAndIncrement();
            });
        }
        stackMap.clear();
        intStackMap.clear();
        return totalRemove.get();
    }
}
