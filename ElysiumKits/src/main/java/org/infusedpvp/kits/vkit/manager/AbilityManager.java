package org.infusedpvp.kits.vkit.manager;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.vkit.VKitAbility;

public class AbilityManager {
  private final KitsPlugin kitsPlugin;
  
  private final Set<VKitAbility> vKitAbilities;
  
  public KitsPlugin getKitsPlugin() {
    return this.kitsPlugin;
  }
  
  public Set<VKitAbility> getVKitAbilities() {
    return this.vKitAbilities;
  }
  
  public AbilityManager(KitsPlugin kitsPlugin) {
    this.kitsPlugin = kitsPlugin;
    this.vKitAbilities = new HashSet<>();
  }
  
  public void registerAbility(VKitAbility ability) {
    this.vKitAbilities.add(ability);

    if (ability instanceof Listener)
      this.kitsPlugin.getServer().getPluginManager().registerEvents((Listener)ability, this.kitsPlugin);
  }
  
  public VKitAbility getByName(String name) {
    return this.vKitAbilities.stream()
      .filter(vKitAbility -> vKitAbility.getName().equals(name))
      .findFirst().orElse(null);
  }
  
  public VKitAbility getVKitFromItem(ItemStack item) {
    if (item == null || item.getType() == Material.AIR)
      return null;

    NBTItem nbtItem = new NBTItem(item);
    if (!nbtItem.hasKey("relicAbility"))
      return null;

    return getByName(nbtItem.getString("relicAbility"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */