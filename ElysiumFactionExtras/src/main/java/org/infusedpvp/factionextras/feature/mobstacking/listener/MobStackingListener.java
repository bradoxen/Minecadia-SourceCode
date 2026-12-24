package org.infusedpvp.factionextras.feature.mobstacking.listener;

import com.massivecraft.factions.Faction;
import net.techcable.tacospigot.event.entity.SpawnerPreSpawnEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.mobstacking.MobStackingFeature;
import org.infusedpvp.factionextras.feature.mobstacking.event.StackedEntityCreateEvent;
import org.infusedpvp.factionextras.feature.mobstacking.event.StackedEntityDeathEvent;
import org.infusedpvp.factionextras.feature.mobstacking.event.StackedEntityMergeEvent;
import org.infusedpvp.factionextras.feature.mobstacking.struct.StackedDrops;
import org.infusedpvp.factionextras.feature.mobstacking.struct.StackedEntity;
import org.infusedpvp.factionextras.feature.spawnerstacking.SpawnerStackingFeature;
import org.infusedpvp.factionextras.feature.spawnerstacking.struct.StackedSpawner;
import org.infusedpvp.features.FeatureManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MobStackingListener implements Listener {

    private final MobStackingFeature feature;

    public MobStackingListener(MobStackingFeature feature) {
        this.feature = feature;
    }

    @EventHandler
    public void entitySpawnEvent(CreatureSpawnEvent event) {
        if (event.getEntity() instanceof ArmorStand) {
            return;
        }
        if (feature.getManager().isCreatingStackedEntity()) {
            return;
        }
        CreatureSpawnEvent.SpawnReason reason = event.getSpawnReason();
        if (reason != CreatureSpawnEvent.SpawnReason.SPAWNER) {
            return;
        }
        if (feature.getManager().tryMergeEntity(event.getLocation(), event.getEntity())) {
            return;
        }
        StackedEntityCreateEvent stackedEntityCreateEvent = new StackedEntityCreateEvent(event.getLocation(), event.getEntityType(), 1);
        Bukkit.getPluginManager().callEvent(stackedEntityCreateEvent);
    }


    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void spawnerPreSpawn(SpawnerPreSpawnEvent event) {
        EntityType entityType = event.getSpawnedType();
        Location loc = event.getLocation();
        CreatureSpawner creatureSpawner = (CreatureSpawner) loc.getBlock().getState();
        int amountToAdd = 2;
        SpawnerStackingFeature spawnerStackingFeature = FeatureManager.getInstance().getByClass(SpawnerStackingFeature.class);
        StackedSpawner stackedSpawner = spawnerStackingFeature.getManager().getStackedSpawner(creatureSpawner);

        if (spawnerStackingFeature.getManager().isStackedSpawner(creatureSpawner)) {
            amountToAdd = stackedSpawner.getStackSize() * 2;
        }

        Map<Entity, StackedEntity> stackMap = feature.getManager().getStackMap().getOrDefault(loc.getWorld().getName(), new HashMap<>());

        for (Entity entity : loc.getWorld().getNearbyEntities(loc, 16, 32, 16)) {
            if (entity.getType() != entityType) {
                continue;
            }
            StackedEntity stackedEntity = stackMap.get(entity);

            if (stackedEntity != null) {
                if (stackedEntity.canAddToStack(amountToAdd)) {
                    StackedEntityMergeEvent stackedEntityMergeEvent = new StackedEntityMergeEvent(stackedEntity, loc, amountToAdd);
                    Bukkit.getPluginManager().callEvent(stackedEntityMergeEvent);
                    stackedEntity.addToStack(amountToAdd);
                    event.setCancelled(true);
                    return;
                }

                if (stackedEntity.canAddToStack(1)) {
                    StackedEntityMergeEvent stackedEntityMergeEvent = new StackedEntityMergeEvent(stackedEntity, loc, amountToAdd);
                    Bukkit.getPluginManager().callEvent(stackedEntityMergeEvent);
                    stackedEntity.addToStack(amountToAdd);
                    break;
                }
            }
        }

        StackedEntityCreateEvent stackedEntityCreateEvent = new StackedEntityCreateEvent(loc, entityType, amountToAdd);
        Bukkit.getPluginManager().callEvent(stackedEntityCreateEvent);

        if (stackedEntityCreateEvent.isCancelled()) {
            return;
        }

        event.setCancelled(true);

        feature.getManager().createStackedEntity(loc, entityType, amountToAdd);
    }

    @EventHandler
    public void onFishingRod(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_ENTITY)
            return;
        if (!feature.getManager().getStackMap().containsKey(event.getPlayer().getWorld().getName()))
            return;
        if ((feature.getManager().getStackMap().get(event.getPlayer().getWorld().getName())).containsKey(event.getCaught()))
            event.setCancelled(true);
    }



    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Player) {
            return;
        }

        Player player = event.getEntity().getKiller();
        int lootingLevel = 0;

        if (player != null && player.getItemInHand() != null) {
            ItemMeta itemMeta = player.getItemInHand().getItemMeta();
            if (itemMeta != null) {
                lootingLevel = itemMeta.getEnchantLevel(Enchantment.LOOT_BONUS_MOBS);
            }
        }

        EntityDamageEvent lastDamageCause = event.getEntity().getLastDamageCause();
        if (lastDamageCause == null || lastDamageCause.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            lootingLevel = 0;
        }

        World world = event.getEntity().getWorld();
        String worldName = world.getName();

        if (!feature.getManager().getStackMap().containsKey(worldName)) {
            feature.getManager().getStackMap().put(worldName, new HashMap<>());
        }

        Map<Entity, StackedEntity> entityStackedEntityMap = feature.getManager().getStackMap().get(worldName);
        StackedEntity stackedEntity = entityStackedEntityMap.get(event.getEntity());

        if (stackedEntity == null) {
            return;
        }

        //this might work idk tho lol - retro
        EntityDamageEvent.DamageCause lastDamageCauseType = stackedEntity.getLivingEntity().getLastDamageCause().getCause();

        boolean dropAll = lastDamageCauseType == EntityDamageEvent.DamageCause.FALL || lastDamageCauseType == EntityDamageEvent.DamageCause.FIRE || lastDamageCauseType == EntityDamageEvent.DamageCause.LAVA || lastDamageCauseType == EntityDamageEvent.DamageCause.SUFFOCATION || lastDamageCauseType == EntityDamageEvent.DamageCause.CONTACT;

        StackedEntityDeathEvent stackedEntityDeathEvent;

        if (!dropAll) {
            stackedEntityDeathEvent = new StackedEntityDeathEvent(stackedEntity, lootingLevel, 1,
                    feature.getManager().handleloot(event, event.getEntity(), 1, lootingLevel), event);
            stackedEntity.removeOne();
        } else {
            stackedEntityDeathEvent = new StackedEntityDeathEvent(stackedEntity, 0, stackedEntity.getStackAmount(),
                    feature.getManager().handleloot(event, event.getEntity(), stackedEntity.getStackAmount(), lootingLevel), event);
            stackedEntity.removeAmountNatural(stackedEntity.getStackAmount());
        }

        Bukkit.getPluginManager().callEvent(stackedEntityDeathEvent);

        if (!event.getEntity().hasMetadata("nodrops")) {
            StackedDrops stackedDrops = stackedEntityDeathEvent.getStackedDrops();
            stackedDrops.dropAll(stackedEntity.getLivingEntity().getLocation());
        }
    }

    @EventHandler
    public void onMerge(StackedEntityMergeEvent event) {
        StackedEntity stackedEntity = event.getStackedEntity();
        EntityType entityType = stackedEntity.getEntityType();
        List<Entity> nearbyEntities = stackedEntity.getLivingEntity().getNearbyEntities(0.5D, 0.5D, 0.5D);

        for (Entity entity : nearbyEntities) {
            if (entity.getType() != entityType || !(entity instanceof LivingEntity)) {
                continue;
            }

            LivingEntity livingEntity = (LivingEntity) entity;
            StackedEntity existingStack = feature.getManager().getStackedEntity(livingEntity);

            if (existingStack == null && stackedEntity.canAddToStack(1)) {
                stackedEntity.addToStack(1);
                livingEntity.remove();
                continue;
            }

            if (stackedEntity.canAddToStack(1) && existingStack != null) {
                int stackAmount = existingStack.getStackAmount();

                if (stackedEntity.canAddToStack(stackAmount)) {
                    stackedEntity.addToStack(stackAmount);
                    feature.getManager().removeEntity(existingStack.getLivingEntity());
                }
            }
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if(event.getEntity() instanceof Player) {
            return;
        }
        if(!(event.getEntity() instanceof LivingEntity)) {
            return;
        }
        EntityDamageEvent.DamageCause cause = event.getCause();

        if(cause != EntityDamageEvent.DamageCause.FALL && cause != EntityDamageEvent.DamageCause.FIRE && cause != EntityDamageEvent.DamageCause.LAVA && cause != EntityDamageEvent.DamageCause.SUFFOCATION) {
            return;
        }
        LivingEntity livingEntity = (LivingEntity) event.getEntity();
        StackedEntity entity = FeatureManager.getInstance().getByClass(MobStackingFeature.class).getManager().getStackedEntity(livingEntity);
        if(entity != null) {
            event.setDamage(entity.getMaxHealth());
        }
    }
}
