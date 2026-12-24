package org.infusedpvp.enchants.struct;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import net.jodah.expiringmap.ExpiringMap;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutBlockChange;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.enchants.util.EffectUtil;
import org.infusedpvp.enchants.util.LocUtil;

public class ReliveTask extends BukkitRunnable {
  private final Player user;
  
  private final ExpiringMap<Vector, BlockData> locations;
  
  private final Set<Vector> changedBlocks = new HashSet<>();
  
  private final Map<Vector, Vector> flowerLocations = new HashMap<>();
  
  private final Material[] flowers = new Material[] { Material.YELLOW_FLOWER, Material.RED_ROSE };
  
  private int time;
  
  public ReliveTask(Player player) {
    this.user = player;
    this
      
      .locations = ExpiringMap.builder().expiration(200L, TimeUnit.MILLISECONDS).asyncExpirationListener((key, value) -> {
          Vector vector = (Vector)key;
          BlockData data = (BlockData)value;
          Location loc = vector.toLocation(this.user.getWorld());
          sendBlockChange(loc, data.getType(), data.getData());
          this.changedBlocks.remove(vector);
          Vector flowerLocation = this.flowerLocations.remove(vector);
          if (flowerLocation != null)
            sendBlockChange(flowerLocation.toLocation(this.user.getWorld()), Material.AIR, (byte)0); 
        }).build();
  }
  
  public void run() {
    if (this.time >= 80) {
      cancel();
      return;
    } 
    Chunk chunk = this.user.getLocation().getChunk();
    if (!chunk.isLoaded())
      chunk.load(); 
    for (Vector vector : getVectors(this.user, 6)) {
      Location loc = vector.toLocation(this.user.getWorld());
      Location flowerLocation = loc.clone().add(0.0D, 1.0D, 0.0D);
      sendBlockChange(loc, Material.GRASS, (byte)0);
      this.locations.put(vector, new BlockData(loc.getBlock().getType(), loc.getBlock().getData()));
      this.changedBlocks.add(vector);
      if (flowerLocation.getBlock().getType() == Material.AIR)
        spawnFlower(flowerLocation); 
    } 
    applyEffects();
    this.time++;
  }
  
  private Set<Vector> getVectors(Player player, int radius) {
    Location center = player.getLocation().clone();
    Set<Vector> vectors = new HashSet<>();
    int cx = center.getBlockX(), cz = center.getBlockZ();
    int radiusSquared = radius * radius;
    for (int x = cx - radius; x <= cx + radius; x++) {
      for (int z = cz - radius; z <= cz + radius; z++) {
        if ((cx - x) * (cx - x) + (cz - z) * (cz - z) <= radiusSquared) {
          Location location = new Location(player.getWorld(), x, 0.0D, z);
          location.setY(getHighestY(location.getWorld(), x, z, center.getBlockY() + 3));
          if (isValid(location.getBlock()))
            vectors.add(location.getBlock().getLocation().toVector()); 
        } 
      } 
    } 
    return vectors;
  }
  
  private boolean isValid(Block block) {
    return (block.getType() != Material.AIR && block.getType().isSolid() && !block.getType().name().contains("SLAB") && !block.getType().name().contains("STAIR") && !block.getType().name().contains("SIGN"));
  }
  
  private int getHighestY(World world, int x, int z, int startingY) {
    int i = startingY;
    while (i > 0) {
      Location location = new Location(world, x, i, z);
      Material material = location.getBlock().getType();
      if (material != Material.AIR && material.isSolid() && !material.name().contains("SIGN"))
        return i; 
      i--;
    } 
    return i;
  }
  
  private void spawnFlower(Location location) {
    if (location.getBlock().getType() == Material.AIR) {
      Material randomFlower = this.flowers[ThreadLocalRandom.current().nextInt(this.flowers.length)];
      sendBlockChange(location, randomFlower, (byte)0);
      this.flowerLocations.put(location.clone().add(0.0D, -1.0D, 0.0D).toVector(), location.toVector());
    } 
  }
  
  private void sendBlockChange(Location location, Material material, byte data) {
    PacketPlayOutBlockChange packet = new PacketPlayOutBlockChange(((CraftWorld)location.getWorld()).getHandle(), new BlockPosition(location.getBlockX(), location.getBlockY(), location.getBlockZ()));
    packet.block = net.minecraft.server.v1_8_R3.Block.getByCombinedId(material.getId() + (data << 12));
    for (Player player : Bukkit.getOnlinePlayers())
      (((CraftPlayer)player).getHandle()).playerConnection.sendPacket(packet);
  }
  
  private void applyEffects() {
    for (Player player : this.user.getWorld().getPlayers()) {
      if (LocUtil.canPvp(player, player.getLocation())) {
        Location playerLocation = player.getLocation();
        Block blockBelowPlayer = playerLocation.clone().subtract(0.0D, 1.0D, 0.0D).getBlock();
        Vector blockVector = blockBelowPlayer.getLocation().toVector();
        if (this.changedBlocks.contains(blockVector) && (
          player.equals(this.user) || FactionUtil.isAlly(this.user, player))) {
          boolean strength = player.getActivePotionEffects().stream()
            .filter(effect -> (effect.getType() == PotionEffectType.INCREASE_DAMAGE))
            .anyMatch(effect -> (effect.getAmplifier() <= 2));
          if (!player.hasPotionEffect(PotionEffectType.REGENERATION))
            EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.REGENERATION, 100, 1)); 
          if (strength || !player.hasPotionEffect(PotionEffectType.INCREASE_DAMAGE))
            EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 100, 2)); 
        } 
      } 
    } 
  }
  
  private class BlockData {
    private final Material type;
    
    private final byte data;
    
    public BlockData(Material type, byte data) {
      this.type = type;
      this.data = data;
    }
    
    public byte getData() {
      return this.data;
    }
    
    public Material getType() {
      return this.type;
    }
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */