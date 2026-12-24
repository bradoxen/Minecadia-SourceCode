package org.infusedpvp.inventorypets.pets.type.rare;

import java.util.Arrays;
import java.util.List;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.manager.ArcadeManager;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class CreeperPet extends InventoryPet {
  public CreeperPet() {
    super("Creeper", "Creeper", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjQyNTQ4MzhjMzNlYTIyN2ZmY2EyMjNkZGRhYWJmZTBiMDIxNWY3MGRhNjQ5ZTk0NDQ3N2Y0NDM3MGNhNjk1MiJ9fX0");
    setDescription("Create an explosion in a radius damaging players.");
    setPetTier(PetTier.RARE);
    setType(PetType.ACTIVE);
    setCanMutate(true);
    setSkinIfMutated("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjdlZmJlODE4NzhlOTNiZjNjYjUxMmI5NGMyMTY0MmFiNTgwYTNjOGIzNTU4Njk2NzRmZjhhMWM1N2Y0ZGQ4MSJ9fX0=");
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 45, 60, 1, 150);
  }
  
  public String getCooldownString() {
    return "45 - 60 seconds";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 25 &7- &f1 - 2 hearts (Radius of 2)", "&f26 ➟ 50 &7- &f2 - 3 hearts (Radius of 4)", "&f51 ➟ 75 &7- &f3 - 4 hearts (Radius of 6)", "&f76 ➟ 100 &7- &f4 - 5 hearts (Radius of 7)");
  }
  
  public List<String> getMutatedBuffDisplay() {
    return Arrays.asList("&f101 ➟ 125 &7- &f6 - 7 hearts (Radius of 8)", "&f126 ➟ 150 &7- &f7 - 8 hearts (Radius of 8)");
  }
  
  public void applyActiveEffect(Player player, int level) {
    player.getWorld().playSound(player.getLocation(), Sound.EXPLODE, 1.0F, 1.0F);
    double[] damageRange = { 1.0D, 2.0D };
    if (level > 125) {
      damageRange = new double[] { 7.0D, 8.0D };
    } else if (level > 100) {
      damageRange = new double[] { 6.0D, 7.0D };
    } else if (level > 75) {
      damageRange = new double[] { 4.0D, 5.0D };
    } else if (level > 50) {
      damageRange = new double[] { 3.0D, 4.0D };
    } else if (level > 25) {
      damageRange = new double[] { 2.0D, 4.0D };
    }

    ArcadeManager arcadeManager = FeatureManager.getInstance().getByClass(ArcadeFeature.class).getManager();

    for (Entity entity : player.getNearbyEntities(8.0D, 8.0D, 8.0D)) {
      if (!(entity instanceof Player))
        continue;

      Player other = (Player) entity;

      if (FactionUtil.isAlly(player, other))
        continue;

      if (!LocUtil.canPvp(other, other.getLocation()))
        continue;

      if (other.hasMetadata("lastRecentlyCreepered"))
        continue;

      if (other.hasMetadata("enforcer_mask_creeper"))
        continue;

      if(arcadeManager.isInArcade(player) && !arcadeManager.isInDarkZone(player)) {
        MatchInfo match = arcadeManager.getPlayerMatch(player);
        MatchInfo match2 = arcadeManager.getPlayerMatch(other);

        if(match != null && match2 != null) {
          if (!(match.getPlayer1().equals(match2.getPlayer1()) && match.getPlayer2().equals(match2.getPlayer2())) && !(match.getPlayer1().equals(match2.getPlayer2()) && match.getPlayer2().equals(match2.getPlayer1()))) {
            continue;
          }
        }
      }


      other.damage(0.5D, player);
      double newHealth = Math.max(Math.min(other.getHealth() - RandomUtil.getRandDouble(damageRange[0], damageRange[1]) * 2.0D, other.getMaxHealth()), 1.0D);
      other.setHealth(newHealth);
      other.setMetadata("lastRecentlyCreepered", new FixedMetadataValue(PetsPlugin.getInstance(), true));
      RunnableBuilder.bind(() -> other.removeMetadata("lastRecentlyCreepered", PetsPlugin.getInstance())).runSyncLater(100L);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */