package org.infusedpvp.factionextras.feature.mobstacking.struct;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.mobstacking.MobStackingFeature;
import org.infusedpvp.factionextras.feature.mobstacking.manager.MobStackingManager;
import org.infusedpvp.factionextras.util.nms.NMS;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicEntities;
import org.infusedpvp.features.FeatureManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class StackedEntity {
    private static final String CUSTOM_NAME_FORMAT = "&5&l{0}x {1}";
    private final EntityType entityType;
    private final int max;
    private final Map<String, Object> stackedEntityMetadata;
    private final double maxHealth;
    private LivingEntity livingEntity;
    private int stackAmount;
    private boolean allowAI = false;
    private Location spawnerLocation;

    public StackedEntity(EntityType entityType, LivingEntity livingEntity, int stackAmount, int max, double maxHealth) {
        this.entityType = entityType;
        this.livingEntity = livingEntity;
        this.stackAmount = stackAmount;
        this.max = max;
        this.stackedEntityMetadata = new HashMap<>();
        this.maxHealth = maxHealth;
        NMS.getTheNMS().getMagicEntities().setMobAI(this.livingEntity, false);
        overrideBehavior(livingEntity);
        this.livingEntity.setCustomNameVisible(true);
        this.livingEntity.setCanPickupItems(false);
        this.livingEntity.setCustomName(StringUtil.colorFormat(CUSTOM_NAME_FORMAT, stackAmount, entityType.toString().replace("_", " ")));
        this.livingEntity.setMaxHealth(maxHealth);
        this.livingEntity.setHealth(maxHealth);
        updateAmountTag(this.stackAmount);
    }

    public boolean canAddToStack(int totalAdded) {
        return (totalAdded + this.stackAmount <= this.max);
    }

    public boolean addToStack(int totalAdded) {
        this.stackAmount += totalAdded;
        if (this.stackAmount > this.max) {
            this.stackAmount = this.max;
            return false;
        }
        this.livingEntity.setCustomName(StringUtil.colorFormat(CUSTOM_NAME_FORMAT, stackAmount, entityType.toString().replace("_", " ")));
        updateAmountTag(this.stackAmount);
        return true;
    }

    public LivingEntity spawnNewEntity() {
        NMSMagicEntities magicEntities = NMS.getTheNMS().getMagicEntities();
        World world = this.livingEntity.getWorld();
        Location location = this.livingEntity.getLocation();
        Class<? extends LivingEntity> entityClass = (Class<? extends LivingEntity>) this.entityType.getEntityClass();

        LivingEntity spawn = magicEntities.spawnEntity(world, location, entityClass, CreatureSpawnEvent.SpawnReason.SPAWNER);
        if (spawn instanceof org.bukkit.entity.Zombie && spawn.getVehicle() != null) {
            spawn.getVehicle().remove();
            spawn.eject();
        }
        return spawn;
    }


    public void removeAmountNatural(int amount) {
        if (this.stackAmount - amount >= 0) {
            this.stackAmount -= amount;
            if (this.stackAmount == 0) {
                remove();
            } else {
                MobStackingFeature mobStackingFeature = FeatureManager.getInstance().getByClass(MobStackingFeature.class);
                MobStackingManager mobStackingManager = mobStackingFeature.getManager();
                this.livingEntity.remove();
                mobStackingManager.removeEntity(livingEntity);
                livingEntity = spawnNewEntity();
                livingEntity.setCustomName(StringUtil.colorFormat(CUSTOM_NAME_FORMAT, stackAmount, entityType.toString().replace("_", " ")));
                livingEntity.setCustomNameVisible(true);
                this.livingEntity.setMaxHealth(this.maxHealth);
                this.livingEntity.setHealth(this.maxHealth);
                NMS.getTheNMS().getMagicEntities().setMobAI(this.livingEntity, false);
                updateAmountTag(this.stackAmount);
                mobStackingManager.addEntity(this.livingEntity, this);
            }
        } else {
            remove();
        }
    }

    public void removeOne() {
        removeAmountNatural(1);
    }

    public void remove() {
        FeatureManager.getInstance().getByClass(MobStackingFeature.class).getManager().removeEntity(livingEntity);
        this.livingEntity.remove();
        this.stackAmount = 0;
    }

    private void updateAmountTag(int amount) {
        NamespacedKey amountKey = new NamespacedKey(FactionExtras.getInstance(), "mob_amount");
        if (amount == -1) {
            this.livingEntity.getPersistentDataContainer().remove(amountKey);
            return;
        }
        PersistentDataContainer container = livingEntity.getPersistentDataContainer();
        container.set(amountKey, PersistentDataType.INTEGER, amount);
    }

    private void overrideBehavior(LivingEntity e) {
        if (this.allowAI)
            return;
        NMS.getTheNMS().getMagicEntities().setMobAI(e, false);
    }

}
