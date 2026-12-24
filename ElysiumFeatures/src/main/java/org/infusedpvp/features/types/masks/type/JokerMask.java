package org.infusedpvp.features.types.masks.type;

import com.rit.sucy.EnchantmentAPI;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class JokerMask extends Mask {
    public JokerMask() {
        super("Joker", ChatColor.DARK_PURPLE);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWM5NDMyM2ZkOTNiNzRkM2E3MjhkYmNmNjVjMzhjNTA4NmM2NWZjN2E5ZGRmMzI1YzZiZWY1OTE2YjEzYWExIn19fQ==";
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("jokerMask"))
            player.setMetadata("jokerMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("jokerMask", FeaturesPlugin.getInstance());
    }

    public void applyEffect(Player player, LivingEntity target, EntityDamageByEntityEvent event) {
        EnchantmentAPI.getEnchantment("Spinful Trickshot").applyEffect(player, target, 5, event);
    }

    public String getOrigin() {
        return "The Joker";
    }

    public String getDescription() {
        return "\"How about a magic trick? I’m going to make this pencil disappear!\"";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Spinful Trickshot Ability", "Reduced Balloon cooldown by 50%.");
    }
}


