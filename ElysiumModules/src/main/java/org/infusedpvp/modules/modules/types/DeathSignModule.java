package org.infusedpvp.modules.modules.types;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;

@ModuleInfo(getInternalName = "DEATH_SIGNS")
public class DeathSignModule extends Module implements Listener {
  private final String signName = StringUtil.color("&5Death Sign");
  
  private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MM/dd HH:mm:ss");
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onSignChange(SignChangeEvent event) {
    Block block = event.getBlock();
    if (!isDeathSign(block))
      return; 
    event.setCancelled(true);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onBlockBreak(BlockBreakEvent event) {
    Block block = event.getBlock();
    if (!isDeathSign(block))
      return; 
    BlockState blockState = block.getState();
    Player player = event.getPlayer();
    World world = player.getWorld();
    if (player.getGameMode() != GameMode.CREATIVE) {
      Sign sign = (Sign)blockState;
      world.dropItemNaturally(block.getLocation(), new ItemBuilder(Material.SIGN).name(this.signName).lore(sign.getLines()));
    } 
    event.setCancelled(true);
    block.setType(Material.AIR);
    blockState.update();
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onBlockPlace(BlockPlaceEvent event) {
    ItemStack stack = event.getItemInHand();
    BlockState state = event.getBlock().getState();
    if (state instanceof Sign && stack.hasItemMeta()) {
      ItemMeta meta = stack.getItemMeta();
      if (meta.hasDisplayName() && meta.getDisplayName().equals(this.signName)) {
        Sign sign = (Sign)state;
        List<String> lore = meta.getLore();
        int count = 0;
        for (String loreLine : lore) {
          if (count == 4)
            break; 
          sign.setLine(count++, loreLine);
        } 
        sign.update();
      } 
    } 
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onDeath(PlayerDeathEvent event) {
    if (RandomUtil.getChance(65.0D)) {
      ItemStack item = new ItemStack(Material.SKULL_ITEM, 1, (short)3);
      SkullMeta skullMeta = (SkullMeta)item.getItemMeta();
      skullMeta.setOwner(event.getEntity().getName());
      item.setItemMeta(skullMeta);
      event.getDrops().add(item);
    } 
    Player player = event.getEntity();
    Player killer = player.getKiller();
    if (killer == null)
      return; 
    ItemStack deathSign = getDeathSign(player.getName(), killer.getName());
    event.getDrops().add(deathSign);
  }
  
  private ItemStack getDeathSign(String playerName, String killerName) {
    return new ItemBuilder(Material.SIGN).name(this.signName).lore(ChatColor.LIGHT_PURPLE + playerName, ChatColor.WHITE + "slain by", ChatColor.LIGHT_PURPLE + killerName, ChatColor.ITALIC + Instant.now().atZone(ZoneId.of("America/New_York")).format(this.dateFormat));
  }
  
  private boolean isDeathSign(Block block) {
    BlockState blockState = block.getState();
    if (!(blockState instanceof Sign))
      return false; 
    String[] lines = ((Sign)blockState).getLines();
    return (lines.length > 0 && lines[1] != null && lines[1].equals(ChatColor.WHITE + "slain by"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */