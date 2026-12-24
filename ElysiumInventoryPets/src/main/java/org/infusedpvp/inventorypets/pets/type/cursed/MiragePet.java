package org.infusedpvp.inventorypets.pets.type.cursed;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.EnumProtocolDirection;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import net.minecraft.server.v1_8_R3.NetworkManager;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityStatus;
import net.minecraft.server.v1_8_R3.PacketPlayOutNamedEntitySpawn;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import net.minecraft.server.v1_8_R3.PlayerInteractManager;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class MiragePet extends InventoryPet implements Listener {
  public MiragePet() {
    super("Mirage", "Mirage", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODhhODk5Y2MyMWM3YTc4MzM2NTY1ZWU4ZTc0NjQ2ZGQzZDU2Y2Y0ZTcxZDY4NGJiY2M5NjI5OWE4N2ZiYTcifX19");
    setPetTier(PetTier.CURSED);
    setType(PetType.ACTIVE);
    setDescription("Perform a magic trick fooling your opponents into a mirage of your dead body! While in this mirage, you will be able to deal -50% less damage to your opponent.");
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 180, 300, 1, 100);
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 25 &7- &f2-3 seconds", "&f26 ➟ 49 &7- &f3-4 seconds", "&f50 ➟ 99 &7- &f4 seconds", "&f100 ➟ &7- &f5 seconds &7& &f(100% Damage)");
  }
  
  public String getCooldownString() {
    return "3 - 5 Minutes";
  }
  
  public void applyActiveEffect(Player player, int level) {
    if (level != 100)
      player.setMetadata("half_damage", new FixedMetadataValue(PetsPlugin.getInstance(), true));

    EntityPlayer craft = ((CraftPlayer)player).getHandle();
    EntityPlayer fake = new EntityPlayer(craft.server, (WorldServer)craft.getWorld(), craft.getProfile(), new PlayerInteractManager(craft.world));

    fake.playerConnection = new PlayerConnection(craft.server, new NetworkManager(EnumProtocolDirection.CLIENTBOUND), fake) {};
    fake.setPositionRotation(craft.locX, craft.locY, craft.locZ, craft.yaw, craft.pitch);

    PacketPlayOutNamedEntitySpawn fakePlayer = new PacketPlayOutNamedEntitySpawn(fake);
    PacketPlayOutEntityStatus status = new PacketPlayOutEntityStatus(fake, (byte)3);
    PacketPlayOutEntityDestroy entityDestroy = new PacketPlayOutEntityDestroy(fake.getId());

    player.playSound(player.getLocation(), Sound.WITHER_SHOOT, 3.0F, 0.9F);
    Collection<Player> players = player.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).collect(Collectors.toList());

    players.forEach(player1 -> {
          (((CraftPlayer)player1).getHandle()).playerConnection.sendPacket(fakePlayer);
          (((CraftPlayer)player1).getHandle()).playerConnection.sendPacket(status);
        });

    players.removeIf(player1 -> (player1 == player));
    players.removeIf(player1 -> player1.hasMetadata("blindfoldStarItem"));
    players.forEach(player1 -> player1.hidePlayer(player));

    RunnableBuilder.bind(() -> players.forEach(player1 -> (((CraftPlayer)player1).getHandle()).playerConnection.sendPacket(entityDestroy))).runSyncLater(20L);

    RunnableBuilder.bind(() -> {
          if (player.hasMetadata("half_damage"))
            player.removeMetadata("half_damage", PetsPlugin.getInstance());
          players.forEach(player1 -> player1.showPlayer(player));
        }).runSyncLater(getTime(level) * 20L);
  }
  
  public int getTime(int level) {
    if (level == 100)
      return 5; 
    if (level > 50)
      return 4; 
    if (level > 25)
      return RandomUtil.getRandInt(3, 4); 
    return RandomUtil.getRandInt(2, 3);
  }
  
  @EventHandler
  public void onDamage(EntityDamageByEntityEvent event) {
    if (event.getDamager().hasMetadata("half_damage"))
      event.setDamage(event.getDamage() * 0.5D); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */