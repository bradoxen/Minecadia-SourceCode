package org.infusedpvp.features.types.balloons.data.impl;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.EntityEffect;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.staritems.StarItemFeature;

public class CandyCaneBalloon extends Balloon implements Listener {
    public CandyCaneBalloon() {
        super("Candy_Cane", ChatColor.RED);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Permanent Speed IV effect.", "&cSugar Rush Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "&fHarness the power of the sugary strength abilities that the candy cane can provide!";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjdjNzE0MGRhZDkwZTMwMWFhNThhNDY0Y2E4NDFjOTc4NWRjZTJlMGIzY2QyMjM3OGRkM2JiMGEzNWU3NDczYiJ9fX0=");
    }

    public String getDisplayName() {
        return "&c&lCandy &f&lCane &7Balloon";
    }

    public void procAbility(Player user) {
        sendMessage(user, "Sugar Rush");
        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.SPEED, 140, 4));
        user.setMetadata("candyCaneBalloon", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        RunnableBuilder.bind(() -> user.removeMetadata("candyCaneBalloon", FeaturesPlugin.getInstance())).runSyncLater(200L);
    }

    public void applyEquipEffect(Player user) {
        user.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 3), true);
    }

    public void applyUnequipEffect(Player user) {
        user.removePotionEffect(PotionEffectType.SPEED);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        if (!player.hasMetadata("candyCaneBalloon"))
            return;
        double finalDamage = event.getFinalDamage();
        double playerHealth = player.getHealth();
        if (finalDamage < playerHealth)
            return;
        if (!(event.getDamager() instanceof Player))
            return;
        Player damager = (Player) event.getDamager();
        ItemStack itemStack = damager.getItemInHand();
        boolean crimsonMask = (damager.hasMetadata("crimson_phoenix") && RandomUtil.getChance(25.0D));
        boolean roverSword = (itemStack != null && itemStack.getType() != Material.AIR && new NBTItem(itemStack).getString("armorSet").equalsIgnoreCase("rover") && damager.hasMetadata("rover_set"));
        boolean amethystSet = damager.hasMetadata("soulReaper");
        boolean gravityBalloon = (damager.hasMetadata("gravityBalloon") && RandomUtil.getChance(25.0D));
        if (gravityBalloon) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &9&lGravity &7Balloon&c, Your phoenix was blocked.", damager.getName()));
            return;
        }
        if (crimsonMask) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &d&lGalaxy Mask&c, Your phoenix was blocked.", damager.getName()));
            return;
        }
        if (roverSword) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &f&lRover Weapon&c, Your phoenix was blocked.", damager.getName()));
            return;
        }
        if (amethystSet) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &8&lSoul Reaper&c, Your phoenix was blocked.", damager.getName()));
            return;
        }
        event.setCancelled(true);
        sendMessage(player, "Sugar Rush Phoenix");
        player.setHealth(player.getMaxHealth());
        player.playEffect(EntityEffect.WOLF_HEARTS);
    }
}


