package org.infusedpvp.enchants.util;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.PlayerUtils;

import java.util.List;

public class IndicatorUtil {
  public static void sendToNearbyPlayers(Player target, Location loc, double range, String text) {
    List<Player> nearby = PlayerUtils.getNearbyPlayers(loc, range, range, range);
//    if (!nearby.isEmpty())
//      sendToPlayers(target, nearby, text);
  }
  
//  public static void sendToPlayer(Player target, Player viewer, String text) {
//    sendToPlayers(target, Lists.newArrayList(viewer), text);
//  }
//
//  public static void sendToPlayers(Player target, List<Player> viewers, String text) {
//    for (final Player player : viewers) {
//      if (FeatureManager.getInstance().getByClass(NotificationFeature.class).isDisabledFor(player, NotificationType.DAMAGE_INDICATORS))
//        continue;
//      if (player == target)
//        continue;
//      double xOffset = getRandomOffset(0.5D);
//      double yOffset = getRandomOffset(0.5D) + 1.0D;
//      double zOffset = getRandomOffset(0.2D);
//      final EntityArmorStand armorStand = new EntityArmorStand((((CraftPlayer)target).getHandle()).world, target.getLocation().getX() + xOffset, target.getLocation().getY() - yOffset, target.getLocation().getZ() + zOffset);
//      armorStand.setGravity(false);
//      armorStand.setInvisible(true);
//      armorStand.setCustomNameVisible(true);
//      armorStand.setCustomName(StringUtil.color(text));
//      PacketPlayOutSpawnEntityLiving packet = new PacketPlayOutSpawnEntityLiving(armorStand);
//      (((CraftPlayer)player).getHandle()).playerConnection.sendPacket(packet);
//      RunnableBuilder.bind(new BukkitRunnable() {
//            public void run() {
//              PacketPlayOutEntityDestroy packet = new PacketPlayOutEntityDestroy(armorStand.getId());
//              (((CraftPlayer)player).getHandle()).playerConnection.sendPacket(packet);
//            }
//          }).runAsyncLater(15L);
//    }
//  }
  
  private static double getRandomOffset(double max) {
    return Math.random() * ((Math.random() > 0.5D) ? max : -max);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */