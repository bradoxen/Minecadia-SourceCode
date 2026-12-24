package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class TinkerMask extends Mask implements Listener {
    public TinkerMask() {
        super("Tinker", ChatColor.YELLOW);
    }

    public String getOrigin() {
        return "DaBaby";
    }

    public String getDescription() {
        return "\"You can't cheat the game. You can't cheat the grind. You get out what you put in at the end of the day.\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTUzN2Q4MzgyODcxMjUxNDgwYWJhNTYxMDhjOTQ2MzYwZWFjODg2ZDJlYTg1ODI3YmNlNDNkZGY0OGNjOTgxNyJ9fX0=";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Receive up to a 1.45x XP multiplier.");
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("siphonMask"))
            player.setMetadata("siphonMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("siphonMask", FeaturesPlugin.getInstance());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onExpChange(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        if (!player.hasMetadata("siphonMask"))
            return;
        double multi = RandomUtil.getRandDouble(1.0D, 1.45D);
        event.setAmount((int) (event.getAmount() * multi));
    }
}


