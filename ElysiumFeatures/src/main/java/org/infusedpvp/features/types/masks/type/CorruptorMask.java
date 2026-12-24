package org.infusedpvp.features.types.masks.type;

import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.Factions;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.MasksFeature;
import org.infusedpvp.features.types.masks.data.Mask;

public class CorruptorMask extends Mask implements Listener {
    private final Map<UUID, Cooldown> currentCooldowns;

    public CorruptorMask() {
        super("Corruptor", ChatColor.LIGHT_PURPLE);
        this.currentCooldowns = new HashMap<>();
    }

    public String getOrigin() {
        return "Xp43";
    }

    public String getDescription() {
        return "\"Power doesn't corrupt people, people corrupt power.\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjM4Mjg2ZjUzZjIyOGM0YTFiZGUxMTI1ZGYwNmUwMTA1YzFmNjJlM2U2MDlkNDMyNmIwMTcyYzJiNzU5NzE3ZSJ9fX0=";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Chance to block a player's enderpearl from landing.", "Deal 5% more damage to enemies outside of WarZone.");
    }

    public void applyEffect(Player player, LivingEntity target, EntityDamageByEntityEvent event) {
        FLocation location = new FLocation(target.getLocation());
        if (!Factions.getInstance().getWarZone().getAllClaims().contains(location))
            event.setDamage(event.getDamage() * 1.05D);
        Cooldown cooldown = this.currentCooldowns.get(target.getUniqueId());

        if ((cooldown == null || cooldown.isOver()) && RandomUtil.getChance(4.5D)) {
            target.setMetadata("no_pearl", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            RunnableBuilder.bind(() -> target.removeMetadata("no_pearl", FeaturesPlugin.getInstance())).runAsyncLater(120L);
        }
    }

    @EventHandler
    public void onPearlTeleport(PlayerTeleportEvent event) {
        if (event.getCause() != PlayerTeleportEvent.TeleportCause.ENDER_PEARL)
            return;

        Player player = event.getPlayer();

        if (!player.hasMetadata("no_pearl"))
            return;

        Cooldown cooldown = this.currentCooldowns.get(player.getUniqueId());

        if (cooldown != null && !cooldown.isOver())
            return;

        player.sendMessage(FeatureManager.getInstance().getByClass(MasksFeature.class).prefix("&cDue to a Corruptor Mask, your last pearl was cancelled."));
        event.setCancelled(true);

        this.currentCooldowns.put(player.getUniqueId(), new Cooldown(RandomUtil.getRandInt(25, 40)));
    }
}


