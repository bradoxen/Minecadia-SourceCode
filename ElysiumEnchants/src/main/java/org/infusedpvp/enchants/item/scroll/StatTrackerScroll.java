package org.infusedpvp.enchants.item.scroll;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.infusedpvp.commons.nbt.NBTItem;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.enchants.util.material.MaterialList;
import org.infusedpvp.enchants.util.material.MaterialUtil;

public class StatTrackerScroll extends ApplicableItem implements Listener {
  private static final Material BOOK_MATERIAL = Material.PAPER;
  
  private static final String ITEM_NAME = StringUtil.color("&8» &d&lStatistic Tracker Scroll &8«");
  
  private final Cache<UUID, TrackerData> trackerData;
  
  public StatTrackerScroll() {
    super("StatTracker");
    this.trackerData = CacheBuilder.newBuilder().expireAfterAccess(5L, TimeUnit.MINUTES).build();
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
          try {
            this.trackerData.cleanUp();
          } catch (Exception e) {}
        }).runAsyncTimer(6000L, 6000L);
  }
  
  private static TrackerData fromItemStack(ItemStack itemStack) {
    List<String> lore = itemStack.getItemMeta().getLore();
    int mobLoreLine = IntStream.range(0, lore.size()).filter(i -> lore.get(i).contains("Mob Kills")).findFirst().orElse(-1);
    if (mobLoreLine == -1)
      return null; 
    int playerLoreLine = IntStream.range(0, lore.size()).filter(i -> lore.get(i).contains("Player Kills")).findFirst().orElse(-1);
    int lastKilledLoreLine = IntStream.range(0, lore.size()).filter(i -> lore.get(i).contains("Last Killed")).findFirst().orElse(-1);
    String mobLine = StringUtil.strip(lore.get(mobLoreLine));
    String playerLine = StringUtil.strip(lore.get(playerLoreLine));
    int mobKills = Integer.parseInt(mobLine.substring(mobLine.indexOf(":") + 1, mobLine.indexOf("(")).trim());
    long mobDamage = Long.parseLong(mobLine.substring(mobLine.indexOf("(") + 1, mobLine.lastIndexOf(" ")).trim());
    int playerKills = Integer.parseInt(playerLine.substring(playerLine.indexOf(":") + 1, playerLine.indexOf("(")).trim());
    long playerDamage = Long.parseLong(playerLine.substring(playerLine.indexOf("(") + 1, playerLine.lastIndexOf(" ")).trim());
    return new TrackerData(mobKills, playerKills, mobDamage, playerDamage, mobLoreLine, playerLoreLine, lastKilledLoreLine);
  }
  
  public static StatTrackerScroll get() {
    return ItemManager.get(StatTrackerScroll.class);
  }
  
  public ItemStack createItem() {
    NBTItem item = new NBTItem(new ItemBuilder(BOOK_MATERIAL).name(ITEM_NAME).lore(" ", "&fUse this scroll to apply dimensional", "&ftracking powers to keep track of", "&fother beings you have slain.", " ").glow());
    item.setString("applicableItem", getName());
    return item.getItem();
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack != null && itemStack.getType() == BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equals(ITEM_NAME) && itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(0).equals(" ")));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    if (!MaterialList.MELEE_WEAPONS.hasMaterial(itemStack.getType())) {
      player.sendMessage(Enchants.prefix("&cThis can only be applied to weapons!"));
      return false;
    } 
    NBTItem item = new NBTItem(itemStack);
    if (item.hasNBTData() && item.hasKey("statTracker")) {
      player.sendMessage(Enchants.prefix("&cThis item already has a Stat Tracker Scroll applied!"));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    return false;
  }
  
  public boolean overridesApplication() {
    return true;
  }
  
  public void applyToItem(Player player, ItemStack itemStack, ItemStack cursor, InventoryClickEvent event) {
    if (!canApply(player, itemStack, cursor))
      return; 
    event.setCancelled(true);
    NBTItem nbtItem = new NBTItem(itemStack);
    nbtItem.setString("statTracker", UUID.randomUUID().toString());
    ItemStack updatedItem = nbtItem.getItem();
    ItemMeta itemMeta = updatedItem.getItemMeta();
    List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
    lore.add(StringUtil.color("&d&lStatistics"));
    lore.add(StringUtil.color(" &5• &dMob Kills: &f0 &7(0 dmg)"));
    lore.add(StringUtil.color(" &5• &dPlayer Kills: &f0 &7(0 dmg)"));
    lore.add(StringUtil.color(" &5• &dLast Killed: &fN/A"));
    itemMeta.setLore(lore);
    updatedItem.setItemMeta(itemMeta);
    event.getClickedInventory().setItem(event.getSlot(), updatedItem);
    if (cursor.getAmount() > 1) {
      cursor.setAmount(cursor.getAmount() - 1);
      player.setItemOnCursor(cursor);
    } else {
      player.setItemOnCursor(null);
    } 
    player.updateInventory();
    playSound(player, true);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Player))
      return; 
    if (!(event.getEntity() instanceof LivingEntity))
      return; 
    Player player = (Player)event.getDamager();
    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || !MaterialUtil.isWeapon(itemStack))
      return; 
    NBTItem item = new NBTItem(itemStack);
    if (!item.hasKey("statTracker"))
      return; 
    String uuidString = item.getString("statTracker");
    if (uuidString == null)
      return; 
    UUID uuid = UUID.fromString(uuidString);
    try {
      TrackerData data = this.trackerData.get(uuid, () -> fromItemStack(itemStack));
      if (data == null)
        return; 
      ItemMeta itemMeta = itemStack.getItemMeta();
      List<String> lore = itemMeta.getLore();
      boolean update = false;
      LivingEntity entity = (LivingEntity)event.getEntity();
      if (entity instanceof org.bukkit.entity.Monster) {
        update = true;
        double damage = event.getFinalDamage();
        if (entity.getHealth() - event.getFinalDamage() <= 0.0D)
          data.mobKills.incrementAndGet(); 
        lore.set(data.mobLoreLine, StringUtil.colorFormat(" &5• &dMob Kills: &f{0} &7({1} dmg)", data.mobKills.get(), data.mobDamage.addAndGet((int)damage)));
      } else if (entity instanceof Player) {
        update = true;
        double damage = event.getFinalDamage();
        if (entity.getHealth() - event.getFinalDamage() <= 0.0D) {
          data.playerKills.incrementAndGet();
          lore.set(data.lastKilledLoreLine, StringUtil.colorFormat(" &5• &dLast Killed: &f{0}", entity.getName()));
        } 
        lore.set(data.playerLoreLine, StringUtil.colorFormat(" &5• &dPlayer Kills: &f{0} &7({1} dmg)", data.playerKills.get(), data.playerDamage.addAndGet((int)damage)));
      } 
      if (update) {
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
      } 
    } catch (Exception ex) {
      if (ex instanceof IndexOutOfBoundsException)
        this.trackerData.invalidate(uuid); 
    } 
  }
  
  public void invalidate(ItemStack itemStack) {
    NBTItem item = new NBTItem(itemStack);
    if (!item.hasKey("statTracker"))
      return; 
    String uuidString = item.getString("statTracker");
    if (uuidString != null)
      try {
        UUID uuid = UUID.fromString(uuidString);
        this.trackerData.invalidate(uuid);
      } catch (Exception ex) {
        ex.printStackTrace();
      }  
  }
  
  private static class TrackerData {
    private final AtomicInteger mobKills;
    
    private final AtomicInteger playerKills;
    
    private final AtomicLong mobDamage;
    
    private final AtomicLong playerDamage;
    
    private final int mobLoreLine;
    
    private final int playerLoreLine;
    
    private final int lastKilledLoreLine;
    
    public TrackerData(int mobKills, int playerKills, long mobDamage, long playerDamage, int mobLoreLine, int playerLoreLine, int lastKilledLoreLine) {
      this.mobKills = new AtomicInteger(mobKills);
      this.playerKills = new AtomicInteger(playerKills);
      this.mobDamage = new AtomicLong(mobDamage);
      this.playerDamage = new AtomicLong(playerDamage);
      this.mobLoreLine = mobLoreLine;
      this.playerLoreLine = playerLoreLine;
      this.lastKilledLoreLine = lastKilledLoreLine;
    }
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */