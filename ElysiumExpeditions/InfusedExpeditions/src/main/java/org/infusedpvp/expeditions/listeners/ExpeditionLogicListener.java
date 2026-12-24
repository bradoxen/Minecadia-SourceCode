package org.infusedpvp.expeditions.listeners;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import com.rit.sucy.service.ENameParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.armorsets.events.PlayerArmorEquipEvent;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.SerializedItemStack;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.event.ExpeditionLeaveEvent;
import org.infusedpvp.expeditions.manager.ExpeditionManager;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.chest.ChestLocation;
import org.infusedpvp.expeditions.struct.chest.ChestStatus;
import org.infusedpvp.lootmanager.struct.Rarity;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RewardUtils;

public class ExpeditionLogicListener implements Listener {
  private final ExpeditionPlugin plugin;
  
  public ExpeditionLogicListener(ExpeditionPlugin plugin) {
    this.plugin = plugin;
  }
  
  @EventHandler
  public void onBlockInteract(PlayerInteractEvent event) {
    int amountToGive;
    ArrayList<Reward> toAdd;

    int i;

    if (event.getClickedBlock() == null || event.getClickedBlock().getType() == null)
      return;

    Block block = event.getClickedBlock();
    Player player = event.getPlayer();

    if (!block.hasMetadata("ExpChest"))
      return;

    String uuid = block.getMetadata("ExpChest").get(0).asString();
    UUID u = UUID.fromString(uuid);

    ChestLocation location = this.plugin.getExpeditionManager().getChestByUUID(u);
    if (location == null)
      return;

    if (player.isOp() && player.getGameMode() == GameMode.CREATIVE && player.isSneaking()) {
      PlayerUtils.sendMessage(player, ExpeditionPlugin.prefix("You have successfully broken a expedition chest."));
      location.getHologram().delete();

      for (Entity entity : location.getActiveMobs())
        entity.remove();

      this.plugin.getExpeditionManager().getLocations().remove(location);
      location.getLocation().getBlock().setType(Material.AIR);

      return;
    }

    event.setCancelled(true);

    switch (location.getStatus()) {
      case ATTACKING:
        PlayerUtils.sendMessage(player, ExpeditionPlugin.prefix("&cYou cannot claim the rewards until you have defeated the wave of mobs."));
        break;

      case CLAIMING:
        PlayerUtils.sendMessage(player, ExpeditionPlugin.prefix("&aYou have claimed the rewards for defeating the wave of creatures!"));
        amountToGive = RandomUtil.getRandInt(1, 3);

        if (player.hasPermission("group.infused")) {
          amountToGive += 2;
        } else if(player.hasPermission("group.exodus")) {
          amountToGive += 3;
        }

        toAdd = new ArrayList<>();
        for (i = 0; i < amountToGive; i++) {
          Reward reward2 = RewardUtils.getRandomReward(location.getTier().getLootTable().getActiveTable().getRewards());

          if (reward2.getMaxPulls() != -1) {
            while (reward2.getTimesPulled() == reward2.getMaxPulls())
              reward2 = RewardUtils.getRandomReward(location.getTier().getLootTable().getActiveTable().getRewards()); 
            reward2.setTimesPulled(reward2.getTimesPulled() + 1);
          }

          if (reward2.getRarity() == Rarity.LEGENDARY)
            Bukkit.broadcastMessage(ExpeditionPlugin.prefix("&f{0} &7has pulled a {1} &7from there expedition!", player.getName(), reward2.getItemStack().getItemMeta().getDisplayName()));

          toAdd.add(reward2);
        }

        ExpeditionManager expeditionManager = ExpeditionPlugin.getInstance().getExpeditionManager();
        expeditionManager.getFilterEnabled().putIfAbsent(player.getUniqueId(), false);


        if (expeditionManager.getToggledRewards().get(player.getUniqueId()) == null) {
          expeditionManager.getToggledRewards().put(player.getUniqueId(), new ArrayList<>());
          System.out.println("Added " + player.getUniqueId() + " to filter map as they did not exist.");
        }

        List<Reward> filteredRewards = new ArrayList<>(toAdd);

        if(expeditionManager.getFilterEnabled().get(player.getUniqueId())) {
          for (Reward reward : toAdd) {
            if (!expeditionManager.getToggledRewards().get(player.getUniqueId()).contains(reward.getItem())) {
              filteredRewards.remove(reward);
            }
          }
        }

        filteredRewards.forEach(reward -> {
          BinPlugin.getInstance().getBinManager().addItem(player, new CollectionItem(
                  CollectionType.EXPEDITION, System.currentTimeMillis(),
                  new SerializedItemStack(new ItemBuilder(reward.getItemStack()).amount(RandomUtil.getRandInt(reward.getMin(), reward.getMax()))).get()
          ));
        });

        player.sendMessage(ExpeditionPlugin.prefix("You have received {0} items in your expedition claim.", amountToGive));
        location.setLastTick(60);
        location.setStatus(ChestStatus.WAITING);
        location.updateHologram(true);
        break;

      case WAITING:
        PlayerUtils.sendMessage(player, ExpeditionPlugin.prefix("&cThis chest is still waiting for the next wave to spawn."));
        break;
    } 
  }
  
  @EventHandler
  public void onPlace(BlockPlaceEvent event) {
    Player player = event.getPlayer();
    ItemStack itemStack = event.getItemInHand();
    if (this.plugin.getExpeditionManager().isChestPlacer(itemStack) && player.isOp()) {
      PlayerUtils.sendMessage(player, ExpeditionPlugin.prefix("You have successfully placed a expedition chest."));
      ChestLocation loc = new ChestLocation(event.getBlockPlaced().getLocation(), this.plugin.getExpeditionManager().getFromMaterial(itemStack), UUID.randomUUID());
      this.plugin.getChestLocationsFile().writeChestToConfig(loc);
    } 
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    if (player.getWorld().getName().contains("exp")) {
      player.sendMessage(ExpeditionPlugin.prefix("&cYou have been teleported to spawn for logging out in an expedition."));
      event.getPlayer().teleport(Bukkit.getWorld("world").getSpawnLocation());
      ExpeditionLeaveEvent expeditionLeaveEvent = new ExpeditionLeaveEvent(player);
      Bukkit.getPluginManager().callEvent(expeditionLeaveEvent);
    } 
  }
  
  @EventHandler
  public void onArmorEquip(PlayerArmorEquipEvent event) {
    Player player = event.getPlayer();
    ItemStack item = event.getItemStack();
    if (item == null || item.getType() == Material.AIR || !player.getWorld().getName().contains("exp"))
      return; 
    NBTItem nbt = new NBTItem(item);
    if (nbt.hasKey("expeditionArmorSet") || nbt.hasKey("expeditionArmor"))
      return; 
    ItemMeta meta = item.getItemMeta();
    if (meta != null && meta.hasLore())
      for (String lore : meta.getLore()) {
        String name = ENameParser.parseName(lore);
        int level = ENameParser.parseLevel(lore);
        CustomEnchantment enchantment;
        if (name == null || level == 0 || !EnchantmentAPI.isRegistered(name) || EnchantType.fromName((enchantment = EnchantmentAPI.getEnchantment(name)).name()) == null)
          continue; 
        enchantment.applyUnequipEffect(player, level);
      }  
  }
  
  @EventHandler
  public void onWorldChange(PlayerChangedWorldEvent event) {
    Player player = event.getPlayer();
    if (!player.getWorld().getName().contains("exp"))
      return; 
    for (ItemStack item : player.getInventory().getArmorContents()) {
      if (item == null || item.getType() == Material.AIR)
        return; 
      NBTItem nbt = new NBTItem(item);
      if (nbt.hasKey("expeditionArmorSet") || nbt.hasKey("expeditionArmor"))
        return; 
      ItemMeta meta = item.getItemMeta();
      if (meta != null && meta.hasLore())
        for (String lore : meta.getLore()) {
          String name = ENameParser.parseName(lore);
          int level = ENameParser.parseLevel(lore);
          CustomEnchantment enchantment;
          if (name == null || level == 0 || !EnchantmentAPI.isRegistered(name) || EnchantType.fromName((enchantment = EnchantmentAPI.getEnchantment(name)).name()) == null)
            continue; 
          enchantment.applyUnequipEffect(player, level);
        }  
    } 
  }
  
  @EventHandler
  public void onPlayerDeath(PlayerDeathEvent event) {
    Player player = event.getEntity();
    Player killer = event.getEntity().getKiller();

    if (!ExpeditionPlugin.getInstance().getExpeditionManager().getInExpeditions().containsKey(player.getUniqueId()))
      return;

    ExpeditionTier tier = ExpeditionTier.fromName((ExpeditionPlugin.getInstance().getExpeditionManager().getInExpeditions().get(player.getUniqueId())).values().stream().findFirst().get());

    if (tier == ExpeditionTier.EXPEDITION_TIER_VI) {
      List<CollectionItem> items = BinPlugin.getInstance().getBinManager().getFromType(player, CollectionType.EXPEDITION);

      killer.sendMessage(ExpeditionPlugin.prefix("Due to killing {0}, their {1} expedition items have been put in your claim.", player.getName(), items.size()));
      player.sendMessage(ExpeditionPlugin.prefix("&cDue to dying to {0} whilst in expeditions, they have been given your items.", killer.getName()));

      items.forEach(collectionItem -> {
            BinPlugin.getInstance().getBinManager().getFromType(player, CollectionType.EXPEDITION).remove(collectionItem);
            BinPlugin.getInstance().getBinManager().getFromType(player, CollectionType.EXPEDITION).add(collectionItem);
          });
    }

    ExpeditionLeaveEvent expeditionLeaveEvent = new ExpeditionLeaveEvent(player);
    ExpeditionPlugin.getInstance().getExpeditionManager().removePlayerFromExpeditions(player);

    Bukkit.getPluginManager().callEvent(expeditionLeaveEvent);
    player.sendMessage(ExpeditionPlugin.prefix("&cYou have been removed from the expedition for dying."));
  }
  
  @EventHandler
  public void onWorldChangeEvent(PlayerChangedWorldEvent event) {
    Player player = event.getPlayer();

    if (!ExpeditionPlugin.getInstance().getExpeditionManager().getInExpeditions().containsKey(player.getUniqueId()))
      return;

    if (event.getFrom().getName().contains("exp") && !player.getWorld().getName().contains("exp")) {
      ExpeditionLeaveEvent expeditionLeaveEvent = new ExpeditionLeaveEvent(player);
      Bukkit.getPluginManager().callEvent(expeditionLeaveEvent);
      ExpeditionPlugin.getInstance().getExpeditionManager().removePlayerFromExpeditions(player);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */