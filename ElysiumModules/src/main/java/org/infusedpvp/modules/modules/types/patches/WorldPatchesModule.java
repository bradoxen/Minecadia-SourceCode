package org.infusedpvp.modules.modules.types.patches;

import com.google.common.collect.Lists;
import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import java.util.EnumSet;
import java.util.List;
import net.ess3.api.events.teleport.PreTeleportEvent;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Skull;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.utils.FactionUtils;
import org.infusedpvp.modules.utils.FlightUtils;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.StringUtil;

@ModuleInfo(getInternalName = "WORLD_PATCHES")
public class WorldPatchesModule extends Module implements Listener {
  private final EnumSet<Material> REDSTONE_MATERIALS = EnumSet.of(Material.REDSTONE, Material.REDSTONE_WIRE, Material.REDSTONE_TORCH_ON, Material.REDSTONE_TORCH_OFF, Material.DIODE_BLOCK_ON, Material.DIODE_BLOCK_OFF, Material.REDSTONE_COMPARATOR_ON, Material.REDSTONE_COMPARATOR_OFF, Material.LEVER, Material.STONE_BUTTON, Material.WOOD_BUTTON, Material.RAILS, Material.POWERED_RAIL, Material.DAYLIGHT_DETECTOR, Material.ACTIVATOR_RAIL, Material.TRIPWIRE, Material.TRIPWIRE_HOOK);
  private final List<Material> HOLLOW_MATERIALS = Lists.newArrayList(Material.STEP, Material.FENCE);

  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onBlockFromTo(BlockFromToEvent event) {
    Block block = event.getToBlock();
    if (block == null || !this.REDSTONE_MATERIALS.contains(block.getType()))
      return; 
    event.setCancelled(true);
  }

  @EventHandler
  public void onEntityCombust(EntityCombustEvent event) {
    if (event.getEntityType() == EntityType.DROPPED_ITEM) {
      Item droppedItem = (Item) event.getEntity();
      ItemStack itemStack = droppedItem.getItemStack();

      if (itemStack.getType() == Material.MOB_SPAWNER) {
        event.setCancelled(true);
      }
    }
  }
  
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void on(EntityChangeBlockEvent event) {
    int sandCount = 0;
    for (Entity entity : event.getBlock().getChunk().getEntities()) {
      if (entity.getType() == EntityType.FALLING_BLOCK)
        sandCount++; 
    } 
    int SAND_CHUNK_LIMIT = 4000;
    if (sandCount >= SAND_CHUNK_LIMIT)
      event.setCancelled(true); 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
  public void onWeatherChange(WeatherChangeEvent event) {
    if (event.toWeatherState())
      event.setCancelled(true); 
    event.getWorld().setWeatherDuration(0);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
  public void onThunderChange(ThunderChangeEvent event) {
    if (event.toThunderState())
      event.setCancelled(true); 
    event.getWorld().setThunderDuration(0);
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerInteractUnderBedrock(PlayerInteractEvent e) {
    if (e.getPlayer().getLocation().getY() < 0.0D && !e.getPlayer().isOp()) {
      e.setCancelled(true);
      e.setUseItemInHand(Event.Result.DENY);
      e.getPlayer().sendMessage(ChatColor.RED + "You cannot interact with the world at this location.");
    } 
  }
  
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onSetHome(PlayerCommandPreprocessEvent event) {
    Player player = event.getPlayer();
    FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
    Faction faction = Board.getInstance().getFactionAt(new FLocation(player.getLocation()));
    if (!player.hasPermission("infused.admin") && !FlightUtils.isInWhitelistedWorld(player) && !FactionUtils.isAtleastTruce(faction, fPlayer.getFaction()) && faction.isWarZone()) {
      String cmd = event.getMessage().toLowerCase();
      if (cmd.startsWith("/sethome") || cmd.startsWith("/esethome")) {
        player.sendMessage(StringUtil.color("&b&lModules &8➼ &cYou cannot set home in this territory."));
        event.setCancelled(true);
      } 
    } 
  }
  
  @EventHandler
  public void onPreTeleport(PreTeleportEvent event) throws Exception {
    Player player = event.getTeleportee().getBase();
    FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
    Location loc = event.getTarget().getLocation();
    Faction faction = Board.getInstance().getFactionAt(new FLocation(player.getLocation()));
    if (event.getTeleportee().getHome(loc) == null)
      return; 
    if (faction.isSystemFaction())
      return; 
    if (!player.hasPermission("infused.admin") && !FactionUtils.isAtleastTruce(faction, fPlayer.getFaction())) {
      player.sendMessage(StringUtil.color("&b&lModules &8➼ &cYou cannot teleport in this territory."));
      event.setCancelled(true);
    } 
  }
  
  private boolean isSafeLocation(Location location) {
    return (location.getBlock().getType().equals(Material.AIR) && location.getBlock().getRelative(BlockFace.UP).getType().equals(Material.AIR));
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onEnderpearlTeleport(PlayerTeleportEvent e) {
    if (e.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {
      Location to = e.getTo().clone();
      Location from = e.getFrom().clone();
      Player player = e.getPlayer();
      Block toBlock = to.clone().add(0.0D, 1.0D, 0.0D).getBlock();
      Block toAbove = toBlock.getLocation().add(0.0D, 1.0D, 0.0D).getBlock();
      if (to.getY() > from.getY()) {
        System.out.println("[AntiClip] toBlock=" + toBlock.getType() + " | toAbove=" + toAbove.getType());
        if (toBlock.getType().isSolid() && toAbove.getType().isSolid()) {
          System.out.println("[AntiClip] Allowing pearl since both blocks are solid");
          return;
        } 
        if (toBlock.getType().isSolid() && !toAbove.getType().isSolid()) {
          Location newLoc;
          if (!player.isFlying() && !player.getAllowFlight()) {
            System.out.println("[AntiClip] (newPatch v1) Adjusted Pearl Height (flight=false)");
            newLoc = to.clone().add(0.0D, -0.9D, 0.0D);
          } else {
            System.out.println("[AntiClip] (newPatch v1) Adjusted Pearl Height (flight=true)");
            newLoc = to.clone().add(0.0D, -1.5D, 0.0D);
            if (newLoc.getBlock().getType() != Material.AIR)
              newLoc = to.clone().add(0.0D, -1.0D, 0.0D); 
          } 
          e.setTo(newLoc);
          return;
        } 
        if (to.getBlock().getType() == Material.AIR && toBlock.getType().isSolid()) {
          e.setTo(to.add(0.0D, -0.5D, 0.0D));
          System.out.println("[AntiClip] (newPatch v2) Adjusted Pearl Height -0.5");
          return;
        } 
        return;
      } 
      System.out.println(toBlock.getType().name());
      System.out.println(toAbove.getType().name());
      if (to.getY() > from.getY()) {
        Location newLoc = to.clone();
        Bukkit.getLogger().info("to_upwards = " + newLoc + ", m:" + newLoc.getBlock().getType().name());
        newLoc.setY(Math.ceil(newLoc.getY()));
        if (isSolidBlock(newLoc) && !isSolidBlock(newLoc.clone().add(0.0D, 1.0D, 0.0D))) {
          Bukkit.getLogger().info("[AntiClip] Preventing (upwards) V-Clip teleport by " + e.getPlayer().getName() + " to " + e.getTo() + " (to_upwards:" + newLoc + ")");
          e.setCancelled(true);
          return;
        } 
        if (isSolidBlock(newLoc.clone().add(0.0D, 1.0D, 0.0D)) && !isSolidBlock(newLoc)) {
          Bukkit.getLogger().info("[AntiClip] Preventing (upwards_v2) V-Clip teleport by " + e.getPlayer().getName() + " to " + e.getTo() + " (to_upwards:" + newLoc + ")");
          e.setCancelled(true);
          return;
        } 
      } 
      if (isSolidBlock(to.add(0.0D, 1.0D, 0.0D)) || isSolidBlock(from.add(0.0D, 1.0D, 0.0D))) {
        if (to.getY() >= 256.0D && to.getBlock().getType() == Material.BEDROCK && (!isSolidBlock(from) || from.getBlock().getType() == Material.BEDROCK))
          return; 
        if (to.getY() > 3.0D && player.getItemInHand().getType() == Material.ENDER_PEARL && player.getLocation().distance(to) < 5.0D)
          return; 
        Bukkit.getLogger().info("[AntiClip] Preventing V-Clip teleport by " + e.getPlayer().getName() + " to " + e.getTo());
        e.setCancelled(true);
      } 
    } 
  }
  
  private boolean isSolidBlock(Location l) {
    return (l.getBlock().getType() != Material.AIR && !this.HOLLOW_MATERIALS.contains(l.getBlock().getType()));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onPlayerInteract(PlayerInteractEvent event) {
    if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
      return; 
    Player player = event.getPlayer();
    BlockState state = event.getClickedBlock().getState();
    if (state instanceof Skull) {
      Skull skull = (Skull)state;
      if (skull.hasMetadata("trophyBlock"))
        return; 
      String display = (skull.getSkullType() == SkullType.PLAYER && skull.hasOwner()) ? skull.getOwner() : ("a " + WordUtils.capitalizeFully(skull.getSkullType().name()));
      player.sendMessage(StringUtil.colorFormat("&6&l[!] &7This is the head of {0}.", display));
    } 
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onPearlTeleport(PlayerTeleportEvent event) {
    if (event.getCause() != PlayerTeleportEvent.TeleportCause.ENDER_PEARL)
      return; 
    Location oldLoc = event.getFrom();
    Location newLoc = event.getTo();
    if (oldLoc.getWorld() != newLoc.getWorld()) {
      Logger.log("Cancelling " + event.getPlayer().getName() + "'s Pearl (Different Worlds) " + oldLoc.getWorld().getName() + " -? " + newLoc.getWorld().getName());
      event.setCancelled(true);
    } 
  }
  
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onWaterNether(PlayerInteractEvent event) {
    if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
      return; 
    ItemStack itemStack = event.getItem();
    if (event.getItem() == null || itemStack.getType() != Material.WATER_BUCKET)
      return; 
    World world = event.getClickedBlock().getWorld();
    if (world.getEnvironment() != World.Environment.NETHER)
      return; 
    Player player = event.getPlayer();
    Block block = event.getClickedBlock().getRelative(event.getBlockFace());
    if (itemStack.getType() == Material.WATER_BUCKET && LocUtil.canBreak(player, block.getLocation())) {
      if (itemStack.getAmount() > 1) {
        itemStack.setAmount(itemStack.getAmount() - 1);
        player.getInventory().addItem(new ItemStack(Material.BUCKET));
      } else {
        itemStack.setType(Material.BUCKET);
      } 
      event.setCancelled(true);
      if (!block.getType().isSolid())
        block.setType(Material.WATER); 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */