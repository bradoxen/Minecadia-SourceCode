package org.infusedpvp.features.types.balloons.data.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;

public class SmokeBalloon extends Balloon implements Listener {
    public SmokeBalloon() {
        super("Smoke", ChatColor.DARK_GRAY);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Immune to /invsee.", "&8Smoke Bomb Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "&fBecome a warrior within the shadows, and fight your foes in secret!";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTg0YTY4ZmQ3YjYyOGQzMDk2NjdkYjdhNTU4NTViNTRhYmMyM2YzNTk1YmJlNDMyMTYyMTFiZTVmZTU3MDE0In19fQ==");
    }

    public String getDisplayName() {
        return "&8&lSmoke &7Balloon";
    }

    public void procAbility(Player user) {
        sendMessage(user, "Smoke Bomb");
        PetsPlugin.getInstance().getPetRegistry().getPets().forEach(pet -> pet.getCooldowns().remove(user.getUniqueId()));
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());

        players.removeIf(player -> (player == user));
        players.removeIf(player -> player.hasMetadata("blindfoldStarItem"));
        players.forEach(player -> player.hidePlayer(user));

        user.setMetadata("smokeBomb", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));

        RunnableBuilder.bind(() -> {
            user.removeMetadata("smokeBomb", FeaturesPlugin.getInstance());
            players.forEach(player -> player.showPlayer(user));
        }).runSyncLater(100L);
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("encryptedMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("encryptedMask", FeaturesPlugin.getInstance());
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager().hasMetadata("smokeBomb"))
            event.setCancelled(true);
    }
}


