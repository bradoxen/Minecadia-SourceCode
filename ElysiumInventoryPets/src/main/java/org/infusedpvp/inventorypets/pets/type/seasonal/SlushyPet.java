package org.infusedpvp.inventorypets.pets.type.seasonal;

import com.google.common.collect.ImmutableList;
import com.sk89q.worldguard.protection.flags.DefaultFlag;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.IBlockData;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutBlockChange;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class SlushyPet extends InventoryPet implements Listener {
  private final Map<Vector, BlockInfo> allInfo;
  
  public SlushyPet() {
    super("Slushy", "Slushy", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjcxNDNjNDUzZWRmYjJkYmMyOWQ1Mzg3YTY1YmU5ODlmNTQzOTc3ZDI1NzE2YWU3ZGUwYjI3YjIwOTllIn19fQ==");
    setPetTier(PetTier.SEASONAL);
    setType(PetType.ACTIVE);
    setDescription("Summons a brain freeze and slowness effect on the floor only to bring serious harm and confusion to your enemies.");
    this.allInfo = new HashMap<>();
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 60, 120, 1, 100);
  }
  
  public String getCooldownString() {
    return "1 - 2 minutes";
  }
  
  public List<String> getBuffDisplay() {
    return ImmutableList.of(" &f1 ➟ 15 &7- &f3x3 radius &7(5 seconds)", " &f16 ➟ 30 &7- &f4x4 radius &7(5 seconds)", " &f31 ➟ 50 &7- &f4x4 radius &7(7 seconds)", " &f51 ➟ 75 &7- &f5x5 radius &7(7 seconds)", " &f76 ➟ 99 &7- &f5x5 radius &7(9 seconds)", " &f100 &7- &f10x10 radius &7(10 seconds)");
  }
  
  public void applyActiveEffect(Player player, int level) {
    int radius = 2, time = 5;
    if (level == 100) {
      radius = 10;
      time = 7;
    } else if (level > 75) {
      radius = 5;
      time = 9;
    } else if (level > 50) {
      radius = 5;
      time = 7;
    } else if (level > 30) {
      radius = 4;
      time = 7;
    } else if (level > 15) {
      radius = 4;
    } 
    Map<Vector, BlockInfo> blockInfo = new HashMap<>();
    List<Player> effectedPlayers = new ArrayList<>();
    for (Vector vector : getVectors(player, radius)) {
      Block block = vector.toLocation(player.getWorld()).getBlock();
      blockInfo.put(vector, new BlockInfo(block, Material.getMaterial(block.getTypeId()), block.getData(), player, (level > 100)));
      for (Player packetPlayers : PlayerUtils.getNearbyPlayers(player.getLocation(), 25.0D, 25.0D, 25.0D)) {
        sendBlockChangePacket(packetPlayers, block, Material.PACKED_ICE, (byte)0);
        effectedPlayers.add(packetPlayers);
      } 
      block.setMetadata("slushyBlock", new FixedMetadataValue(PetsPlugin.getInstance(), true));
    } 
    this.allInfo.putAll(blockInfo);
    RunnableBuilder.bind(() -> 
        blockInfo.forEach((vector, info) -> {
            effectedPlayers.forEach(player1 -> sendBlockChangePacket(player, info.getBlock(), info.getType(), info.getData()));
            info.getBlock().removeMetadata("slushyBlock", PetsPlugin.getInstance());
            this.allInfo.remove(vector);
          })).runSyncLater(20L * time);
  }
  
  private void sendBlockChangePacket(Player player, Block block, Material material, byte data) {
    BlockPosition position = new BlockPosition(block.getX(), block.getY(), block.getZ());
    IBlockData blockData = net.minecraft.server.v1_8_R3.Block.getById(material.getId()).fromLegacyData(data);
    PacketPlayOutBlockChange packet = new PacketPlayOutBlockChange(((CraftWorld)block.getWorld()).getHandle(), position);
    packet.block = blockData;
    (((CraftPlayer)player).getHandle()).playerConnection.sendPacket(packet);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onEntityExplode(EntityExplodeEvent event) {
    if (this.allInfo.isEmpty())
      return; 
    event.blockList().removeIf(block -> (fromVector(block.getLocation().toVector()) != null));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onBlockExplode(BlockExplodeEvent event) {
    if (this.allInfo.isEmpty())
      return; 
    event.blockList().removeIf(block -> (fromVector(block.getLocation().toVector()) != null));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onMove(PlayerMoveEvent event) {
    if (this.allInfo.isEmpty())
      return; 
    Location to = event.getTo(), from = event.getFrom();
    if (to.getX() == from.getX() && to.getY() == from.getY() && to.getZ() == from.getZ())
      return; 
    Player player = event.getPlayer();
    if (!LocUtil.canPvp(player, player.getLocation()))
      return; 
    Vector vector = player.getLocation().getBlock().getRelative(BlockFace.DOWN).getLocation().toVector();
    BlockInfo blockInfo = fromVector(vector);
    if (blockInfo == null)
      return; 
    Player slusher = blockInfo.player;
    if (player.getUniqueId().equals(slusher.getUniqueId()))
      return; 
    if (FactionUtil.isAlly(slusher, player))
      return; 
    player.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 140, 4));
    if (player.getWalkSpeed() == 0.2F) {
      if (player.hasMetadata("freezeImmunity"))
        return; 
      player.setWalkSpeed(0.0F);
      RunnableBuilder.forPlugin(Enchants.getInstance()).with(() ->
          player.setWalkSpeed(0.2F))
        .runSyncLater(140L);
    } 
  }
  
  private BlockInfo fromVector(Vector vector) {
    return this.allInfo.get(vector);
  }
  
  private Set<Vector> getVectors(LivingEntity entity, int radius) {
    Location center = entity.getLocation().clone();
    Set<Vector> vectors = new HashSet<>();
    int cx = center.getBlockX(), cz = center.getBlockZ();
    int radiusSquared = radius * radius;
    for (int x = cx - radius; x <= cx + radius; x++) {
      for (int z = cz - radius; z <= cz + radius; z++) {
        if ((cx - x) * (cx - x) + (cz - z) * (cz - z) <= radiusSquared) {
          Location location = new Location(entity.getWorld(), x, 0.0D, z);
          location.setY(getHighestY(entity.getWorld(), x, z, center.getBlockY() + 3));
          if (isValidLocation(location))
            vectors.add(location.getBlock().getLocation().toVector()); 
        } 
      } 
    } 
    return vectors;
  }
  
  private int getHighestY(org.bukkit.World world, int x, int z, int startingY) {
    int i = startingY;
    while (i > 0) {
      Location location = new Location(world, x, i, z);
      Block block = location.getBlock();
      Material material = block.getType();
      if (material != Material.AIR && 
        material.isSolid() && !material.name().contains("ICE") && material != Material.MOB_SPAWNER && !material.name().contains("SIGN") && !(block.getState() instanceof org.bukkit.inventory.InventoryHolder) && !block.hasMetadata("changedBlock"))
        return i; 
      i--;
    } 
    return i;
  }
  
  private boolean isValidLocation(Location location) {
    if (Objects.requireNonNull(location.getBlock().getType()) == Material.BEDROCK)
      return false; 
    Set<ProtectedRegion> regions = LocUtil.getRegions(location);
    for (ProtectedRegion region : regions) {
      StateFlag.State state = (StateFlag.State)region.getFlag((Flag)DefaultFlag.PVP);
      if (state == StateFlag.State.DENY)
        return false; 
    } 
    return true;
  }
  
  public static class BlockInfo {
    private final Block block;
    
    private final Material type;
    
    private final byte data;
    
    private final Player player;
    
    private final boolean shiny;
    
    public Block getBlock() {
      return this.block;
    }
    
    public Material getType() {
      return this.type;
    }
    
    public byte getData() {
      return this.data;
    }
    
    public Player getPlayer() {
      return this.player;
    }
    
    public boolean isShiny() {
      return this.shiny;
    }
    
    public BlockInfo(Block block, Material type, byte data, Player player, boolean shiny) {
      this.block = block;
      this.type = type;
      this.data = data;
      this.player = player;
      this.shiny = shiny;
    }
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */