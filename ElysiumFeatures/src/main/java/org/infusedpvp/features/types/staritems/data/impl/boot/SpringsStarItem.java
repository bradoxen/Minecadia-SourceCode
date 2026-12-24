package org.infusedpvp.features.types.staritems.data.impl.boot;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class SpringsStarItem extends StarItem implements Listener {
    private final Map<UUID, Cooldown> springLockCooldowns = new HashMap<>();

    public SpringsStarItem() {
        super("Springs");
        setViewable(false);
        setUpdate(true);
        setUpdating(Collections.singletonList(new ItemBuilder(Material.IRON_BOOTS)));
    }

    public List<String> getBuffLore() {
        return Arrays.asList("+10% outgoing damage from Critical hits.", "Receive Jump Boost II after Pearling.", "Permanent Speed IV effect.", "Spring Lock ability.");
    }

    public String getLore() {
        return "Bounce past foes with the power of springs, making each step a springy escape!";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.IRON_BOOTS);
    }

    public MaterialList getApplyable() {
        return MaterialList.BOOTS;
    }

    public String getDisplayName() {
        return "&7&lS&f&lP&7&lR&f&lI&7&lN&f&lG&7&lS";
    }

    public void applyEquipEffect(Player user) {
        user.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 3));
        user.setMetadata("springsStarItem", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removePotionEffect(PotionEffectType.SPEED);
        user.removeMetadata("springsStarItem", FeaturesPlugin.getInstance());
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (isCritical(user))
            event.setDamage(event.getDamage() * 1.1D);
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        if (!RandomUtil.getChance(5.0D))
            return;
        Cooldown cooldown = this.springLockCooldowns.get(user.getUniqueId());
        if (cooldown != null && !cooldown.isOver())
            return;
        List<Player> players = user.getNearbyEntities(12.0D, 12.0D, 12.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> !FactionUtil.isAlly(player, user)).filter(player -> LocUtil.canPvp(player, player.getLocation())).collect(Collectors.toList());
        players.forEach(player -> {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&7&l* Spring Lock &7{0} ", user.getName()));
            player.setMetadata("springLock", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        });
        RunnableBuilder.bind(() -> players.forEach(player -> {
            if (player.hasMetadata("springLock"))
                player.removeMetadata("springLock", FeaturesPlugin.getInstance());
        })).runSyncLater(160L);
        user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&7&l* Spring Lock &7{0} ", user.getName()));
        this.springLockCooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(90, 120)));
    }

    @EventHandler
    public void onPearlLand(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof org.bukkit.entity.EnderPearl) || !(event.getEntity().getShooter() instanceof Player))
            return;
        Player player = (Player) event.getEntity().getShooter();
        if (player.hasMetadata("springsStarItem"))
            EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.JUMP, 60, 1));
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (isJump(player) && player.hasMetadata("springLock")) {
            Vector velocity = player.getVelocity();
            velocity.setY(0);
            player.setVelocity(velocity);
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&7&l* Spring Lock &7You are affected by Spring Lock."));
        }
    }

    public boolean isCritical(Player player) {
        boolean isFalling = (!player.isOnGround() && player.getFallDistance() > 0.0F);
        Material feetBlock = player.getLocation().getBlock().getType();
        boolean notInWater = (feetBlock != Material.WATER && feetBlock != Material.STATIONARY_WATER);
        boolean notSprinting = !player.isSprinting();
        return (isFalling && notInWater && notSprinting);
    }

    public boolean isJump(Player player) {
        return (player.getVelocity().getY() > 0.0D && !player.isOnGround());
    }
}


