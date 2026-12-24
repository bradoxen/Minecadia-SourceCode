package org.infusedpvp.kits.menu;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.struct.KitData;
import org.infusedpvp.kits.struct.KitEnchant;
import org.infusedpvp.kits.struct.KitReward;
import org.infusedpvp.kits.struct.UpdateType;

public class KitOptions implements InventoryProvider, Listener {
  private final KitData data;
  
  private final KitReward reward;
  
  private final SmartInventory inv;
  
  private final Map<UUID, UpdateType> currentUpdating = new HashMap<>();
  
  public KitOptions(KitData data, KitReward reward) {
    this.data = data;
    this.reward = reward;
    this.inv = SmartInventory.builder().provider(this).id("Kit-eNCHANT-UI").title(StringUtil.color("Editing Kit Enchants: " + this.data.getDisplayName())).size(1, 9).clickable(true).build();
    Bukkit.getPluginManager().registerEvents(this, KitsPlugin.getInstance());
  }
  
  private void sound(Player player) {
    PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F);
  }
  
  public void init(Player player, InventoryContents inventoryContents) {
    inventoryContents.set(2, ClickableItem.of(new ItemBuilder(Material.WOOL).durability(DyeColor.LIME.getWoolData()).name("&a&lAdd Custom Enchant").lore("&7Click here to add a custom enchant to this item."), inventoryClickEvent -> {
            inventoryClickEvent.setCancelled(true);
            player.closeInventory();
            player.sendMessage(KitsPlugin.prefix("&7You are now adding a new enchant."));
            player.sendMessage(KitsPlugin.prefix("&7Please enter information following this format."));
            player.sendMessage(KitsPlugin.prefix("&7<InternalName> <Min> <Max> <Chance>"));
            player.sendMessage(KitsPlugin.prefix("&7Note: if name has space use _."));
            this.currentUpdating.put(player.getUniqueId(), UpdateType.ADD);
          }));
    inventoryContents.set(4, ClickableItem.empty(makeListedEnchants()));
    inventoryContents.set(6, ClickableItem.of(new ItemBuilder(Material.WOOL).durability(DyeColor.RED.getWoolData()).name("&a&lAdd Custom Enchant").lore("&7Click here to add a custom enchant to this item."), inventoryClickEvent -> {
            inventoryClickEvent.setCancelled(true);
            player.closeInventory();
            player.sendMessage(KitsPlugin.prefix("&7You are now removing an enchant."));
            player.sendMessage(KitsPlugin.prefix("&7Please enter the name of the enchant."));
            this.currentUpdating.put(player.getUniqueId(), UpdateType.DELETE);
          }));
  }
  
  public ItemBuilder makeListedEnchants() {
    ItemBuilder builder = new ItemBuilder(Material.SIGN).name("&bCurrent Enchants:");
    if (this.reward.getEnchants().isEmpty()) {
      builder.lore("&c&lNo Enchants :(");
      return builder;
    } 
    for (KitEnchant enchant : this.reward.getEnchants())
      builder.lore("&f • " + EnchantType.fromName(enchant.getEnchant()).getColor() + EnchantType.fromName(enchant.getEnchant()).getName() + "&f: &b" + enchant.getMin() + " &f- &b" + enchant.getMax() + " &fChance: &b" + enchant.getChance()); 
    return builder;
  }
  
  public SmartInventory getInv() {
    return this.inv;
  }
  
  @EventHandler
  public void onChat(AsyncPlayerChatEvent event) {
    String message, enchantName;
    Player player = event.getPlayer();
    if (!this.currentUpdating.containsKey(player.getUniqueId()))
      return; 
    event.setCancelled(true);
    UpdateType type = this.currentUpdating.get(player.getUniqueId());
    switch (type) {
      case ADD:
        message = event.getMessage();
        try {
          EnchantType attempt = EnchantType.fromName(message.split(" ")[0].replace('_', ' '));
          int min = Integer.parseInt(message.split(" ")[1]);
          int max = Integer.parseInt(message.split(" ")[2]);
          double chance = Double.parseDouble(message.split(" ")[3]);
          KitEnchant enchant = new KitEnchant(this.reward, attempt.getName(), min, max, chance);
          this.reward.getEnchants().add(enchant);
          player.sendMessage(KitsPlugin.prefix("You have added the {0} enchant to this item.", attempt.getEnchant().getInternalName()));
          this.currentUpdating.remove(player.getUniqueId());
          getInv().open(player);
        } catch (Exception e) {
          player.sendMessage(KitsPlugin.prefix("&cAn error occured while attempting to process this."));
          e.printStackTrace();
        } 
        break;
      case DELETE:
        enchantName = event.getMessage();
        try {
          EnchantType enchant = EnchantType.fromName(enchantName.replace('_', ' '));
          this.reward.getEnchants().removeIf(ke -> ke.getEnchant().equals(enchant.getName()));
          player.sendMessage(KitsPlugin.prefix("Successfully removed the {0} enchant.", enchantName));
          this.currentUpdating.remove(player.getUniqueId());
          getInv().open(player);
        } catch (Exception e) {
          player.sendMessage(KitsPlugin.prefix("&c{0} is not a valid custom enchant."));
        } 
        break;
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */