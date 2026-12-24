package org.infusedpvp.features.types.balloons.data.impl;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.data.Balloon;

public class LoversBalloon extends Balloon implements Listener {
    public LoversBalloon() {
        super("Lovers", ChatColor.LIGHT_PURPLE);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("+2 Max Hearts.", "Immune to arrows.", "&dValentines Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "&fA symbol of love, floated to show affection between 2 hearts.";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2E3MDdlNzQxZmYyMjM0MzgwOTE2YzI2NWY2OThkODIyOThlYzNjMWIzMmI1YjA0ZGFjNDA3NmUxODA0MTlkMiJ9fX0=");
    }

    public String getDisplayName() {
        return "&d&lLovers &7Balloon";
    }

    public void procAbility(Player user) {
        sendMessage(user, "Valentines Ability");
        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.REGENERATION, 120, 5));
        EffectUtil.applyEffect(user, new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 160, 1));
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("loversBalloon", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        boolean leviathan = user.hasMetadata("levi");
        boolean santa = user.hasMetadata("santaMask");
        boolean vandalCrew = (user.hasMetadata("vandalCrew") || user.hasMetadata("hybridShard"));
        boolean colossal = user.hasMetadata("colossal");
        double bonusHealth = 0.0D;
        if (leviathan)
            bonusHealth += 8.0D;
        if (vandalCrew)
            bonusHealth += 4.0D;
        if (colossal)
            bonusHealth += 4.0D;
        if (santa)
            bonusHealth += 4.0D;
        user.setMaxHealth(24.0D + bonusHealth);
    }

    public void applyUnequipEffect(Player user) {
        user.setMaxHealth(20.0D);
        user.removeMetadata("loversBalloon", FeaturesPlugin.getInstance());
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        Entity damaged = event.getEntity();
        Entity damager = event.getDamager();
        if (damaged instanceof Player) {
            Player player = (Player) damaged;
            if (player.hasMetadata("loversBalloon") &&
                    damager instanceof org.bukkit.entity.Arrow)
                event.setCancelled(true);
        }
    }
}


 