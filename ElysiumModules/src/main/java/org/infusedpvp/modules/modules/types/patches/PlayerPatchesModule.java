package org.infusedpvp.modules.modules.types.patches;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.Faction;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.ess3.api.events.teleport.TeleportWarmupEvent;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.material.MaterialData;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.utils.FactionUtils;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;

@ModuleInfo(getInternalName = "PLAYER_PATCHES")
public class PlayerPatchesModule extends Module implements Listener {
  private List<MaterialData> CANNOT_CRAFT;
  
  private List<Material> CANNOT_PLACE;
  
  private List<Material> DOOR_TYPES;
  
  private BlockFace[] COBBLE_MONSTER_FACES;
  
  private Set<Material> TRANSPARENT_MATERIALS;
  
  public void onStart() {
    this.CANNOT_CRAFT = ImmutableList.of(new MaterialData(Material.HOPPER), new MaterialData(Material.HOPPER_MINECART), new MaterialData(Material.STORAGE_MINECART), new MaterialData(Material.MINECART), new MaterialData(Material.BREWING_STAND), new MaterialData(Material.BREWING_STAND_ITEM), new MaterialData(Material.ARMOR_STAND), new MaterialData(Material.GOLDEN_APPLE, (byte)1), new MaterialData(Material.BOOK), new MaterialData(Material.WRITTEN_BOOK), new MaterialData(Material.BOOK_AND_QUILL), new MaterialData(Material.EMERALD_BLOCK), new MaterialData[0]);
    this.CANNOT_PLACE = ImmutableList.of(Material.WATER_LILY);
    this.DOOR_TYPES = ImmutableList.of(Material.WOODEN_DOOR, Material.ACACIA_DOOR, Material.BIRCH_DOOR, Material.IRON_DOOR, Material.JUNGLE_DOOR, Material.SPRUCE_DOOR, Material.WOOD_DOOR, Material.ACACIA_DOOR_ITEM, Material.BIRCH_DOOR_ITEM, Material.DARK_OAK_DOOR_ITEM, Material.JUNGLE_DOOR_ITEM, Material.SPRUCE_DOOR_ITEM, new Material[0]);
    this.COBBLE_MONSTER_FACES = new BlockFace[] { BlockFace.SELF, BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST };
    this.TRANSPARENT_MATERIALS = ImmutableSet.of(Material.AIR, Material.WATER, Material.STATIONARY_WATER, Material.LAVA, Material.STATIONARY_LAVA);
    Iterator<Recipe> iterator = Bukkit.recipeIterator();
    while (iterator.hasNext()) {
      Recipe recipe = iterator.next();
      switch (recipe.getResult().getType()) {
        case HOPPER:
        case BOOK:
        case WRITTEN_BOOK:
        case BOOK_AND_QUILL:
        case EMERALD_BLOCK:
          iterator.remove();
        case GOLDEN_APPLE:
          if (recipe.getResult().getData().getData() == 1)
            iterator.remove(); 
      } 
    } 
  }
  
  @EventHandler
  public void onSaddleHit(EntityDamageByEntityEvent event) {
    if (event.getDamager() instanceof Player && (event.getEntity() instanceof org.bukkit.entity.Horse || event.getEntity() instanceof org.bukkit.entity.Pig)) {
      Player player = (Player)event.getDamager();
      ItemStack hand = player.getItemInHand();
      if (!player.isOp() && hand != null && hand.getType().equals(Material.SADDLE)) {
        event.setCancelled(true);
        player.sendMessage(StringUtil.color("&b&lModules &8➼ &cYou are not allowed to put a saddle on this animal."));
      } 
    } 
  }
  
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onSaddle(PlayerInteractEntityEvent event) {
    Player player = event.getPlayer();
    ItemStack hand = player.getItemInHand();
    if (!player.isOp() && hand != null && hand.getType().equals(Material.SADDLE)) {
      Entity clickedEntity = event.getRightClicked();
      if (clickedEntity instanceof org.bukkit.entity.Horse || clickedEntity instanceof org.bukkit.entity.Pig) {
        event.setCancelled(true);
        player.sendMessage(StringUtil.color("&b&lModules &8➼ &cYou are not allowed to put a saddle on this animal."));
      } 
    } 
  }
  
  @EventHandler
  public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
    if (event.getRightClicked().getType() == EntityType.VILLAGER) {
      event.getPlayer().sendMessage(StringUtil.colorFormat("&b&lModules &8➼ &cYou cannot trade with villagers."));
      event.setCancelled(true);
    } 
  }
  
  @EventHandler
  public void onHorseMount(PlayerInteractEntityEvent event) {
    if (event.getRightClicked().getType().equals(EntityType.HORSE))
      event.setCancelled(true); 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onPrepareItemCraft(PrepareItemCraftEvent event) {
    ItemStack result = event.getRecipe().getResult();
    MaterialData resultingData = result.getData();
    if (this.CANNOT_CRAFT.contains(resultingData)) {
      event.getInventory().setResult(new ItemStack(Material.AIR));
      for (HumanEntity entity : event.getViewers()) {
        if (entity instanceof Player)
          entity.sendMessage(StringUtil.colorFormat("&b&lModules &8➼ &cYou cannot craft this item."));
      } 
    } else if (this.DOOR_TYPES.contains(result.getType())) {
      event.getInventory().setResult(new ItemBuilder(Material.FENCE_GATE).amount(Math.max(result.getAmount() / 2, 1)));
      for (HumanEntity entity : event.getViewers()) {
        if (entity instanceof Player)
          entity.sendMessage(StringUtil.colorFormat("&b&lModules &8➼ &cYou cannot craft doors. Only fence gates are allowed on here."));
      } 
    } 
  }
  
  @EventHandler
  public void onWither(EntitySpawnEvent e) {
    if (e.getEntity().hasMetadata("boss"))
      return; 
    if (e.getEntityType().equals(EntityType.WITHER) && !e.getEntity().getWorld().getName().contains("voyage"))
      e.setCancelled(true); 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onPlace(BlockPlaceEvent event) {
    Block block = event.getBlockPlaced();
    if (event.getPlayer().isOp())
      return; 
    if (this.CANNOT_PLACE.contains(block.getType())) {
      event.setCancelled(true);
      event.getPlayer().sendMessage(StringUtil.colorFormat("&b&lModules &8➼ &cYou cannot place this item."));
    } else if (this.DOOR_TYPES.contains(block.getType())) {
      event.setCancelled(true);
      event.getPlayer().sendMessage(StringUtil.colorFormat("&b&lModules &8➼ &cYou cannot place doors on here. Only fence gates are allowed."));
    } 
  }
  
  @EventHandler(priority = EventPriority.LOW)
  private void onDrop(PlayerDropItemEvent event) {
    ItemStack itemStack = event.getItemDrop().getItemStack();
    Player player = event.getPlayer();
    if (itemStack.getType().equals(Material.WRITTEN_BOOK) || itemStack.getType().equals(Material.BOOK_AND_QUILL)) {
      event.getItemDrop().remove();
      player.sendMessage(StringUtil.color("&b&lModules &8➼ &cThese have been disabled!"));
    } 
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  private void onBookPublish(PlayerEditBookEvent event) {
    if (event.getPlayer().isOp())
      return; 
    event.getPlayer().sendMessage(ChatColor.RED + "&b&lModules &8➼ What are you doing with a book?");
    event.setCancelled(true);
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  private void onBookPublish(PlayerInteractEvent event) {
    if (!event.getAction().name().contains("RIGHT"))
      return; 
    ItemStack itemStack = event.getItem();
    if (itemStack == null || itemStack.getType() != Material.BOOK_AND_QUILL)
      return; 
    if (event.getPlayer().isOp())
      return; 
    event.getPlayer().sendMessage(StringUtil.color("&b&lModules &8➼ &cWhat are you doing with a book?"));
    event.setCancelled(true);
  }
  
  @EventHandler(priority = EventPriority.LOW)
  private void onBreak(PlayerInteractEvent event) {
    if (event.getItem() != null) {
      ItemStack itemStack = event.getItem();
      if (itemStack.getType().equals(Material.INK_SACK) && itemStack.getData().getData() == 15) {
        event.setCancelled(true);
        return;
      } 
    } 
    Block block = event.getClickedBlock();
    if (block != null && block.getType().equals(Material.WATER_LILY))
      block.setType(Material.AIR); 
  }
  
  @EventHandler(priority = EventPriority.LOW)
  private void onJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    if (!player.hasPermission("essentials.gamemode.creative") && player.getGameMode().equals(GameMode.CREATIVE))
      player.setGameMode(GameMode.SURVIVAL); 
  }
  
  @EventHandler(priority = EventPriority.LOW)
  private void onSplash(PotionSplashEvent event) {
    ThrownPotion potion = event.getPotion();
    if (potion.getEffects().stream().anyMatch(it -> it.getType().equals(PotionEffectType.HARM)))
      event.setCancelled(true); 
  }
  
  private boolean generatesCobble(int id, Block b) {
    int mirrorID1 = (id == 8 || id == 9) ? 10 : 8;
    int mirrorID2 = (id == 8 || id == 9) ? 11 : 9;
    for (BlockFace face : this.COBBLE_MONSTER_FACES) {
      Block block = b.getRelative(face, 1);
      if (block.getType().getId() == mirrorID1 || block.getType().getId() == mirrorID2)
        return true; 
    } 
    return false;
  }
  
  private boolean cantCobble(Location location) {
    Faction factionAt = Board.getInstance().getFactionAt(new FLocation(location));
    return factionAt.isSystemFaction();
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onBoatPlace(PlayerInteractEvent event) {
    if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
      return; 
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (itemStack != null && (itemStack.getType() == Material.BOAT || itemStack.getType() == Material.MINECART)) {
      event.setCancelled(true);
    } else {
      Block block = event.getClickedBlock();
      Material material = block.getType();
      if (material == Material.BREWING_STAND)
        event.setCancelled(true); 
    } 
  }
  
  @EventHandler
  public void onTeleport(TeleportWarmupEvent event) {
    Player player = event.getTeleportee().getBase();
    if (player.hasPermission("group.galactic") || !isEnemyNearby(player)) {
      event.setDelay(0.0D);
      return;
    } 
    if (isEnemyNearby(player) && !LocUtil.canPvp(player, player.getLocation()))
      event.setDelay(0.0D); 
  }
  
  private boolean isEnemyNearby(Player player) {
    Faction faction = FactionUtils.getFactionAt(player.getLocation());
    List<Player> nearbyPlayers = PlayerUtils.getNearbyPlayers(player.getLocation(), 32.0D, 32.0D, 32.0D);
    for (Player near : nearbyPlayers) {
      if (!FactionUtils.isAtleastTruce(faction, FactionUtils.getFaction(near)))
        return true; 
    } 
    return false;
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onBedEnter(PlayerBedEnterEvent event) {
    event.setCancelled(true);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onConsume(PlayerItemConsumeEvent event) {
    if (event.getPlayer().isOp())
      return; 
    ItemStack itemStack = event.getItem();
    if (itemStack.getType() != Material.GOLDEN_APPLE)
      return; 
    if (itemStack.getData().getData() != 1)
      return; 
    event.setCancelled(true);
    event.getPlayer().sendMessage(StringUtil.color("&b&lModules &8➼ &cYou cannot eat God apples on here."));
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onBlockGlitchJump(BlockPlaceEvent event) {
    if (!event.isCancelled())
      return; 
    Player player = event.getPlayer();
    if (player.getGameMode() == GameMode.CREATIVE || player.getAllowFlight())
      return; 
    Block block = event.getBlockPlaced();
    if (!block.getType().isSolid() || block.getState() instanceof org.bukkit.block.Sign)
      return; 
    int playerY = player.getLocation().getBlockY();
    int blockY = block.getLocation().getBlockY();
    if (playerY > blockY) {
      Vector vector = player.getVelocity();
      vector.setX(-0.1D);
      vector.setZ(-0.1D);
      player.setVelocity(vector.setY(vector.getY() - 0.41999998688697815D));
    } 
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onPlayerRespawn(PlayerRespawnEvent event) {
    Player player = event.getPlayer();
    player.setMaxHealth(20.0D);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onMove(EntityDamageEvent event) {
    if (event.getCause() != EntityDamageEvent.DamageCause.VOID)
      return; 
    if (!(event.getEntity() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    if (player.getWorld().getName().toUpperCase().contains("VOYAGE"))
      return; 
    player.sendMessage(StringUtil.color("&b&lModules &8➼ &cYou were teleported back to spawn to avoid falling in the void. How did you get there in the first place?"));
    player.teleport(Bukkit.getWorld("world").getSpawnLocation());
    event.setCancelled(true);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onInteract(PlayerInteractEvent event) {
    if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
      return; 
    if (event.getMaterial() != Material.MONSTER_EGG)
      return; 
    Player player = event.getPlayer();
    EntityPlayer entityPlayer = ((CraftPlayer)player).getHandle();
    if (player.getLocation().getYaw() != entityPlayer.yaw || player.getLocation().getPitch() != entityPlayer.pitch)
      event.setCancelled(true); 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onClick(InventoryClickEvent event) {
    if (event.getClickedInventory() == null || event.getClickedInventory().getType() != InventoryType.ANVIL)
      return; 
    if (event.getRawSlot() != 2)
      return; 
    ItemStack itemStack = event.getCurrentItem();
    if (itemStack == null || !itemStack.hasItemMeta() || !itemStack.getItemMeta().hasLore())
      return; 
    for (String lore : itemStack.getItemMeta().getLore()) {
      String fixedLore = ChatColor.stripColor(lore.toLowerCase());
      if (fixedLore.contains("unrepairable")) {
        event.setCancelled(true);
        event.setResult(Event.Result.DENY);
        event.setCurrentItem(null);
        event.getWhoClicked().closeInventory();
        event.getWhoClicked().sendMessage(StringUtil.format("&b&lModules &8➼ &cThis item is unrepairable."));
        break;
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */