package org.infusedpvp.inventorypets.pets.type.mythic;

import java.util.Arrays;
import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class KrakenPet extends InventoryPet implements Listener {
  public KrakenPet() {
    super("Kraken", "Kraken", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDY0YmRjNmY2MDA2NTY1MTFiZWY1OTZjMWExNmFhYjFkM2Y1ZGJhYWU4YmVlMTlkNWMwNGRlMGRiMjFjZTkyYyJ9fX0=");
    setDescription("Deal more damage to your foes while in water.");
    setPetTier(PetTier.MYTHIC);
    setType(PetType.PASSIVE);
    setCanMutate(true);
    setSkinIfMutated("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDVjOTk5ZGQxMmRkMWM4NjZmZGQwZWU5NGEzOTczNTMzNDI4Y2Q3MmQ5Mjk2YzYyNzI0ZjQyOTM2NWRhOGVlYiJ9fX0=");
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 50 &7- &f1.1x Damage", "&f51 ➟ 75 &7- &f1.2x Damage", "&f76 ➟ 100 &7- &f1.3x Damage");
  }
  
  public List<String> getMutatedBuffDisplay() {
    return Arrays.asList("&f101 ➟ 125 &7- &f1.45x Damage", "&f126 ➟ 150 &7- &f1.55x Damage");
  }
  
  public void applyPassiveEffect(Player player, int level) {
    if (!player.hasMetadata("krakenPet"))
      player.setMetadata("krakenPet", new FixedMetadataValue(PetsPlugin.getInstance(), MathUtil.scaleBetween(level, 1.1D, 1.55D, 1.0D, 150.0D)));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Player))
      return; 
    Player player = (Player)event.getDamager();
    if (!player.hasMetadata("krakenPet"))
      return; 
    Block block = player.getLocation().getBlock();
    if (block == null || !block.getType().name().contains("WATER"))
      return; 
    if (!event.getEntity().hasMetadata("immune_kraken")) {
      double multiplier = player.getMetadata("krakenPet").get(0).asDouble();
      event.setDamage(event.getDamage() * multiplier);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */