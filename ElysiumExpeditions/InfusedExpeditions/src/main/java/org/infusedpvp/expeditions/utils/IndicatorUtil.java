package org.infusedpvp.expeditions.utils;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.server.v1_8_R3.EntityArmorStand;
import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityLiving;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;

public class IndicatorUtil {
  public static void sendToNearbyPlayers(LivingEntity target, Location loc, double range, String text) {
    List<Player> nearby = PlayerUtils.getNearbyPlayers(loc, range, range, range);
    if (!nearby.isEmpty()) {
      sendToPlayers(target, nearby, text);
    }
  }
  
  public static void sendToPlayer(LivingEntity target, Player viewer, String text) {
    sendToPlayers(target, Lists.newArrayList(viewer), text);
  }
  
  public static void sendToPlayers(LivingEntity target, List<Player> viewers, String text) {
    for (Player player : viewers) {
      if (FeatureManager.getInstance().getByClass(NotificationFeature.class).isDisabledFor(player, NotificationType.DAMAGE_INDICATORS))
        continue;

      if (player == target)
        continue;

      double xOffset = getRandomOffset(0.5D);
      double yOffset = getRandomOffset(0.5D) + 1.2D;
      double zOffset = getRandomOffset(0.2D);

      final EntityArmorStand armorStand = new EntityArmorStand(
          (((CraftEntity)target).getHandle()).world,
          target.getLocation().getX() + xOffset, 
          target.getLocation().getY() - yOffset, 
          target.getLocation().getZ() + zOffset
      );

      armorStand.setGravity(false);
      armorStand.setInvisible(true);
      armorStand.setCustomNameVisible(true);
      armorStand.setCustomName(StringUtil.color(text));

      PacketPlayOutSpawnEntityLiving packet = new PacketPlayOutSpawnEntityLiving(armorStand);
      (((CraftPlayer)player).getHandle()).playerConnection.sendPacket(packet);

      new BukkitRunnable() {
          public void run() {
            PacketPlayOutEntityDestroy destroyPacket = new PacketPlayOutEntityDestroy(armorStand.getId());
            (((CraftPlayer)player).getHandle()).playerConnection.sendPacket(destroyPacket);
          }
        }.runTaskLater(ExpeditionPlugin.getInstance(), 15L);
    } 
  }
  
  private static double getRandomOffset(double maxOffset) {
    return (Math.random() - 0.5D) * 2.0D * maxOffset;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */