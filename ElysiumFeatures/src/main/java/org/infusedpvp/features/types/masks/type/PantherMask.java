package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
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
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class PantherMask extends Mask implements Listener {
    public static Map<UUID, PantherData> datas = new HashMap<>();

    public PantherMask() {
        super("Panther", ChatColor.DARK_GRAY);
    }

    public String getOrigin() {
        return "Wakanda";
    }

    public String getDescription() {
        return "In life, death is not the end. It's more of a stepping off point. You reach out with both hands and you are led into a green veld where you can run forever.";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTdlMDJiNDI5YzhjZTRmZmZkZWQ4MTkxNjU1NGZkM2RmYmI5MmQxNTc1ZTVmMmU0MWJkNTE1M2I1OGUxOCJ9fX0";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Absorb damage and release it in bursts periodically.");
    }

    public void applyEquipEffect(Player player) {
        datas.put(player.getUniqueId(), new PantherData());
    }

    public void applyUnequipEffect(Player player) {
        datas.remove(player.getUniqueId());
    }

    public void applyEffect(Player player, LivingEntity target, EntityDamageByEntityEvent event) {
        PantherData data = datas.get(player.getUniqueId());
        if (data.get() < 500.0D)
            return;
        player.setMetadata("pantherAbility", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        RunnableBuilder.bind(() -> player.removeMetadata("pantherAbility", FeaturesPlugin.getInstance())).runSyncLater(100L);
        data.reset();
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        PantherData data = datas.get(player.getUniqueId());
        data.set(data.get() + RandomUtil.getRandInt(1, 5));
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!event.getDamager().hasMetadata("pantherAbility"))
            return;
        event.setDamage(event.getDamage() * 1.1D);
    }

    public static class PantherData {
        private double damageTaken = 0.0D;

        public void set(double damageTaken) {
            this.damageTaken = damageTaken;
        }

        public double get() {
            return this.damageTaken;
        }

        public void reset() {
            this.damageTaken = 0.0D;
        }
    }
}


