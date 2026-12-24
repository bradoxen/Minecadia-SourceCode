package org.infusedpvp.enchants.item.scroll;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.event.outpost.OutpostFeature;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;

public class HolyWhiteScroll extends ApplicableItem implements Listener {
  public String SEMI_LORE;
  
  private final Map<UUID, List<ItemStack>> items;
  
  private final Material BOOK_MATERIAL;
  
  private final String ITEM_NAME;
  
  private final String LORE_LINE;
  
  private final String CORRUPTED_LORE;
  
  public HolyWhiteScroll() {
    super("HolyWhiteScroll");
    this.BOOK_MATERIAL = Material.PAPER;
    this.ITEM_NAME = StringUtil.color("&8» &6&lHoly White Scroll &8«");
    this.LORE_LINE = StringUtil.color("&f&lPROTECTED (&6&l*HOLY*&f&l)");
    this.CORRUPTED_LORE = StringUtil.color("&4&lCORRUPT (&7{0}&4&l/&7{1}&4&l)");
    this.SEMI_LORE = StringUtil.color("&c&lSEMI-CORRUPT (&7{0}&c&l/&7{1}&c&l)");
    this.items = new HashMap<>();
  }
  
  public static HolyWhiteScroll get() {
    return ItemManager.AngelOfDeathScroll();
  }
  
  public boolean hasScroll(ItemStack itemStack) {
    if (itemStack == null || !MaterialUtil.isEquipment(itemStack.getType()))
      return false; 
    ItemMeta itemMeta = itemStack.getItemMeta();
    return (itemMeta != null && itemMeta.hasLore() && itemMeta.getLore().stream().anyMatch(line -> line.equals(this.LORE_LINE)));
  }
  
  private void updateLore(ItemStack itemStack, boolean add) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
    if (add) {
      for (int i = 0; i < lore.size(); i++) {
        String line = lore.get(i);
        if (line.contains("PROTECTED") || (line.startsWith(ChatColor.RED.toString()) && line.contains("SEMI-CORRUPT"))) {
          lore.add(i, this.LORE_LINE);
          break;
        } 
      } 
    } else {
      int index = lore.indexOf(this.LORE_LINE);
      lore.remove(this.LORE_LINE);
      boolean foundLine = false;
      for (int j = lore.size() - 1; j >= 0; j--) {
        String line2 = lore.get(j);
        if (line2.startsWith(ChatColor.RED.toString()) && line2.contains("SEMI-CORRUPT")) {
          line2 = StringUtil.strip(line2);
          int currentLevel = Integer.parseInt(line2.charAt(line2.indexOf("/") - 1) + "");
          int maxLevel = Integer.parseInt(line2.charAt(line2.indexOf("/") + 1) + "");
          lore.set(j, StringUtil.format((currentLevel + 1 >= maxLevel) ? this.CORRUPTED_LORE : this.SEMI_LORE, currentLevel + 1, maxLevel));
          foundLine = true;
          break;
        } 
      } 
      if (!foundLine)
        lore.add(index, StringUtil.format(this.SEMI_LORE, 1, 3));
    } 
    itemMeta.setLore(lore);
    itemStack.setItemMeta(itemMeta);
    StatTrackerScroll.get().invalidate(itemStack);
  }
  
  public boolean isCorrupt(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    if (itemMeta == null || !itemMeta.hasLore())
      return false; 
    for (int i = itemMeta.getLore().size() - 1; i >= 0; i--) {
      String line = itemMeta.getLore().get(i);
      if (line.startsWith(ChatColor.DARK_RED.toString()) && line.contains("CORRUPT"))
        return true; 
    } 
    return false;
  }
  
  public boolean isSemiCorrupt(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    if (itemMeta == null || !itemMeta.hasLore())
      return false; 
    for (int i = itemMeta.getLore().size() - 1; i >= 0; i--) {
      String line = itemMeta.getLore().get(i);
      if (line.startsWith(ChatColor.RED.toString()) && line.contains("SEMI-CORRUPT"))
        return true; 
    } 
    return false;
  }
  
  public int getMaxLevel(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    if (itemMeta == null || !itemMeta.hasLore())
      return -1; 
    for (int i = itemMeta.getLore().size() - 1; i >= 0; i--) {
      String line = itemMeta.getLore().get(i);
      if (line.startsWith(ChatColor.RED.toString()) && line.contains("SEMI-CORRUPT")) {
        line = StringUtil.strip(line);
        return Integer.parseInt(line.charAt(line.indexOf("/") + 1) + "");
      } 
    } 
    return -1;
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(this.BOOK_MATERIAL).name(this.ITEM_NAME).lore("", "&fThis scroll can be applied to any piece", "&fof equipment and gives a 100% chance", "&fof not losing the item on death.", "", "&fThe item must have a &a&lWhite Scroll", "&fapplied on it already.", "", "&7&oPlace this on an item to protect it.", "");
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == this.BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equalsIgnoreCase(this.ITEM_NAME) && itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(0).isEmpty()));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    if (FounderScroll.get().isFoundered(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis item is already protected by a {0}&c.", FounderScroll.get().getDisplay()));
      return false;
    } 
    if (hasScroll(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis item is already protected by a &6&lHoly White Scroll&c."));
      return false;
    } 
    if (!WhiteScroll.get().hasScroll(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis item is not protected by a &a&lWhite Scroll&c."));
      return false;
    } 
    if (isCorrupt(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis item is &4&lCORRUPT &cand cannot have anymore &6&lHoly White Scroll &capplied to it."));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    updateLore(itemStack, true);
    return true;
  }
  
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onDeath(PlayerDeathEvent event) {
    Player killer;
    if (event.getKeepInventory())
      return; 
    boolean didWhiteScroll = false;
    Player player = event.getEntity();
    if (player.getWorld().getName().equalsIgnoreCase("arenas") || 
      player.getWorld().getName().equalsIgnoreCase("warp_koth") || 
      player.getWorld().getName().contains("sn"))
      return; 
    if (player.hasMetadata("knifed")) {
      killer = Bukkit.getPlayer(player.getMetadata("knifed").get(0).asString());
    } else if (player.hasMetadata("death_noted")) {
      killer = Bukkit.getPlayer(player.getMetadata("death_noted").get(0).asString());
    } else {
      killer = player.getKiller();
    } 
    List<ItemStack> itemStacks = new ArrayList<>();
    Iterator<ItemStack> iterator = event.getDrops().iterator();
    while (iterator.hasNext()) {
      ItemStack itemStack = iterator.next();
      if (hasScroll(itemStack)) {
        iterator.remove();
        itemStacks.add(itemStack);
        didWhiteScroll = true;
      } 
    } 
    if (didWhiteScroll) {
      List<Player> nearbyPlayers = getNearbyPlayers(player);
      OutpostFeature outpostFeature = FeatureManager.getInstance().getByClass(OutpostFeature.class);
      if (!itemStacks.isEmpty()) {
        Iterator<ItemStack> it = itemStacks.iterator();
        while (it.hasNext()) {
          ItemStack itemStack = it.next();
          updateLore(itemStack, false);
          boolean demonMask = (killer != null && killer.hasMetadata("davyJonesMask") && RandomUtil.getChance(33.0D));
          boolean isEquinoxOutpost = (killer != null && RandomUtil.getChance(25.0D) && outpostFeature.isControlling(killer, "Equinox") && !player.hasMetadata("no_stronghold_effects"));
          boolean isKnifed = player.hasMetadata("knifed");
          boolean isNoted = player.hasMetadata("death_noted");
          boolean isBansheed = (killer != null && killer.hasMetadata("hahahayourabouttogetbansheed"));
          boolean chroma = (killer != null && killer.hasMetadata("chromaStarItem"));
          boolean isRestrictedWorld = (killer != null && (killer.getWorld().getName().contains("arcade") || killer.getWorld().getName().contains("nether")));
          if (isKnifed) {
            player.sendMessage(Enchants.prefix("&c{0} &7negated one of your &6&lHoly White Scrolls &7with their &8» &6&lThe Golden Knife &8«&7.", killer.getName()));
            killer.sendMessage(Enchants.prefix("You negated one of &c{0} &6&lHoly White Scrolls &7with your &8» &6&lThe Golden Knife &8«&7.", player.getName()));
            event.getDrops().add(itemStack);
            it.remove();
            continue;
          } 
          if (isNoted) {
            player.sendMessage(Enchants.prefix("&c{0} &7negated one of your &6&lHoly White Scrolls &7with their &8» &8&lDeath Note &8«&7.", killer.getName()));
            killer.sendMessage(Enchants.prefix("You negated one of &c{0} &6&lHoly White Scrolls &7with your &8» &8&lDeath Note &8«&7.", player.getName()));
            event.getDrops().add(itemStack);
            it.remove();
            continue;
          } 
          if (demonMask) {
            player.sendMessage(Enchants.prefix("&c{0} &7negated one of your &6&lHoly White Scrolls &7with their &5&lDavy Jones Mask&7.", killer.getName()));
            killer.sendMessage(Enchants.prefix("You negated one of &c{0} &6&lHoly White Scrolls &7with your &5&lDavy Jones Mask&7.", player.getName()));
            event.getDrops().add(itemStack);
            it.remove();
            continue;
          }
          if (isEquinoxOutpost) {
            player.sendMessage(Enchants.prefix("&c{0} &7negated one of your &6&lHoly White Scrolls &7with their &6&lEquinox Outpost&7.", killer.getName()));
            killer.sendMessage(Enchants.prefix("You negated one of &c{0} &6&lHoly White Scrolls &7with your &6&lEquinox Outpost&7.", player.getName()));
            event.getDrops().add(itemStack);
            it.remove();
            continue;
          } 
          if (isBansheed) {
            player.sendMessage(Enchants.prefix("&c{0} &7negated one of your &6&lHoly White Scrolls &7with their &4&lHell Hound Pet&7.", killer.getName()));
            killer.sendMessage(Enchants.prefix("You negated one of &c{0} &6&lHoly White Scrolls &7with your &4&lHell Hound Pet&7.", player.getName()));
            event.getDrops().add(itemStack);
            it.remove();
            continue;
          } 
          if (chroma) {
            player.sendMessage(Enchants.prefix("&c{0} &7negated one of your &6&lHoly White Scrolls &7with their &c&lC&6&lH&e&lR&a&lO&b&lM&d&lA&7.", killer.getName()));
            killer.sendMessage(Enchants.prefix("You negated one of &c{0} &6&lHoly White Scrolls &7with your &c&lC&6&lH&e&lR&a&lO&b&lM&d&lA&7.", player.getName()));
            event.getDrops().add(itemStack);
            it.remove();
            continue;
          } 
          if (isRestrictedWorld) {
            player.sendMessage(Enchants.prefix("&cYour &6&lHoly White Scroll &chas been negated for being in a denied Holy White Scroll region."));
            event.getDrops().add(itemStack);
            it.remove();
            continue;
          } 
          Collections.shuffle(nearbyPlayers);
        } 
        this.items.put(player.getUniqueId(), itemStacks);
      } 
    } 
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onRespawn(PlayerRespawnEvent event) {
    Player player = event.getPlayer();
    handleRemoval(player);
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onQuit(PlayerQuitEvent event) {
    Player player = event.getPlayer();
    handleRemoval(player);
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onQuit(PlayerKickEvent event) {
    Player player = event.getPlayer();
    handleRemoval(player);
  }
  
  private void handleRemoval(Player player) {
    List<ItemStack> itemStacks = this.items.remove(player.getUniqueId());
    RunnableBuilder.bind(() -> {
          if (itemStacks != null && !itemStacks.isEmpty())
            itemStacks.forEach(item -> PlayerUtils.giveOrDropProtectedItem(player, item, -1)); 
        }).runSyncLater(20L);
  }
  
  private List<Player> getNearbyPlayers(Player player) {
    return player.getNearbyEntities(7.0D, 7.0D, 7.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(other -> {
          if (!player.canSee(other))
            return false; 
          return !FactionUtil.isAlly(player, other);
        }).collect(Collectors.toList());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */