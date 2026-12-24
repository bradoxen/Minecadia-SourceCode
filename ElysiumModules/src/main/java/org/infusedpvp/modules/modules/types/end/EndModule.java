package org.infusedpvp.modules.modules.types.end;

import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import com.rit.sucy.events.EnchantmentProcEvent;
import com.rit.sucy.service.ENameParser;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.modules.modules.types.end.data.EndBlockedCommandsConfig;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.MaterialUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.features.types.regions.events.EnterRegionEvent;
import org.infusedpvp.features.types.staff.manager.StaffManager;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;

@ModuleInfo(getInternalName = "END")
public class EndModule extends Module implements Listener {
  private EndBlockedCommandsConfig commandsConfig;
  
  public EndBlockedCommandsConfig getCommandsConfig() {
    return this.commandsConfig;
  }
  
  private final Map<UUID, Cooldown> deathbanned = new HashMap<>();
  
  public Map<UUID, Cooldown> getDeathbanned() {
    return this.deathbanned;
  }
  
  public String prefix(String string, Object... arguments) {
    return StringUtil.color("&d&lWarp End &8➼ &7") + StringUtil.colorFormat(string, arguments);
  }
  
  public void onStart() {
    this.commandsConfig = new EndBlockedCommandsConfig();
  }
  
  @EventHandler
  public void onRegionEnter(EnterRegionEvent event) {
    if (event.getRegionID().equals("end_exit")) {
      Player player = event.getPlayer();
      player.teleport(new Location(Bukkit.getWorld("world"), -55.0D, 103.0D, 102.0D));
      player.sendMessage(prefix("&7You have been teleported into the warzone."));
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onEnchantmentProc(EnchantmentProcEvent event) {
    if (!event.getPlayer().getWorld().getName().equals("world_the_end"))
      return; 
    Rarity highestRarity = Rarity.LEGENDARY;
    EnchantType enchantType = EnchantType.fromName(event.getEnchantment().name());
    if (enchantType == null)
      return; 
    Rarity rarity = enchantType.getRarity();
    if (rarity.ordinal() > highestRarity.ordinal())
      event.setCancelled(true); 
  }
  
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onTeleportEnd(PlayerTeleportEvent event) {
    Player player = event.getPlayer();
    if (!event.getTo().getWorld().getName().equals("world_the_end"))
      return; 
    Cooldown cooldown = this.deathbanned.get(player.getUniqueId());
    if (!event.isCancelled() && !player.isOp() && cooldown != null && !cooldown.isOver()) {
      event.setCancelled(true);
      event.setTo(event.getFrom());
      player.sendMessage(prefix("&cYou cannot teleport back to the end while deathbanned."));
      return;
    } 
    this.deathbanned.remove(player.getUniqueId());
    RunnableBuilder.bind(() -> {
          if (event.isCancelled())
            return; 
          Rarity highestRarity = Rarity.LEGENDARY;
          for (ItemStack itemStack : player.getInventory().getArmorContents()) {
            ItemMeta meta;
            if (itemStack != null && MaterialUtil.isArmor(itemStack) && (meta = itemStack.getItemMeta()) != null && meta.hasLore())
              for (String lore : meta.getLore()) {
                String name = ENameParser.parseName(lore);
                int level = ENameParser.parseLevel(lore);
                CustomEnchantment enchantment;
                EnchantType enchantType;
                if (name == null || level == 0 || !EnchantmentAPI.isRegistered(name) || (enchantType = EnchantType.fromName((enchantment = EnchantmentAPI.getEnchantment(name)).name())) == null)
                  continue; 
                Rarity rarity = enchantType.getRarity();
                if (rarity.ordinal() <= highestRarity.ordinal())
                  continue; 
                enchantment.applyUnequipEffect(player, level);
              }  
          } 
        }).runSyncLater(5L);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onToggleFlight(PlayerToggleFlightEvent event) {
    Player player = event.getPlayer();
    if (player.isOp())
      return; 
    if (!event.getPlayer().getWorld().getName().equals("world_the_end"))
      return; 
    event.setCancelled(true);
    player.sendMessage(prefix("&cYou cannot fly at warp end."));
    player.setAllowFlight(false);
  }
  
  @EventHandler
  public void onDeath(PlayerDeathEvent event) {
    if (event.getEntity().getWorld().getName().equals("world_the_end")) {
      this.deathbanned.put(event.getEntity().getUniqueId(), new Cooldown(300L));
      event.getEntity().sendMessage(prefix("&cYou have been death banned from warp end for 5 minutes!"));
    } 
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onCommand(PlayerCommandPreprocessEvent event) {
    if (!event.getPlayer().getWorld().getName().equals("world_the_end"))
      return; 
    Player player = event.getPlayer();
    String message = event.getMessage().toLowerCase();
    if (event.getPlayer().isOp())
      return; 
    if (StaffManager.getInstance().isInStaffMode(player))
      return; 
    for (String string : getCommandsConfig().getConfig().getStringList("commands")) {
      if (string.equals("*"))
        return; 
      if (string.endsWith("*")) {
        if (message.startsWith("/" + string.split("\\*")[0]) || message.equalsIgnoreCase("/" + string.split(" \\*")[0]))
          return; 
        continue;
      } 
      if (message.equalsIgnoreCase("/" + string))
        return; 
    } 
    player.sendMessage(prefix("&cYou cannot use that command whilst in warp end."));
    event.setCancelled(true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */