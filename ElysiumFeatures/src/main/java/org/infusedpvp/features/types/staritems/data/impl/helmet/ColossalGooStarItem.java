package org.infusedpvp.features.types.staritems.data.impl.helmet;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;
import org.infusedpvp.features.types.staritems.task.ColossalRotTask;

public class ColossalGooStarItem extends StarItem implements Listener {
    private final Map<UUID, Cooldown> stickyCooldowns;

    private final Map<UUID, Cooldown> rotCooldowns;

    public ColossalGooStarItem() {
        super("Colossal_Goo");
        this.stickyCooldowns = new HashMap<>();
        this.rotCooldowns = new HashMap<>();
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Immune to Purge.", "Rot and Decay ability.", "Sticky Movement ability.");
    }

    public String getLore() {
        return "Obtain the power of the Colossal Namekian at the cost of terribly body odor. You should take a shower.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.SLIME_BLOCK);
    }

    public MaterialList getApplyable() {
        return MaterialList.HELMET;
    }

    public String getDisplayName() {
        return "&a&lColossal Goo";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("no_purge", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("no_purge", FeaturesPlugin.getInstance());
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (RandomUtil.getChance(1.0D)) {
            Cooldown cooldown = this.stickyCooldowns.get(target.getUniqueId());
            if (cooldown != null && !cooldown.isOver())
                return;

            target.setMetadata("colossal_gooed", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            RunnableBuilder.bind(() -> target.removeMetadata("colossal_gooed", FeaturesPlugin.getInstance())).runAsyncLater(60L);
            user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&a&l* Colossal Goo &7{0}", user.getName()));
            user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(Player.class::isInstance).forEach(ent -> ent.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&a&l* Colossal Goo &7{0}", user.getName())));
            this.stickyCooldowns.put(target.getUniqueId(), new Cooldown(RandomUtil.getRandInt(150, 180)));
        }

//        if (RandomUtil.getChance(1.0D)) {
//            Cooldown cooldown = this.rotCooldowns.get(target.getUniqueId());
//            if (cooldown != null && !cooldown.isOver())
//                return;
//
//            user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&a&l* Rot and Decay &7{0}", user.getName()));
//            user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(Player.class::isInstance).forEach(ent -> ent.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&a&l* Rot and Decay &7{0}", user.getName())));
//            this.rotCooldowns.put(target.getUniqueId(), new Cooldown(RandomUtil.getRandInt(150, 180)));
//            new ColossalRotTask(user).runTaskTimer(FeaturesPlugin.getInstance(), 0L, 2L);
//        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getPlayer().hasMetadata("colossal_gooed")) {
            event.getPlayer().sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cYou are currently struck by the &a&lColossal Goo&c."));
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemSwitch(PlayerItemHeldEvent event) {
        if (event.getPlayer().hasMetadata("colossal_gooed")) {
            event.getPlayer().sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cYou are currently struck by the &a&lColossal Goo&c."));
            event.setCancelled(true);
        }
    }
}


