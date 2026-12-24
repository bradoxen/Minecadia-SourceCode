package org.infusedpvp.features.types.deadmanchest.boss;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;

public class MobHologramTask extends BukkitRunnable {
    private final Boss boss;

    private final LivingEntity entity;

    private final TextLine name;

    private final TextLine health;

    private final Hologram hologram;

    public MobHologramTask(Boss boss, LivingEntity entity) {
        this.boss = boss;
        this.entity = entity;
        this.hologram = HologramsAPI.createHologram(FeaturesPlugin.getInstance(), entity.getLocation().add(0.0D, entity.getEyeHeight() + 1.0D, 0.0D));
        this.name = this.hologram.appendTextLine(StringUtil.color(boss.getDisplayName()));
        this.health = this.hologram.appendTextLine(ProgressBarUtils.getProgressBar((int) entity.getHealth(), (int) entity.getMaxHealth(), 20, '■', ChatColor.GREEN, ChatColor.RED));
    }

    private void updateHealth() {
        this.health.setText(ProgressBarUtils.getProgressBar((int) this.entity.getHealth(), (int) this.entity.getMaxHealth(), 20, '■', ChatColor.GREEN, ChatColor.RED));
        this.hologram.teleport(this.entity.getLocation().add(0.0D, this.entity.getEyeHeight() + 1.0D, 0.0D));
    }

    public void run() {
        if (this.entity.isDead()) {
            this.hologram.delete();
            cancel();
        }
        updateHealth();
    }
}


