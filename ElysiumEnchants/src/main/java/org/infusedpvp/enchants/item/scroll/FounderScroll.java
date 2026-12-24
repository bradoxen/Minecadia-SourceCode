package org.infusedpvp.enchants.item.scroll;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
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
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.features.commands.FounderItemsCommand;

public class              FounderScroll extends ApplicableItem implements Listener {
  private final String display;
  
  private static final String LORE_LINE = "&f&lPROTECTED (&4&l*FOUNDER*&f&l)";
  
  private final Map<UUID, List<ItemStack>> items;
  
  public String getDisplay() {
    return this.display;
  }
  
  public static String getLoreLine() {
    return LORE_LINE;
  }
  
  public FounderScroll() {
    super("Founder");
    this.display = StringUtil.color("&8» &4&lFounder White Scroll &8«");
    this.items = new HashMap<>();
    FounderItemsCommand.getFounders().add(getItem());
  }
  
  public static FounderScroll get() {
    return ItemManager.founderScroll();
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(Material.PAPER).name(this.display).lore("", "&fThis scroll can be applied to any piece", "&fof equipment and gives a 100% chance", "&fof not losing the item on death forever.", "&fOnly a &6&lGolden Knife &fhas the powers,", "&fto remove this scroll.", "", "&7&oPlace this on an item to protect it.", "");
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == Material.PAPER && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getLore().get(4).endsWith("has the powers,"));
  }
  
  public boolean canApply(Player p0, ItemStack p1, ItemStack p2) {
    if (!WhiteScroll.get().hasScroll(p1)) {
      p0.sendMessage(Enchants.prefix("&cThis item needs a &a&lWhite Scroll &capplied."));
      return false;
    } 
    if (isFoundered(p1)) {
      p0.sendMessage(Enchants.prefix("&cThis item already has a {0} &capplied.", this.display));
      return false;
    } 
    return true;
  }
  
  public void removeFromItem(ItemStack itemStack) {
    updateLore(itemStack);
  }
  
  public boolean tryToApply(Player p0, ItemStack p1, ItemStack p2) {
    ItemMeta meta = p1.getItemMeta();
    List<String> lore = meta.getLore();
    lore.add(StringUtil.color(LORE_LINE));
    meta.setLore(lore);
    p1.setItemMeta(meta);
    p0.updateInventory();
    return true;
  }
  
  public boolean isFoundered(ItemStack stack) {
    return (stack.hasItemMeta() && stack.getItemMeta().hasLore() && stack.getItemMeta().getLore().stream().anyMatch(s -> s.equals(StringUtil.color(LORE_LINE))));
  }
  
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onDeath(PlayerDeathEvent event) {
    Player killer;
    if (event.getKeepInventory())
      return; 
    boolean didWhiteScroll = false;
    Player player = event.getEntity();
    if (player.getWorld().getName().equalsIgnoreCase("arenas") || player.getWorld().getName().contains("sn") || player.getWorld().getName().equalsIgnoreCase("warp_koth"))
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
      if (isFoundered(itemStack)) {
        iterator.remove();
        itemStacks.add(itemStack);
        didWhiteScroll = true;
      } 
    } 
    if (didWhiteScroll && 
      !itemStacks.isEmpty()) {
      Iterator<ItemStack> it = itemStacks.iterator();
      while (it.hasNext()) {
        ItemStack itemStack = it.next();
        boolean isKnifed = player.hasMetadata("knifed");
        boolean isNoted = player.hasMetadata("death_noted");
        boolean isInfused = (player.hasPermission("group.infused") && RandomUtil.getChance(1.0D));
        if (isKnifed) {
          player.sendMessage(Enchants.prefix("&c{0} &7negated one of your &4&lFounder White Scrolls &7with their &8» &6&lThe Golden Knife &8«&7.", killer.getName()));
          killer.sendMessage(Enchants.prefix("You negated one of &c{0} &4&lFounder White Scrolls &7with your &8» &6&lThe Golden Knife &8«&7.", player.getName()));
          event.getDrops().add(itemStack);
          it.remove();
          continue;
        } 
        if (isNoted) {
          player.sendMessage(Enchants.prefix("&c{0} &7negated one of your &4&lFounder White Scrolls &7with their &8» &8&lDeath Note &8«&7.", killer.getName()));
          killer.sendMessage(Enchants.prefix("You negated one of &c{0} &4&lFounder White Scrolls &7with your &8» &8&lDeath Note &8«&7.", player.getName()));
          event.getDrops().add(itemStack);
          it.remove();
          continue;
        } 
        if (isInfused) {
          player.sendMessage(Enchants.prefix("&c{0} &7negated one of your &4&lFounder White Scrolls &7with their &2&lInfused &7Rank&7.", killer.getName()));
          killer.sendMessage(Enchants.prefix("You negated one of &c{0} &4&lFounder White Scrolls &7with your &2&lInfused &7Rank&7.", player.getName()));
          event.getDrops().add(itemStack);
          it.remove();
        } 
      } 
      this.items.put(player.getUniqueId(), itemStacks);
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
  
  private void updateLore(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
    lore.remove(StringUtil.color(LORE_LINE));
    itemMeta.setLore(lore);
    itemStack.setItemMeta(itemMeta);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */