package org.infusedpvp.inventorypets.pets.type.cursed;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class CagePet extends InventoryPet {
  public static HashMap<UUID, List<Block>> cages = new HashMap<>();
  
  private final HashMap<UUID, Integer> cooldownTime = new HashMap<>();
  
  private final HashMap<UUID, BukkitRunnable> cooldownTask = new HashMap<>();
  
  private final HashMap<UUID, BukkitTask> damageTask = new HashMap<>();
  
  public CagePet() {
    super("Cage", "Cage", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTNiNGI2ZmYzZGZlZmU2N2I4MzliZGNiNzlkZTc3OTc0ZmJkOWViY2Q4MDNlMDk1MjQ3MGYxMmQ1ODNiNTk4MiJ9fX0=");
    setDescription("Summons a dimensional cage for a limited time.");
    setPetTier(PetTier.CURSED);
    setType(PetType.ACTIVE);
    setCanMutate(true);
    setSkinIfMutated("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjE0Njk3ZWU2ZmEzMjJmNjE5NTVmYjhiN2Y2YTNjODE4MmRjOTJjMDQ2NDhkZjA4NTFiYzJiOGNmMmVhYTk0YSJ9fX0=");
  }
  
  public static void removeCage(List<Block> list) {
    for (Block block : list)
      block.setType(Material.AIR); 
  }
  
  public String getCooldownString() {
    return "&f2 - 3 minutes";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 10 &7- &f3x3 cage", "&f11 ➟ 49 &7- &f5x5 cage", "&f50 ➟ 99 &7- &f7x7 cage", "&f100 &7- &f11x11 cage");
  }
  
  public List<String> getMutatedBuffDisplay() {
    return Arrays.asList("&f101 ➟ 125 &7- &fDamage Tick &7(-1 HP)", "&f126 ➟ 150 &7- &fDamage Tick &7(-2 HP)");
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 180, 120, 1, 100);
  }
  
  public void applyActiveEffect(Player player, int level) {
    int size;
    player.playSound(player.getLocation(), Sound.LAVA_POP, 1.1F, 1.0F);
    if (level >= 100) {
      size = 11;
    } else if (level >= 50) {
      size = 7;
    } else if (level >= 11) {
      size = 5;
    } else {
      size = 3;
    } 
    int[] ints = { size, (size == 3) ? (size + 2) : size, size };
    cage(player, (level > 100) ? Material.GOLD_BLOCK : Material.OBSIDIAN, Material.IRON_FENCE, (level > 100) ? Material.GOLD_BLOCK : Material.OBSIDIAN, size, size, size, 6, ints, level);
  }
  
  public void cage(final Player player, Material material, Material material2, Material material3, int n, int n2, int n3, int i, int[] array, final int level) {
    final UUID uniqueId = player.getUniqueId();
    Location location = player.getLocation();
    Location subtract = location.subtract(n2 / 2.0D, 1.0D, n / 2.0D);
    if (LocUtil.canPvp(player, location) && !this.cooldownTime.containsKey(uniqueId)) {
      final List<Block> generateCube = generateCube(subtract, array, material, material2, material3, level);
      cages.put(uniqueId, generateCube);
      this.cooldownTime.put(uniqueId, i);
      this.cooldownTask.put(uniqueId, new BukkitRunnable() {
            public void run() {
              Integer currentCooldown = CagePet.this.cooldownTime.get(uniqueId);
              if (currentCooldown == null) {
                cancel();
                return;
              } 
              CagePet.this.cooldownTime.put(uniqueId, currentCooldown - 1);
              if (currentCooldown - 1 <= 0) {
                CagePet.this.cooldownTime.remove(uniqueId);
                CagePet.this.cooldownTask.remove(uniqueId);
                CagePet.removeCage(generateCube);
                CagePet.cages.remove(uniqueId);
                if (level > 100) {
                  CagePet.this.stopDamageTask(uniqueId);
                  List<Block> playerCage = CagePet.cages.get(player.getUniqueId());
                  if (playerCage != null)
                    for (Block block : playerCage) {
                      if (block.hasMetadata("shinyCage"))
                        block.removeMetadata("shinyCage", PetsPlugin.getInstance());
                    }  
                } 
                cancel();
              } 
            }
          });
      this.cooldownTask.get(uniqueId).runTaskTimer(PetsPlugin.getInstance(), 20L, 20L);
      if (level > 100)
        this.damageTask.put(uniqueId, new DamageTask(player, level).runTaskTimer(PetsPlugin.getInstance(), 20L, 20L));
    } 
  }
  
  public List<Block> generateCube(Location location, int[] array, Material type, Material type2, Material type3, int level) {
    ArrayList<Block> list = new ArrayList<>();
    if (array.length == 3)
      for (int i = 0; i < array[0]; i++) {
        for (int j = 0; j < array[1]; j++) {
          for (int k = 0; k < array[2]; k++) {
            if (i == 0 || j == 0 || k == 0 || i == array[0] - 1 || j == array[1] - 1 || k == array[2] - 1) {
              Block block = location.clone().add(i, j, k).getBlock();
              if (block.getType().equals(Material.AIR)) {
                if (j == 0) {
                  block.setType(type3);
                } else if (j == array[1] - 1) {
                  block.setType(type);
                } else {
                  block.setType(type2);
                } 
                list.add(block);
              } 
              if (j == 0 && level > 100)
                block.setMetadata("shinyCage", new FixedMetadataValue(PetsPlugin.getInstance(), true));
            } 
          } 
        } 
      }  
    return list;
  }
  
  private Block getBlockBelowPlayer(Player player) {
    Location location = player.getLocation();
    int y = location.getBlockY();
    while (y >= 0) {
      Block block = location.getWorld().getBlockAt(location.getBlockX(), y, location.getBlockZ());
      Material material = block.getType();
      if (!isSkippable(material))
        return block; 
      y--;
    } 
    return null;
  }
  
  private boolean isSkippable(Material material) {
    return (material == Material.AIR || material == Material.WATER || material == Material.LAVA);
  }
  
  private void stopDamageTask(UUID playerId) {
    BukkitTask task = this.damageTask.remove(playerId);
    if (task != null)
      task.cancel(); 
  }
  
  private class DamageTask extends BukkitRunnable {
    private final Player player;
    
    private final int level;
    
    public DamageTask(Player player, int level) {
      this.player = player;
      this.level = level;
    }
    
    public void run() {
      if (!this.player.isOnline()) {
        cancel();
        return;
      } 
      for (Player players : PlayerUtils.getNearbyPlayers(this.player.getLocation(), 20.0D, 20.0D, 20.0D)) {
        if (players.equals(this.player))
          continue; 
        if (!LocUtil.canPvp(players, players.getLocation()))
          continue; 
        if (FactionUtil.isAlly(this.player, players))
          continue; 
        Block blockBelowPlayer = CagePet.this.getBlockBelowPlayer(players);
        if (blockBelowPlayer != null && blockBelowPlayer.hasMetadata("shinyCage")) {
          players.damage(0.0D);
          double damage = getDamageLevel(this.level);
          double currentHealth = players.getHealth();
          double newHealth = Math.max(currentHealth - damage, 1.0D);
          if (newHealth > 0.0D) {
            players.setHealth(newHealth);
            continue;
          } 
          players.setHealth(0.0D);
        } 
      } 
    }
    
    public double getDamageLevel(int level) {
      if (level >= 101 && level <= 125)
        return 2.0D; 
      if (level >= 126 && level <= 150)
        return 4.0D; 
      return 0.0D;
    }
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */