package org.infusedpvp.features.types.staritems.data.impl.helmet;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;
import org.infusedpvp.features.types.staritems.task.NitroParticleTask;

public class NitroStarItem extends StarItem implements Listener {
    private final Map<UUID, Cooldown> cooldowns;

    public NitroStarItem() {
        super("Nitro");
        this.cooldowns = new HashMap<>();
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Immune to Divine Immolation cooldown.", "Tactical Nuke ability.");
    }

    public String getLore() {
        return "Become one with the destruction and display a superb amount of blasting powder.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemStack(Material.TNT);
    }

    public MaterialList getApplyable() {
        return MaterialList.HELMET;
    }

    public String getDisplayName() {
        return "&c&lN&4&lI&c&lT&4&lR&c&lO";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("no_divine_cooldown", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("no_divine_cooldown", FeaturesPlugin.getInstance());
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (!RandomUtil.getChance(1.0D))
            return;

        Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
        if (cooldown != null && !cooldown.isOver())
            return;

        user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&4&l* Nitro Tactical Nuke &7{0} ", user.getName()));
        user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(entity -> entity instanceof Player).forEach(entity -> entity.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&4&l* Nitro Tactical Nuke &7{0} ", user.getName())));

        new NitroParticleTask(user).runTaskTimer(FeaturesPlugin.getInstance(), 0L, 5L);

        for (int i = 0; i < 5; i++) {
            TNTPrimed entity = (TNTPrimed) user.getWorld().spawnEntity(user.getLocation(), EntityType.PRIMED_TNT);
            entity.setFuseTicks(10);
            entity.setMetadata("thrownTnt", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            entity.setMetadata("player", new FixedMetadataValue(FeaturesPlugin.getInstance(), user.getUniqueId()));
        }

        user.getNearbyEntities(12.0D, 12.0D, 12.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> !FactionUtil.isAlly(player, user)).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(user::canSee).forEach(player -> player.damage(RandomUtil.getRandInt(14, 20)));
        this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(30, 50)));
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        if (event.getEntity().hasMetadata("thrownTnt"))
            event.setCancelled(true);
    }
}


 